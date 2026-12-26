package thaumcraft.ultimate;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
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
import thaumcraft.block.DirectionalPlacement;
import thaumcraft.registry.ModBlockEntities;

/**
 * Thaumcraft 6 Arcane Pattern Crafter (Магический Сборщик Шаблонов):
 * Right-click to cycle crafting patterns (3x3 compact, 2x2 compact, 1x1 unpack/planks, 1x3 bar).
 * Pulls input items from the container above and inserts crafted output into the container below.
 */
public class ArcanePatternCrafterBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = DirectionalPlacement.FACING;
    public static final MapCodec<ArcanePatternCrafterBlock> CODEC = simpleCodec(ArcanePatternCrafterBlock::new);

    public ArcanePatternCrafterBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, DirectionalPlacement.placementFacing(context));
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return DirectionalPlacement.rotate(state, rotation);
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return DirectionalPlacement.mirror(state, mirror);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ArcanePatternCrafterBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ArcanePatternCrafterBlockEntity crafter) {
            int next = crafter.cyclePattern();
            level.playSound(null, pos, SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.7F, 1.1F + next * 0.1F);
            player.displayClientMessage(
                Component.translatable("tc.pattern_crafter.mode." + next).withStyle(ChatFormatting.GOLD),
                true
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.ARCANE_PATTERN_CRAFTER.get()) {
            return null;
        }
        return (lvl, p, st, be) -> {
            if (be instanceof ArcanePatternCrafterBlockEntity crafter) {
                ArcanePatternCrafterBlockEntity.serverTick(lvl, p, st, crafter);
            }
        };
    }
}
