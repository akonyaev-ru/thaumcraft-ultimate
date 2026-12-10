package thaumcraft.ultimate;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import thaumcraft.Thaumcraft;

/**
 * Manages active Chrono Domes cast by the Temporal Dome Focus.
 * Slows hostile mobs and enemy projectiles inside the dome while accelerating
 * ticking machines, furnaces, Infusion Matrix, Aura Nodes, and crops by 4x.
 */
@EventBusSubscriber(modid = Thaumcraft.MODID)
public final class ChronoDomeManager {
    public static final int RADIUS = 7;
    public static final int DURATION_TICKS = 200; // 10 seconds

    private static final class ActiveDome {
        final BlockPos center;
        final UUID casterId;
        int remainingTicks;

        ActiveDome(BlockPos center, UUID casterId, int duration) {
            this.center = center.immutable();
            this.casterId = casterId;
            this.remainingTicks = duration;
        }
    }

    private static final Map<ResourceKey<Level>, List<ActiveDome>> DOMES = new ConcurrentHashMap<>();

    private ChronoDomeManager() {
    }

    public static void spawnDome(ServerLevel level, BlockPos center, UUID casterId) {
        List<ActiveDome> list = DOMES.computeIfAbsent(level.dimension(), k -> new CopyOnWriteArrayList<>());
        // Refresh existing dome by same caster if already active (prevents stacking lag)
        list.removeIf(d -> d.casterId.equals(casterId));
        list.add(new ActiveDome(center, casterId, DURATION_TICKS));
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        List<ActiveDome> list = DOMES.get(level.dimension());
        if (list == null || list.isEmpty()) {
            return;
        }
        for (Iterator<ActiveDome> it = list.iterator(); it.hasNext(); ) {
            ActiveDome dome = it.next();
            dome.remainingTicks--;
            if (dome.remainingTicks <= 0) {
                list.remove(dome);
                continue;
            }
            tickDome(level, dome);
        }
    }

    @SuppressWarnings("unchecked")
    private static void tickDome(ServerLevel level, ActiveDome dome) {
        BlockPos c = dome.center;
        if (!level.isLoaded(c)) {
            return;
        }
        int t = dome.remainingTicks;
        AABB box = new AABB(c).inflate(RADIUS);

        // 1. Slow hostile mobs & nearly freeze incoming projectiles
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, box, e -> e instanceof Enemy && e.isAlive())) {
            if (t % 10 == 0) {
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3, true, true));
            }
            Vec3 vel = entity.getDeltaMovement();
            entity.setDeltaMovement(vel.x * 0.72, vel.y, vel.z * 0.72);
        }
        for (Projectile proj : level.getEntitiesOfClass(Projectile.class, box, p -> p.isAlive() && !dome.casterId.equals(p.getOwner() != null ? p.getOwner().getUUID() : null))) {
            Vec3 vel = proj.getDeltaMovement();
            if (vel.lengthSqr() > 0.002) {
                proj.setDeltaMovement(vel.scale(0.35));
            }
        }

        // 2. Accelerate ticking block entities (x4 speed -> +3 extra ticks every tick, staggered on every 2nd tick x6? Even smoother: +3 extra ticks on even ticks!)
        if (t % 2 == 0) {
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            RandomSource rand = level.getRandom();
            for (int dy = -3; dy <= 4; dy++) {
                for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                    for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                        if (dx * dx + dz * dz > RADIUS * RADIUS) {
                            continue;
                        }
                        cursor.set(c.getX() + dx, c.getY() + dy, c.getZ() + dz);
                        BlockState state = level.getBlockState(cursor);
                        if (state.isAir()) {
                            continue;
                        }
                        if (state.hasBlockEntity()) {
                            BlockEntity be = level.getBlockEntity(cursor);
                            if (be != null) {
                                BlockEntityTicker<BlockEntity> ticker = (BlockEntityTicker<BlockEntity>) state.getTicker(level, be.getType());
                                if (ticker != null) {
                                    BlockPos imm = cursor.immutable();
                                    for (int rep = 0; rep < 3; rep++) {
                                        ticker.tick(level, imm, state, be);
                                    }
                                }
                            }
                        } else if (state.isRandomlyTicking() && state.getBlock() instanceof BonemealableBlock && rand.nextInt(12) == 0) {
                            state.randomTick(level, cursor.immutable(), rand);
                        }
                    }
                }
            }
        }

        // 3. Shimmering golden-cyan dome perimeter ring particles
        if (t % 4 == 0) {
            double phase = t * 0.14;
            for (int i = 0; i < 16; i++) {
                double ang = phase + (i * Math.PI * 2.0 / 16.0);
                double px = c.getX() + 0.5 + Math.cos(ang) * RADIUS;
                double pz = c.getZ() + 0.5 + Math.sin(ang) * RADIUS;
                double py = c.getY() + 0.4 + Math.abs(Math.sin(ang * 2.0 + phase)) * 2.8;
                level.sendParticles(
                    i % 2 == 0 ? ParticleTypes.END_ROD : ParticleTypes.ELECTRIC_SPARK,
                    px, py, pz, 1, 0.02, 0.05, 0.02, 0.0
                );
            }
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof Level level) {
            DOMES.remove(level.dimension());
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        DOMES.clear();
    }
}
