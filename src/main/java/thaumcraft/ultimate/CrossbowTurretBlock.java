package thaumcraft.ultimate;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import thaumcraft.registry.ModBlockEntities;

/**
 * Thaumcraft 6 Automated Crossbow Turret (Basic & Advanced AI).
 * Automatically targets hostile monsters in range and fires arcane bolts.
 * Apply a redstone signal to disable.
 */
public class CrossbowTurretBlock extends BaseEntityBlock {
    public static final MapCodec<CrossbowTurretBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
        Codec.BOOL.fieldOf("advanced").forGetter(CrossbowTurretBlock::isAdvanced),
        propertiesCodec()
    ).apply(instance, CrossbowTurretBlock::new));

    private static final VoxelShape SHAPE = box(2.0, 0.0, 2.0, 14.0, 15.0, 14.0);
    private final boolean advanced;

    public CrossbowTurretBlock(boolean advanced, Properties properties) {
        super(properties);
        this.advanced = advanced;
    }

    public boolean isAdvanced() {
        return advanced;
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
        return new CrossbowTurretBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof CrossbowTurretBlockEntity turret) {
            player.displayClientMessage(
                Component.translatable(
                    advanced ? "tc.crossbow_turret.status_adv" : "tc.crossbow_turret.status",
                    turret.getShotsFired()
                ).withStyle(advanced ? ChatFormatting.GOLD : ChatFormatting.AQUA),
                true
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.CROSSBOW_TURRET.get()) {
            return null;
        }
        return (lvl, p, st, be) -> {
            if (be instanceof CrossbowTurretBlockEntity turret) {
                CrossbowTurretBlockEntity.serverTick(lvl, p, st, turret);
            }
        };
    }
}
