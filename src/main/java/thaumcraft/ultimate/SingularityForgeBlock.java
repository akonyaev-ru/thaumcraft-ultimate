package thaumcraft.ultimate;

import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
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
import thaumcraft.registry.ModBlockEntities;

/**
 * Singularity Forge (Кузница Сингулярности):
 * Honest endgame aura materializer unlocked only by Mega-Nodes:
 * - >= 2,500 Vis: rare ores, gems, ancient debris, primal shards
 * - >= 5,000 Vis: Void Metal, Void Seeds, Ichor, Nether Stars, Heart of the Sea
 * - >= 10,000 Vis: Primordial Pearls condensed directly from the Mega-Node!
 * Shift+RMB cycles synthesis tier (Auto / Ores / Endgame / Singularity).
 */
public class SingularityForgeBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = DirectionalPlacement.FACING;
    public static final MapCodec<SingularityForgeBlock> CODEC = simpleCodec(SingularityForgeBlock::new);

    public SingularityForgeBlock(Properties properties) {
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
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SingularityForgeBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel && level.getBlockEntity(pos) instanceof SingularityForgeBlockEntity forge) {
            if (player.isShiftKeyDown()) {
                int mode = forge.cycleMode();
                player.displayClientMessage(Component.translatable("tc.singularity_forge.mode." + mode).withStyle(ChatFormatting.GOLD), true);
            } else {
                NodeBlockEntity node = SingularityForgeBlockEntity.findStrongestNode(serverLevel, pos);
                int vis = MegaNodeEvents.totalVis(node);
                if (player instanceof ServerPlayer sp && vis >= MegaNodeEvents.TIER_1_VIS) {
                    MegaNodeEvents.awardMilestones(sp, vis);
                }
                if (vis < SingularityForgeBlockEntity.MIN_VIS) {
                    player.displayClientMessage(
                        Component.translatable("tc.singularity_forge.low_vis", vis, SingularityForgeBlockEntity.MIN_VIS).withStyle(ChatFormatting.YELLOW),
                        true
                    );
                } else {
                    int pct = forge.getProgressPercent(vis);
                    Component modeName = Component.translatable("tc.singularity_forge.mode_short." + forge.getMode());
                    player.displayClientMessage(
                        Component.translatable("tc.singularity_forge.status", vis, modeName, pct, forge.getTotalSynthesized()).withStyle(ChatFormatting.AQUA),
                        true
                    );
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.SINGULARITY_FORGE.get()) {
            return null;
        }
        return (lvl, p, st, be) -> {
            if (be instanceof SingularityForgeBlockEntity forge) {
                SingularityForgeBlockEntity.serverTick(lvl, p, st, forge);
            }
        };
    }
}
