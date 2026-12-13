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
 * Thaumcraft 6 Void Siphon (Сифон Пустоты):
 * Place within 8 blocks of a Flux Rift to continuously harvest Void Seeds.
 */
public class VoidSiphonBlock extends BaseEntityBlock {
    public static final MapCodec<VoidSiphonBlock> CODEC = simpleCodec(VoidSiphonBlock::new);

    public VoidSiphonBlock(Properties properties) {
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
        return new VoidSiphonBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof VoidSiphonBlockEntity siphon) {
            int pct = Math.min(100, (siphon.getProgress() * 100) / VoidSiphonBlockEntity.PROGRESS_MAX);
            player.displayClientMessage(
                Component.translatable("tc.void_siphon.status", pct, siphon.getTotalHarvested()).withStyle(ChatFormatting.LIGHT_PURPLE),
                true
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.VOID_SIPHON.get()) {
            return null;
        }
        return (lvl, p, st, be) -> {
            if (be instanceof VoidSiphonBlockEntity siphon) {
                VoidSiphonBlockEntity.serverTick(lvl, p, st, siphon);
            }
        };
    }
}
