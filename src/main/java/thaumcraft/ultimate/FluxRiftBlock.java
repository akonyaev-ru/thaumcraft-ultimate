package thaumcraft.ultimate;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import thaumcraft.registry.ModBlockEntities;

/**
 * Thaumcraft 6 Flux Rift (Разлом Флюкса):
 * A hovering tear in reality that emits void particles, gently pulls nearby mobs,
 * feeds Void Siphons with Void Seeds, and can be collapsed with a Causality Collapser
 * for a Primordial Pearl. Does not destroy base blocks.
 */
public class FluxRiftBlock extends BaseEntityBlock {
    public static final MapCodec<FluxRiftBlock> CODEC = simpleCodec(FluxRiftBlock::new);
    private static final VoxelShape OUTLINE = box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);

    public FluxRiftBlock(Properties properties) {
        super(properties);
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
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return OUTLINE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FluxRiftBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.FLUX_RIFT.get()) {
            return null;
        }
        return (lvl, p, st, be) -> {
            if (be instanceof FluxRiftBlockEntity rift) {
                FluxRiftBlockEntity.serverTick(lvl, p, st, rift);
            }
        };
    }
}
