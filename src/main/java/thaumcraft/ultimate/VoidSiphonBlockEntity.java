package thaumcraft.ultimate;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.compat.ValueInput;
import thaumcraft.compat.ValueOutput;
import thaumcraft.network.NodeZapPayload;
import thaumcraft.platform.ModNetwork;
import thaumcraft.platform.Transfer;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.registry.ModBlocks;
import thaumcraft.registry.ModItems;

/**
 * Thaumcraft 6 Void Siphon logic:
 * Draws arcane void energy from any Flux Rift within 8 blocks and generates Void Seeds
 * into adjacent containers (or pops them out above).
 */
public class VoidSiphonBlockEntity extends TcBlockEntity {
    public static final int RIFT_RANGE = 8;
    public static final int PROGRESS_MAX = 500; // 25 seconds per Void Seed

    private int ticks;
    private int progress;
    private int totalHarvested;

    public VoidSiphonBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VOID_SIPHON.get(), pos, state);
    }

    public int getProgress() {
        return progress;
    }

    public int getTotalHarvested() {
        return totalHarvested;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        progress = input.getIntOr("progress", 0);
        totalHarvested = input.getIntOr("totalHarvested", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("progress", progress);
        output.putInt("totalHarvested", totalHarvested);
    }

    private static @Nullable BlockPos findNearbyRift(ServerLevel level, BlockPos origin) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -6; dy <= 8; dy++) {
            for (int dx = -RIFT_RANGE; dx <= RIFT_RANGE; dx++) {
                for (int dz = -RIFT_RANGE; dz <= RIFT_RANGE; dz++) {
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (level.isLoaded(cursor) && level.getBlockState(cursor).is(ModBlocks.FLUX_RIFT.get())) {
                        return cursor.immutable();
                    }
                }
            }
        }
        return null;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, VoidSiphonBlockEntity siphon) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        siphon.ticks++;
        if (siphon.ticks % 20 != 0 || serverLevel.hasNeighborSignal(pos)) {
            return;
        }
        BlockPos riftPos = findNearbyRift(serverLevel, pos);
        if (riftPos == null) {
            return;
        }
        boolean stabilized = serverLevel.getBlockEntity(riftPos) instanceof FluxRiftBlockEntity r && r.isStabilized();
        double beaconMult = AuraBeaconBlockEntity.getMachineSpeedMultiplier(serverLevel, pos);
        siphon.progress += (int) Math.round((stabilized ? 40.0 : 20.0) * beaconMult);
        if (serverLevel.getBlockEntity(riftPos) instanceof FluxRiftBlockEntity rift) {
            rift.drainForSiphon();
        }
        ModNetwork.sendToNear(
            serverLevel, null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 32.0,
            new NodeZapPayload(riftPos.getX() + 0.5F, riftPos.getY() + 0.5F, riftPos.getZ() + 0.5F,
                pos.getX() + 0.5F, pos.getY() + 0.9F, pos.getZ() + 0.5F)
        );
        serverLevel.sendParticles(ParticleTypes.PORTAL, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 6, 0.2, 0.2, 0.2, 0.05);

        if (siphon.progress >= PROGRESS_MAX) {
            siphon.progress = 0;
            siphon.totalHarvested++;
            ItemStack seed = new ItemStack(ModItems.VOID_SEED.get(), 1);
            for (Direction dir : Direction.values()) {
                if (seed.isEmpty()) {
                    break;
                }
                BlockPos adj = pos.relative(dir);
                if (Transfer.hasItems(serverLevel, adj, dir.getOpposite())) {
                    seed = Transfer.insert(serverLevel, adj, dir.getOpposite(), seed, false);
                }
            }
            if (!seed.isEmpty()) {
                ItemEntity drop = new ItemEntity(serverLevel, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5, seed);
                drop.setDeltaMovement(0.0, 0.18, 0.0);
                serverLevel.addFreshEntity(drop);
            }
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8F, 0.7F);
        }
        siphon.setChanged();
    }
}
