package thaumcraft.ultimate;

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
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import thaumcraft.registry.ModBlockEntities;

/**
 * Thaumcraft 6 Wireless Essentia Transfuser (Emptying / Filling).
 */
public class EssentiaTransfuserBlock extends BaseEntityBlock {
    public static final MapCodec<EssentiaTransfuserBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.BOOL.fieldOf("filling").forGetter(EssentiaTransfuserBlock::isFilling),
        propertiesCodec()
    ).apply(instance, EssentiaTransfuserBlock::new));

    private static final VoxelShape SHAPE = box(3.0, 2.0, 3.0, 13.0, 14.0, 13.0);
    private final boolean filling;

    public EssentiaTransfuserBlock(boolean filling, Properties properties) {
        super(properties);
        this.filling = filling;
    }

    public boolean isFilling() {
        return filling;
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
        return new EssentiaTransfuserBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || filling || type != ModBlockEntities.ESSENTIA_TRANSFUSER.get()) {
            return null;
        }
        return (lvl, p, st, be) -> {
            if (be instanceof EssentiaTransfuserBlockEntity transfuser) {
                EssentiaTransfuserBlockEntity.serverTick(lvl, p, st, transfuser);
            }
        };
    }
}
