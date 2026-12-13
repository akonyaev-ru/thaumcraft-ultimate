package thaumcraft.ultimate;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import thaumcraft.registry.ModBlockEntities;

/**
 * Thaumcraft 6 Portable Arcane Bore (Портативный Магический Бур TC6):
 * Faces forward and autonomously excavates a 3x3 or 5x5 tunnel up to 32 blocks deep,
 * piping all drops into an adjacent container (or popping them out above).
 * Shift+RMB toggles 3x3 / 5x5 mode; redstone signal pauses excavation.
 */
public class Tc6ArcaneBoreBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final MapCodec<Tc6ArcaneBoreBlock> CODEC = simpleCodec(Tc6ArcaneBoreBlock::new);

    public Tc6ArcaneBoreBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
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
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Tc6ArcaneBoreBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof Tc6ArcaneBoreBlockEntity bore) {
            if (player.isShiftKeyDown()) {
                int r = bore.toggleRadius();
                String size = r == 1 ? "3×3" : "5×5";
                player.displayClientMessage(Component.translatable("tc.tc6_arcane_bore.mode", size).withStyle(ChatFormatting.GOLD), true);
            } else {
                String size = bore.getRadius() == 1 ? "3×3" : "5×5";
                player.displayClientMessage(
                    Component.translatable("tc.tc6_arcane_bore.status", size, bore.getCurrentDepth(), bore.getTotalMined()).withStyle(ChatFormatting.AQUA),
                    true
                );
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.TC6_ARCANE_BORE.get()) {
            return null;
        }
        return (lvl, p, st, be) -> {
            if (be instanceof Tc6ArcaneBoreBlockEntity bore) {
                Tc6ArcaneBoreBlockEntity.serverTick(lvl, p, st, bore);
            }
        };
    }
}
