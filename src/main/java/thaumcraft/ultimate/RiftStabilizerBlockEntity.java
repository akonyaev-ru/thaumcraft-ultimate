package thaumcraft.ultimate;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.network.NodeZapPayload;
import thaumcraft.platform.ModNetwork;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.registry.ModBlocks;

/**
 * Stabilizes Flux Rifts within 8 blocks so Void Siphons run at 2x speed safely.
 */
public class RiftStabilizerBlockEntity extends TcBlockEntity {
    public static final int RANGE = 8;
    private int ticks;
    private boolean locked;

    public RiftStabilizerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RIFT_STABILIZER.get(), pos, state);
    }

    public boolean isLocked() {
        return locked;
    }

    private static @Nullable BlockPos findRift(ServerLevel level, BlockPos origin) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -6; dy <= 8; dy++) {
            for (int dx = -RANGE; dx <= RANGE; dx++) {
                for (int dz = -RANGE; dz <= RANGE; dz++) {
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (level.isLoaded(cursor) && level.getBlockState(cursor).is(ModBlocks.FLUX_RIFT.get())) {
                        return cursor.immutable();
                    }
                }
            }
        }
        return null;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RiftStabilizerBlockEntity stab) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        stab.ticks++;
        if (stab.ticks % 20 != 0 || serverLevel.hasNeighborSignal(pos)) {
            return;
        }
        BlockPos riftPos = findRift(serverLevel, pos);
        if (riftPos != null && serverLevel.getBlockEntity(riftPos) instanceof FluxRiftBlockEntity rift) {
            rift.stabilize();
            stab.locked = true;
            ModNetwork.sendToNear(
                serverLevel, null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 32.0,
                new NodeZapPayload(pos.getX() + 0.5F, pos.getY() + 0.9F, pos.getZ() + 0.5F,
                    riftPos.getX() + 0.5F, riftPos.getY() + 0.5F, riftPos.getZ() + 0.5F)
            );
            serverLevel.sendParticles(ParticleTypes.ENCHANT, riftPos.getX() + 0.5, riftPos.getY() + 0.6, riftPos.getZ() + 0.5, 6, 0.35, 0.35, 0.35, 0.04);
        } else {
            stab.locked = false;
        }
    }
}
