package thaumcraft.ultimate;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.registry.ModBlocks;
import thaumcraft.registry.ModItems;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.Wands;
import thaumcraft.wand.focus.FocusItem;

/**
 * Focus: Architect (Набалдашник «Архитектор» — улучшенный Равноценный Обмен).
 * - Shift+RMB on a block: memorizes that block as the replacement palette.
 * - Shift+RMB in air: cycles brush grid size (3x3 -> 5x5 -> 7x7).
 * - RMB on a block: swaps matching blocks in the selected NxN plane, pulling replacement
 *   blocks seamlessly from player inventory AND any linked Inventarium Core (via Crystalline Eye),
 *   and depositing replaced blocks back into inventory / Inventarium Core.
 */
public class ArchitectFocusItem extends FocusItem {
    private static final AspectList BASE_COST = new AspectList()
        .add(Aspect.EARTH, 15)
        .add(Aspect.ORDER, 15);

    public ArchitectFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0x38BDF8;
    }

    @Override
    public AspectList getVisCost(ItemStack focus) {
        return BASE_COST;
    }

    @Override
    public boolean isVisCostPerTick(ItemStack focus) {
        return false;
    }

    @Override
    public String getSortingHelper(ItemStack focus) {
        return "ARCHITECT" + super.getSortingHelper(focus);
    }

    @Override
    public InteractionResult onFocusRightClick(ItemStack wand, Level level, Player player, @Nullable HitResult hit) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack focusStack = Wands.getFocusItem(wand);
        int size = normalizeSize(UltimateKeys.ARCHITECT_SIZE.getOrDefault(focusStack, 3));

        // Shift+RMB: select block (if hitting a block) OR cycle 3x3 -> 5x5 -> 7x7 (if in air)
        if (player.isShiftKeyDown()) {
            if (hit instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK) {
                BlockState picked = serverLevel.getBlockState(bhr.getBlockPos());
                if (picked.isAir() || picked.hasBlockEntity() || picked.getDestroySpeed(serverLevel, bhr.getBlockPos()) < 0) {
                    player.displayClientMessage(Component.translatable("tc.focus_architect.invalid_block").withStyle(ChatFormatting.RED), true);
                    return InteractionResult.PASS;
                }
                ResourceLocation id = BuiltInRegistries.BLOCK.getKey(picked.getBlock());
                UltimateKeys.ARCHITECT_BLOCK.set(focusStack, id.toString());
                Wands.setFocus(wand, focusStack);
                serverLevel.playSound(null, bhr.getBlockPos(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.75F, 1.4F);
                player.displayClientMessage(
                    Component.translatable("tc.focus_architect.block_selected", picked.getBlock().getName(), size, size)
                        .withStyle(ChatFormatting.AQUA),
                    true
                );
                return InteractionResult.SUCCESS;
            }
            int nextSize = size == 3 ? 5 : (size == 5 ? 7 : 3);
            UltimateKeys.ARCHITECT_SIZE.set(focusStack, nextSize);
            Wands.setFocus(wand, focusStack);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.PLAYERS, 0.7F, 1.3F);
            player.displayClientMessage(
                Component.translatable("tc.focus_architect.size_changed", nextSize, nextSize).withStyle(ChatFormatting.AQUA),
                true
            );
            return InteractionResult.SUCCESS;
        }

        if (!(hit instanceof BlockHitResult bhr) || bhr.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        }
        if (player.getCooldowns().isOnCooldown(wand.getItem())) {
            return InteractionResult.PASS;
        }

        String blockIdStr = UltimateKeys.ARCHITECT_BLOCK.get(focusStack);
        if (blockIdStr == null || blockIdStr.isEmpty()) {
            player.displayClientMessage(Component.translatable("tc.focus_architect.no_block").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResult.PASS;
        }
        ResourceLocation rl = ResourceLocation.tryParse(blockIdStr);
        Block replacementBlock = rl != null ? BuiltInRegistries.BLOCK.get(rl) : null;
        if (replacementBlock == null || replacementBlock.asItem() == Items.AIR) {
            player.displayClientMessage(Component.translatable("tc.focus_architect.invalid_block").withStyle(ChatFormatting.RED), true);
            return InteractionResult.PASS;
        }

        BlockPos center = bhr.getBlockPos();
        BlockState sourceState = serverLevel.getBlockState(center);
        if (sourceState.isAir() || sourceState.hasBlockEntity() || sourceState.getDestroySpeed(serverLevel, center) < 0) {
            return InteractionResult.PASS;
        }
        if (sourceState.getBlock() == replacementBlock) {
            return InteractionResult.PASS;
        }

        List<BlockPos> targets = collectPlane(center, bhr.getDirection(), size / 2);
        Item replacementItem = replacementBlock.asItem();
        BlockPos linkedInventarium = findLinkedInventarium(serverLevel, player);

        int replaced = 0;
        for (BlockPos pos : targets) {
            BlockState st = serverLevel.getBlockState(pos);
            if (st.getBlock() != sourceState.getBlock() || st.hasBlockEntity() || st.getDestroySpeed(serverLevel, pos) < 0) {
                continue;
            }
            if (!player.getAbilities().instabuild) {
                if (!consumeReplacement(serverLevel, player, linkedInventarium, replacementItem)) {
                    break;
                }
                AspectList stepCost = new AspectList().add(Aspect.EARTH, 3).add(Aspect.ORDER, 3);
                if (!(wand.getItem() instanceof WandItem wandItem) || !wandItem.consumeAllVis(wand, player, stepCost, true, false)) {
                    // Refund the consumed block if out of Vis
                    giveOrStore(serverLevel, player, linkedInventarium, new ItemStack(replacementItem));
                    break;
                }
            }

            List<ItemStack> drops = Block.getDrops(st, serverLevel, pos, null, player, wand);
            serverLevel.setBlock(pos, replacementBlock.defaultBlockState(), Block.UPDATE_ALL);
            if (!player.getAbilities().instabuild) {
                for (ItemStack drop : drops) {
                    giveOrStore(serverLevel, player, linkedInventarium, drop);
                }
            }
            replaced++;
            if (replaced % 3 == 1) {
                serverLevel.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0.02);
            }
        }

        if (replaced > 0) {
            serverLevel.playSound(null, center, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.PLAYERS, 0.65F, 1.35F);
            player.getCooldowns().addCooldown(wand.getItem(), 8);
            player.displayClientMessage(
                Component.translatable("tc.focus_architect.swapped", replaced, replacementBlock.getName()).withStyle(ChatFormatting.AQUA),
                true
            );
            return InteractionResult.SUCCESS;
        }
        player.displayClientMessage(
            Component.translatable("tc.focus_architect.out_of_blocks", replacementBlock.getName()).withStyle(ChatFormatting.YELLOW),
            true
        );
        return InteractionResult.PASS;
    }

    private static List<BlockPos> collectPlane(BlockPos center, Direction face, int radius) {
        List<BlockPos> list = new ArrayList<>();
        Direction.Axis axis = face.getAxis();
        for (int a = -radius; a <= radius; a++) {
            for (int b = -radius; b <= radius; b++) {
                BlockPos p = switch (axis) {
                    case Y -> center.offset(a, 0, b);
                    case X -> center.offset(0, a, b);
                    case Z -> center.offset(a, b, 0);
                };
                list.add(p);
            }
        }
        return list;
    }

    private static @Nullable BlockPos findLinkedInventarium(ServerLevel level, Player player) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (st.is(ModItems.CRYSTALLINE_EYE.get())) {
                GlobalPos gp = UltimateKeys.INVENTARIUM_TARGET.get(st);
                if (gp != null && gp.dimension().equals(level.dimension())
                    && level.isLoaded(gp.pos())
                    && level.getBlockState(gp.pos()).is(ModBlocks.INVENTARIUM_CORE.get())) {
                    return gp.pos();
                }
            }
        }
        return null;
    }

    private static boolean consumeReplacement(ServerLevel level, Player player, @Nullable BlockPos inventariumPos, Item item) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (!st.isEmpty() && st.is(item)) {
                st.shrink(1);
                return true;
            }
        }
        return inventariumPos != null && InventariumCoreBlockEntity.extractOne(level, inventariumPos, item);
    }

    private static void giveOrStore(ServerLevel level, Player player, @Nullable BlockPos inventariumPos, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        if (player.getInventory().add(stack)) {
            return;
        }
        if (inventariumPos != null) {
            ItemStack leftover = InventariumCoreBlockEntity.depositStack(level, inventariumPos, stack);
            if (leftover.isEmpty()) {
                return;
            }
            stack = leftover;
        }
        player.drop(stack, false);
    }

    private static int normalizeSize(int size) {
        return (size == 5 || size == 7) ? size : 3;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int size = normalizeSize(UltimateKeys.ARCHITECT_SIZE.getOrDefault(stack, 3));
        String blockId = UltimateKeys.ARCHITECT_BLOCK.get(stack);
        if (blockId != null && !blockId.isEmpty()) {
            ResourceLocation rl = ResourceLocation.tryParse(blockId);
            Block blk = rl != null ? BuiltInRegistries.BLOCK.get(rl) : null;
            if (blk != null) {
                tooltip.add(Component.translatable("tc.focus_architect.block_selected", blk.getName(), size, size).withStyle(ChatFormatting.AQUA));
            }
        } else {
            tooltip.add(Component.translatable("tc.focus_architect.size_changed", size, size).withStyle(ChatFormatting.AQUA));
        }
        tooltip.add(Component.translatable("tc.focus_architect.tooltip").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
