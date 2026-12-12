package thaumcraft.ultimate;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;
import thaumcraft.item.gear.Repairable;
import thaumcraft.item.gear.TcMaterials;
import thaumcraft.item.tool.ToolHarvest;
import thaumcraft.item.tool.ToolKeys;
import thaumcraft.platform.Registration;

/**
 * Crimson Ultimate Ichor Pickaxe (Fusion of Awakened Ichor Pickaxe + ProjectE Red Matter Pickaxe).
 * Unbreakable, speed 32, 4 modes via Shift + Right-Click:
 * 0 - Single (1x1)
 * 1 - Quarry (5x5 with item magnet)
 * 2 - Deep Bore (3x3 x 9 blocks forward)
 * 3 - Vein-Mine (up to 64 connected matching ores/blocks)
 */
public class CrimsonIchorPickaxeItem extends PickaxeItem implements Repairable {
    private static final int MODE_NORMAL = 0;
    private static final int MODE_QUARRY_5X5 = 1;
    private static final int MODE_DEEP_BORE = 2;
    private static final int MODE_VEIN = 3;

    public CrimsonIchorPickaxeItem(Properties properties) {
        super(Registration.tier(TcMaterials.CRIMSON_ICHOR_TOOL), properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide() && stack.isDamaged()) {
            stack.setDamageValue(0);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                int next = (ToolKeys.getOrientation(stack) + 1) % 4;
                ToolKeys.setOrientation(stack, next);
                level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.55F, 1.15F + next * 0.14F);
                player.displayClientMessage(
                    Component.translatable("tooltip.thaumcraft.crimson_ichor_pick.mode." + next).withStyle(ChatFormatting.RED),
                    true
                );
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return super.use(level, player, hand);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity owner) {
        if (ToolHarvest.isHarvesting()) {
            return true;
        }
        if (level instanceof ServerLevel serverLevel && owner instanceof ServerPlayer player && state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
            int mode = ToolKeys.getOrientation(stack) % 4;
            if (mode == MODE_QUARRY_5X5) {
                breakPlane(serverLevel, player, pos, 2, target -> target.is(BlockTags.MINEABLE_WITH_PICKAXE));
            } else if (mode == MODE_DEEP_BORE) {
                Direction dir = Direction.orderedByNearest(player)[0];
                for (int step = 0; step < 9; step++) {
                    BlockPos sliceCenter = pos.relative(dir, step);
                    breakPlaneAroundDir(serverLevel, player, sliceCenter, dir, 1, pos, target -> target.is(BlockTags.MINEABLE_WITH_PICKAXE));
                }
            } else if (mode == MODE_VEIN) {
                Block originBlock = state.getBlock();
                boolean isOre = state.is(Tags.Blocks.ORES);
                breakVein(serverLevel, player, pos, isOre ? 64 : 32, target -> target.is(originBlock));
            }
        }
        return true;
    }

    static void breakPlane(ServerLevel level, ServerPlayer player, BlockPos pos, int radius, Predicate<BlockState> filter) {
        Direction face = ToolHarvest.getFace(player);
        breakPlaneAroundDir(level, player, pos, face, radius, pos, filter);
    }

    static void breakPlaneAroundDir(
        ServerLevel level,
        ServerPlayer player,
        BlockPos center,
        Direction axis,
        int radius,
        BlockPos skipOrigin,
        Predicate<BlockState> filter
    ) {
        int face = axis.get3DDataValue();
        for (int a = -radius; a <= radius; a++) {
            for (int b = -radius; b <= radius; b++) {
                int dx = 0, dy = 0, dz = 0;
                if (face <= 1) {
                    dx = a;
                    dz = b;
                } else if (face <= 3) {
                    dx = a;
                    dy = b;
                } else {
                    dz = a;
                    dy = b;
                }
                BlockPos target = center.offset(dx, dy, dz);
                if (target.equals(skipOrigin)) {
                    continue;
                }
                BlockState st = level.getBlockState(target);
                if (!st.isAir() && filter.test(st)) {
                    ToolHarvest.destroyUnlessProtected(player, target, 4);
                }
            }
        }
    }

    static void breakVein(ServerLevel level, ServerPlayer player, BlockPos origin, int maxBlocks, Predicate<BlockState> filter) {
        Queue<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        visited.add(origin);
        queue.add(origin);
        int broken = 0;
        while (!queue.isEmpty() && broken < maxBlocks) {
            BlockPos current = queue.poll();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) {
                            continue;
                        }
                        BlockPos next = current.offset(dx, dy, dz);
                        if (!visited.add(next)) {
                            continue;
                        }
                        BlockState st = level.getBlockState(next);
                        if (!st.isAir() && filter.test(st)) {
                            if (ToolHarvest.destroyUnlessProtected(player, next, 4)) {
                                broken++;
                                queue.add(next);
                                if (broken >= maxBlocks) {
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int mode = ToolKeys.getOrientation(stack) % 4;
        tooltip.add(Component.translatable("tooltip.thaumcraft.crimson_ichor_pick.mode." + mode).withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable("tooltip.thaumcraft.ichor_tool.switch").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
