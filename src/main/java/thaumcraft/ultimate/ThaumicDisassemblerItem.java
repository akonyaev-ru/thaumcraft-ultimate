package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.item.gear.Repairable;
import thaumcraft.item.gear.TcMaterials;
import thaumcraft.item.tool.ToolKeys;
import thaumcraft.platform.Registration;

public class ThaumicDisassemblerItem extends PickaxeItem implements Repairable {
    private static final int MODES = 4;

    public ThaumicDisassemblerItem(Properties properties) {
        super(Registration.tier(TcMaterials.ICHOR_TOOL), properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide() && entity.tickCount % 30 == 0 && stack.isDamaged()) {
            stack.setDamageValue(Math.max(0, stack.getDamageValue() - 1));
        }
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        int mode = Math.floorMod(ToolKeys.getOrientation(stack), MODES);
        boolean multiMineable = state.is(BlockTags.MINEABLE_WITH_PICKAXE)
            || state.is(BlockTags.MINEABLE_WITH_AXE)
            || state.is(BlockTags.MINEABLE_WITH_SHOVEL)
            || state.is(BlockTags.MINEABLE_WITH_HOE);
        if (!multiMineable) {
            return super.getDestroySpeed(stack, state);
        }
        return switch (mode) {
            case 1 -> 36.0F; // Fast
            case 2 -> 6.0F;  // Slow precise
            case 3 -> 16.0F; // 3x3 area
            default -> 18.0F; // Normal
        };
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        if (state.is(BlockTags.MINEABLE_WITH_PICKAXE)
            || state.is(BlockTags.MINEABLE_WITH_AXE)
            || state.is(BlockTags.MINEABLE_WITH_SHOVEL)
            || state.is(BlockTags.MINEABLE_WITH_HOE)) {
            return true;
        }
        return super.isCorrectToolForDrops(stack, state);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                int next = (ToolKeys.getOrientation(stack) + 1) % MODES;
                ToolKeys.setOrientation(stack, next);
                level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5F, 1.0F + next * 0.15F);
                player.displayClientMessage(Component.translatable("tc.thaumic_disassembler.mode." + next).withStyle(ChatFormatting.LIGHT_PURPLE), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return super.use(level, player, hand);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (level instanceof ServerLevel serverLevel && miner instanceof Player player
            && Math.floorMod(ToolKeys.getOrientation(stack), MODES) == 3 && !player.isShiftKeyDown()) {
            Direction facing = Direction.orderedByNearest(player)[0];
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    if (a == 0 && b == 0) {
                        continue;
                    }
                    BlockPos target = switch (facing.getAxis()) {
                        case Y -> pos.offset(a, 0, b);
                        case X -> pos.offset(0, a, b);
                        case Z -> pos.offset(a, b, 0);
                    };
                    BlockState ts = serverLevel.getBlockState(target);
                    if (!ts.isAir() && ts.getDestroySpeed(serverLevel, target) >= 0.0F && ts.getDestroySpeed(serverLevel, target) <= 25.0F) {
                        serverLevel.destroyBlock(target, true, player);
                    }
                }
            }
        }
        return super.mineBlock(stack, level, state, pos, miner);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int mode = Math.floorMod(ToolKeys.getOrientation(stack), MODES);
        tooltip.add(Component.translatable("tc.thaumic_disassembler.mode." + mode).withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.thaumcraft.ichor_tool.switch").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
