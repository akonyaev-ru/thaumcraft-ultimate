package thaumcraft.ultimate;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import javax.annotation.Nullable;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.wand.Wands;

public class OsmoticEnchanterBlock extends Block implements EntityBlock {
    public OsmoticEnchanterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OsmoticEnchanterBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(
        ItemStack stack,
        BlockState state,
        Level level,
        BlockPos pos,
        Player player,
        InteractionHand hand,
        BlockHitResult hit
    ) {
        if (!(level.getBlockEntity(pos) instanceof OsmoticEnchanterBlockEntity enchanter)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (Wands.isWand(stack)) {
            if (level instanceof ServerLevel serverLevel) {
                enchanter.tryOsmoticEnchant(serverLevel, player, stack);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        if (enchanter.getItem().isEmpty() && !stack.isEmpty()) {
            if (!level.isClientSide()) {
                ItemStack placed = stack.split(1);
                enchanter.setItem(placed);
                player.displayClientMessage(
                    Component.translatable("tc.osmotic.placed", placed.getHoverName()).withStyle(ChatFormatting.LIGHT_PURPLE),
                    true
                );
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof OsmoticEnchanterBlockEntity enchanter)) {
            return InteractionResult.PASS;
        }
        if (!enchanter.getItem().isEmpty()) {
            if (!level.isClientSide()) {
                ItemStack taken = enchanter.takeItem();
                if (!player.getInventory().add(taken)) {
                    player.drop(taken, false);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        TcBlockEntity.beforeRemove(state, level, pos, newState);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
