package thaumcraft.ultimate;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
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
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.wand.Wands;

public class NodeTransmuterBlock extends Block implements EntityBlock {
    public NodeTransmuterBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new NodeTransmuterBlockEntity(pos, state);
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
        if (!(level.getBlockEntity(pos) instanceof NodeTransmuterBlockEntity transmuter)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (Wands.isWand(stack)) {
            if (level instanceof ServerLevel serverLevel) {
                transmuter.tryTransmute(serverLevel, player, stack);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        if (NodeTransmuterBlockEntity.isValidCatalyst(stack)) {
            if (!level.isClientSide() && transmuter.insertCatalyst(stack, player)) {
                return ItemInteractionResult.CONSUME;
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        TcBlockEntity.beforeRemove(state, level, pos, newState);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof NodeTransmuterBlockEntity transmuter)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            ItemStack returned = transmuter.popCatalyst();
            if (!returned.isEmpty()) {
                if (!player.getInventory().add(returned)) {
                    player.drop(returned, false);
                }
                return InteractionResult.CONSUME;
            }
        }
        return InteractionResult.PASS;
    }
}
