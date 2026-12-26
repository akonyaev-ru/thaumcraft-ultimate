package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.compat.ValueInput;
import thaumcraft.compat.ValueOutput;
import thaumcraft.network.NodeZapPayload;
import thaumcraft.platform.ModNetwork;
import thaumcraft.platform.Transfer;
import thaumcraft.registry.ModBlockEntities;

/**
 * Autonomous TC6 Arcane Bore BlockEntity:
 * Excavates a clean 3x3 or 5x5 tunnel up to 32 blocks forward without breaking tile entities or bedrock,
 * depositing drops into adjacent containers via Transfer.insert.
 */
public class Tc6ArcaneBoreBlockEntity extends TcBlockEntity {
    public static final int MAX_DEPTH = 32;

    private int ticks;
    private int radius = 1; // 1 => 3x3, 2 => 5x5
    private int currentDepth = 1;
    private int totalMined;

    public Tc6ArcaneBoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TC6_ARCANE_BORE.get(), pos, state);
    }

    public int getRadius() {
        return radius;
    }

    public int toggleRadius() {
        radius = radius == 1 ? 2 : 1;
        currentDepth = 1;
        setChanged();
        return radius;
    }

    public int getCurrentDepth() {
        return currentDepth;
    }

    public int getTotalMined() {
        return totalMined;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        radius = Math.max(1, Math.min(2, input.getIntOr("radius", 1)));
        currentDepth = Math.max(1, Math.min(MAX_DEPTH, input.getIntOr("depth", 1)));
        totalMined = input.getIntOr("totalMined", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("radius", radius);
        output.putInt("depth", currentDepth);
        output.putInt("totalMined", totalMined);
    }

    private static boolean canMine(ServerLevel level, BlockPos target) {
        if (!level.isLoaded(target) || !level.isInWorldBounds(target)) {
            return false;
        }
        BlockState state = level.getBlockState(target);
        if (state.isAir() || !state.getFluidState().isEmpty() || state.hasBlockEntity()) {
            return false;
        }
        float speed = state.getDestroySpeed(level, target);
        return speed >= 0.0F && speed <= 60.0F;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, Tc6ArcaneBoreBlockEntity bore) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        bore.ticks++;
        double beaconMult = AuraBeaconBlockEntity.getMachineSpeedMultiplier(serverLevel, pos);
        int interval = Math.max(3, (int) Math.round(12.0 / beaconMult));
        if (bore.ticks % interval != 0 || serverLevel.hasNeighborSignal(pos)) {
            return;
        }

        Direction forward = state.getValue(Tc6ArcaneBoreBlock.FACING);
        Direction right = forward.getClockWise();
        int r = bore.radius;

        BlockPos target = null;
        for (int depth = bore.currentDepth; depth <= MAX_DEPTH && target == null; depth++) {
            for (int dy = r; dy >= -r && target == null; dy--) {
                for (int dx = -r; dx <= r; dx++) {
                    BlockPos candidate = pos.relative(forward, depth).relative(right, dx).above(dy);
                    if (canMine(serverLevel, candidate)) {
                        target = candidate;
                        bore.currentDepth = depth;
                        break;
                    }
                }
            }
        }
        if (target == null) {
            // Re-scan from depth 1 occasionally in case new blocks appeared
            if (bore.ticks % 120 == 0) {
                bore.currentDepth = 1;
            }
            return;
        }

        BlockState minedState = serverLevel.getBlockState(target);
        List<ItemStack> drops = Block.getDrops(minedState, serverLevel, target, null, null, new ItemStack(Items.NETHERITE_PICKAXE));
        serverLevel.setBlock(target, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        bore.totalMined++;

        ModNetwork.sendToNear(
            serverLevel, null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 40.0,
            new NodeZapPayload(pos.getX() + 0.5F, pos.getY() + 0.5F, pos.getZ() + 0.5F,
                target.getX() + 0.5F, target.getY() + 0.5F, target.getZ() + 0.5F)
        );
        serverLevel.sendParticles(ParticleTypes.ENCHANT, target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5, 5, 0.25, 0.25, 0.25, 0.04);
        if (bore.ticks % 24 == 0) {
            serverLevel.playSound(null, target, minedState.getSoundType().getBreakSound(), SoundSource.BLOCKS, 0.5F, 1.05F);
        }

        Direction back = forward.getOpposite();
        Direction[] outputOrder = new Direction[]{back, Direction.DOWN, Direction.UP, right, right.getOpposite()};
        for (ItemStack drop : drops) {
            ItemStack remaining = drop.copy();
            for (Direction outDir : outputOrder) {
                if (remaining.isEmpty()) {
                    break;
                }
                BlockPos adj = pos.relative(outDir);
                if (Transfer.hasItems(serverLevel, adj, outDir.getOpposite())) {
                    remaining = Transfer.insert(serverLevel, adj, outDir.getOpposite(), remaining, false);
                }
            }
            if (!remaining.isEmpty()) {
                ItemEntity ent = new ItemEntity(serverLevel, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5, remaining);
                ent.setDeltaMovement(0.0, 0.16, 0.0);
                serverLevel.addFreshEntity(ent);
            }
        }
        bore.setChanged();
    }
}
