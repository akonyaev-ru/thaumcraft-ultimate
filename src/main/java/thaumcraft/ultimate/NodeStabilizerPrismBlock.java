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

public class NodeStabilizerPrismBlock extends Block implements EntityBlock {
    public NodeStabilizerPrismBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new NodeStabilizerPrismBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.NODE_STABILIZER_PRISM.get()) {
            return null;
        }
        return (lvl, pos, st, be) -> NodeStabilizerPrismBlockEntity.serverTick(lvl, pos, st, (NodeStabilizerPrismBlockEntity) be);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel) {
            NodeBlockEntity node = AuraBeaconBlockEntity.findAttachedNode(serverLevel, pos);
            if (node == null) {
                player.displayClientMessage(Component.translatable("tc.node_prism.no_node").withStyle(ChatFormatting.YELLOW), true);
            } else {
                player.displayClientMessage(Component.translatable("tc.node_prism.active").withStyle(ChatFormatting.GREEN), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
