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
import net.minecraft.world.phys.shapes.VoxelShape;
import thaumcraft.registry.ModBlockEntities;

/**
 * Thaumcraft 6 Arcane Workbench Charger (Зарядник Магического Верстака).
 * Place directly above an Arcane Workbench to draw Vis from nearby Aura Nodes
 * or Aura Beacons and craft Arcane recipes even without a wand in the workbench slot.
 */
public class WorkbenchChargerBlock extends BaseEntityBlock {
    public static final MapCodec<WorkbenchChargerBlock> CODEC = simpleCodec(WorkbenchChargerBlock::new);
    private static final VoxelShape SHAPE = box(2.0, 0.0, 2.0, 14.0, 12.0, 14.0);

    public WorkbenchChargerBlock(Properties properties) {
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
        return SHAPE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WorkbenchChargerBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.WORKBENCH_CHARGER.get()) {
            return null;
        }
        return (lvl, p, st, be) -> {
            if (be instanceof WorkbenchChargerBlockEntity charger) {
                WorkbenchChargerBlockEntity.serverTick(lvl, p, st, charger);
            }
        };
    }
}
