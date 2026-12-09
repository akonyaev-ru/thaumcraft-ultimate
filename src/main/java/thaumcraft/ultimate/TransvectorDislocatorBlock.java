package thaumcraft.ultimate;

import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

public class TransvectorDislocatorBlock extends Block implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public TransvectorDislocatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction dir = context.getNearestLookingDirection().getOpposite();
        if (context.getPlayer() != null && context.getPlayer().isShiftKeyDown()) {
            dir = dir.getOpposite();
        }
        return defaultBlockState().setValue(FACING, dir).setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TransvectorDislocatorBlockEntity(pos, state);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (level instanceof ServerLevel serverLevel) {
            boolean signal = serverLevel.hasNeighborSignal(pos);
            boolean wasPowered = state.getValue(POWERED);
            if (signal && !wasPowered) {
                if (serverLevel.getBlockEntity(pos) instanceof TransvectorDislocatorBlockEntity dislocator) {
                    dislocator.dislocate(serverLevel, state.getValue(FACING));
                }
                serverLevel.setBlock(pos, state.setValue(POWERED, true), Block.UPDATE_CLIENTS);
            } else if (!signal && wasPowered) {
                serverLevel.setBlock(pos, state.setValue(POWERED, false), Block.UPDATE_CLIENTS);
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof TransvectorDislocatorBlockEntity dislocator) {
            BlockPos target = dislocator.getLinkedTarget();
            if (target == null) {
                player.displayClientMessage(Component.translatable("tc.dislocator.unlinked").withStyle(ChatFormatting.YELLOW), true);
            } else {
                player.displayClientMessage(
                    Component.translatable("tc.dislocator.status", target.getX(), target.getY(), target.getZ()).withStyle(ChatFormatting.AQUA),
                    true
                );
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
