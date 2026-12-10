package thaumcraft.ultimate;

import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.node.NodeType;
import thaumcraft.registry.ModBlockEntities;

public class AuraBeaconBlock extends Block implements EntityBlock {
    public AuraBeaconBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AuraBeaconBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.AURA_BEACON.get()) {
            return null;
        }
        return (lvl, pos, st, be) -> AuraBeaconBlockEntity.serverTick(lvl, pos, st, (AuraBeaconBlockEntity) be);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel) {
            NodeBlockEntity node = AuraBeaconBlockEntity.findAttachedNode(serverLevel, pos);
            if (node == null) {
                player.displayClientMessage(Component.translatable("tc.aura_beacon.no_node").withStyle(ChatFormatting.YELLOW), true);
            } else {
                NodeType primary = node.getNodeType();
                NodeType secondary = node.getSecondaryNodeType();
                Component typeLabel = secondary != null
                    ? Component.translatable("nodetype." + primary.name() + ".name").append(" + ").append(Component.translatable("nodetype." + secondary.name() + ".name"))
                    : Component.translatable("nodetype." + primary.name() + ".name");
                String rate = secondary != null ? "2.5x" : "1.0x";
                serverLevel.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.5F, 1.35F);
                player.displayClientMessage(
                    Component.translatable("tc.aura_beacon.status", typeLabel, rate).withStyle(ChatFormatting.AQUA),
                    true
                );
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
