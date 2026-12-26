package thaumcraft.ultimate;

import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import thaumcraft.block.DirectionalPlacement;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.node.NodeType;
import thaumcraft.registry.ModBlockEntities;

public class AuraBeaconBlock extends Block implements EntityBlock {
    public static final DirectionProperty FACING = DirectionalPlacement.FACING;

    public AuraBeaconBlock(Properties properties) {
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
                int totalVis = MegaNodeEvents.totalVis(node);
                int tier = MegaNodeEvents.tierFor(totalVis);
                if (player instanceof net.minecraft.server.level.ServerPlayer sp && tier >= 1) {
                    MegaNodeEvents.awardMilestones(sp, totalVis);
                }
                serverLevel.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.5F, 1.35F);
                if (tier >= 1) {
                    player.displayClientMessage(
                        Component.translatable(
                            "tc.aura_beacon.status_mega",
                            typeLabel,
                            totalVis,
                            tier,
                            (int) MegaNodeEvents.radiusFor(tier),
                            String.format(java.util.Locale.ROOT, "%.1fx", MegaNodeEvents.speedMultiplierFor(tier))
                        ).withStyle(ChatFormatting.GOLD),
                        true
                    );
                } else {
                    String rate = secondary != null ? "2.5x" : "1.0x";
                    player.displayClientMessage(
                        Component.translatable("tc.aura_beacon.status", typeLabel, rate).withStyle(ChatFormatting.AQUA),
                        true
                    );
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
