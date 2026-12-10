package thaumcraft.ultimate;

import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
import thaumcraft.registry.ModBlockEntities;

public class NodeEssentiaCondenserBlock extends Block implements EntityBlock {
    public NodeEssentiaCondenserBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new NodeEssentiaCondenserBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.NODE_ESSENTIA_CONDENSER.get()) {
            return null;
        }
        return (lvl, pos, st, be) -> NodeEssentiaCondenserBlockEntity.serverTick(lvl, pos, st, (NodeEssentiaCondenserBlockEntity) be);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel) {
            NodeBlockEntity node = AuraBeaconBlockEntity.findAttachedNode(serverLevel, pos);
            if (node == null) {
                player.displayClientMessage(Component.translatable("tc.node_condenser.no_node").withStyle(ChatFormatting.YELLOW), true);
            } else {
                int count = node.getAspects().getAspects().size();
                String rate = node.getSecondaryNodeType() != null ? "2x" : "1x";
                player.displayClientMessage(Component.translatable("tc.node_condenser.status", count, rate).withStyle(ChatFormatting.LIGHT_PURPLE), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
