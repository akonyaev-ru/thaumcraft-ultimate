package thaumcraft.ultimate;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import thaumcraft.registry.ModBlockEntities;

/**
 * Lamp of Interdiction (Лампа Отпугивания):
 * Radiates a 12-block golden arcane barrier that pushes hostile mobs and enemy projectiles away.
 */
public class InterdictionLampBlock extends BaseEntityBlock {
    public static final MapCodec<InterdictionLampBlock> CODEC = simpleCodec(InterdictionLampBlock::new);

    public InterdictionLampBlock(Properties properties) {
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
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new InterdictionLampBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            boolean paused = level.hasNeighborSignal(pos);
            player.displayClientMessage(
                Component.translatable(paused ? "tc.lamp_of_interdiction.paused" : "tc.lamp_of_interdiction.active")
                    .withStyle(paused ? ChatFormatting.GRAY : ChatFormatting.GOLD),
                true
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.LAMP_OF_INTERDICTION.get()) {
            return null;
        }
        return (lvl, p, st, be) -> {
            if (be instanceof InterdictionLampBlockEntity lamp) {
                InterdictionLampBlockEntity.serverTick(lvl, p, st, lamp);
            }
        };
    }
}
