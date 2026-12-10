package thaumcraft.ultimate;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.compat.ValueInput;
import thaumcraft.compat.ValueOutput;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.registry.ModBlocks;
import thaumcraft.taint.TaintBiomes;

/**
 * Sanctuary Obelisk: single-player magical claim (16 / 32 / 48 block radius).
 * Blocks explosions (Creepers, TNT, Ghasts, Withers), Enderman/mob block griefing,
 * and Taint/Flux spread inside its protected radius, and slowly cleanses any existing
 * Flux Goo, Flux Gas, Fibrous Taint, or Tainted Land within the base.
 */
public class SanctuaryObeliskBlockEntity extends TcBlockEntity {
    public static final int MIN_RADIUS = 16;
    public static final int BASE_MAX_RADIUS = 48;
    public static final int HARD_MAX_RADIUS = 128;
    public static final int STEP_RADIUS = 16;
    private static final Map<ResourceKey<Level>, Map<BlockPos, Integer>> ACTIVE = new ConcurrentHashMap<>();

    private int radius = 32;
    private int maxRadius = BASE_MAX_RADIUS;
    private int ticks;

    public SanctuaryObeliskBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SANCTUARY_OBELISK.get(), pos, state);
    }

    public int getRadius() {
        return radius;
    }

    public int getMaxRadius() {
        return maxRadius;
    }

    public int cycleRadius() {
        radius += STEP_RADIUS;
        if (radius > maxRadius) {
            radius = MIN_RADIUS;
        }
        registerActive();
        sync();
        return radius;
    }

    public int expandMaxRadius(int bonus) {
        if (maxRadius >= HARD_MAX_RADIUS) {
            return 0;
        }
        int next = Math.min(HARD_MAX_RADIUS, maxRadius + bonus);
        int gained = next - maxRadius;
        maxRadius = next;
        radius = maxRadius;
        registerActive();
        sync();
        return gained;
    }

    public static void clearLevel(Level level) {
        ACTIVE.remove(level.dimension());
    }

    public static void clearAll() {
        ACTIVE.clear();
    }

    private void registerActive() {
        if (level != null && !level.isClientSide()) {
            ACTIVE.computeIfAbsent(level.dimension(), k -> new ConcurrentHashMap<>())
                .put(worldPosition.immutable(), radius);
        }
    }

    private void unregisterActive() {
        if (level != null && !level.isClientSide()) {
            Map<BlockPos, Integer> dimMap = ACTIVE.get(level.dimension());
            if (dimMap != null) {
                dimMap.remove(worldPosition);
            }
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        registerActive();
    }

    @Override
    public void setRemoved() {
        unregisterActive();
        super.setRemoved();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        unregisterActive();
        super.preRemoveSideEffects(pos, state);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        int loadedMax = input.getIntOr("maxRadius", BASE_MAX_RADIUS);
        maxRadius = Math.max(BASE_MAX_RADIUS, Math.min(HARD_MAX_RADIUS, loadedMax));
        int loaded = input.getIntOr("radius", 32);
        radius = Math.max(MIN_RADIUS, Math.min(maxRadius, loaded));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("radius", radius);
        output.putInt("maxRadius", maxRadius);
    }

    public static boolean isProtected(Level level, BlockPos target) {
        if (level == null || level.isClientSide()) {
            return false;
        }
        Map<BlockPos, Integer> dimMap = ACTIVE.get(level.dimension());
        if (dimMap == null || dimMap.isEmpty()) {
            return false;
        }
        for (Map.Entry<BlockPos, Integer> entry : dimMap.entrySet()) {
            BlockPos center = entry.getKey();
            int r = entry.getValue();
            if (Math.abs(target.getX() - center.getX()) <= r
                && Math.abs(target.getZ() - center.getZ()) <= r
                && Math.abs(target.getY() - center.getY()) <= r) {
                if (!level.isLoaded(center) || level.getBlockState(center).is(ModBlocks.SANCTUARY_OBELISK.get())) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SanctuaryObeliskBlockEntity obelisk) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        obelisk.ticks++;
        if (obelisk.ticks == 1 || obelisk.ticks % 100 == 0) {
            obelisk.registerActive();
        }
        if (obelisk.ticks % 40 == 0) {
            serverLevel.sendParticles(
                ParticleTypes.HAPPY_VILLAGER,
                pos.getX() + 0.5,
                pos.getY() + 1.15,
                pos.getZ() + 0.5,
                2,
                0.25,
                0.15,
                0.25,
                0.01
            );
        }
        // Periodically cleanse stray Flux Goo/Gas, Fibrous Taint, and tainted biome columns inside the claim
        if (obelisk.ticks % 20 == 0) {
            RandomSource random = serverLevel.getRandom();
            int r = obelisk.radius;
            for (int attempt = 0; attempt < 8; attempt++) {
                int dx = random.nextInt(r * 2 + 1) - r;
                int dy = random.nextInt(Math.min(25, r * 2 + 1)) - Math.min(12, r);
                int dz = random.nextInt(r * 2 + 1) - r;
                BlockPos check = pos.offset(dx, dy, dz);
                if (!serverLevel.isLoaded(check)) {
                    continue;
                }
                Block block = serverLevel.getBlockState(check).getBlock();
                if (block == ModBlocks.FLUX_GOO.get()
                    || block == ModBlocks.FLUX_GAS.get()
                    || block == ModBlocks.FIBROUS_TAINT.get()
                    || block == ModBlocks.TAINTED_GRASS.get()
                    || block == ModBlocks.TAINTED_PLANT.get()) {
                    serverLevel.removeBlock(check, false);
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, check.getX() + 0.5, check.getY() + 0.5, check.getZ() + 0.5, 4, 0.2, 0.2, 0.2, 0.02);
                }
                if (attempt == 0 && TaintBiomes.isTainted(serverLevel, check)) {
                    TaintBiomes.purify(serverLevel, check);
                }
            }
        }
    }
}
