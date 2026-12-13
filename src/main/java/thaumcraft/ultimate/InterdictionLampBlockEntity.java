package thaumcraft.ultimate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.registry.ModBlockEntities;

/**
 * Repels hostile mobs and enemy projectiles within a 12-block radius.
 */
public class InterdictionLampBlockEntity extends TcBlockEntity {
    public static final double RADIUS = 12.0;
    private int ticks;

    public InterdictionLampBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LAMP_OF_INTERDICTION.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, InterdictionLampBlockEntity lamp) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        lamp.ticks++;
        if (lamp.ticks % 5 != 0 || serverLevel.hasNeighborSignal(pos)) {
            return;
        }
        Vec3 center = Vec3.atCenterOf(pos);
        AABB box = new AABB(pos).inflate(RADIUS);
        boolean pushedAny = false;
        for (Entity entity : serverLevel.getEntitiesOfClass(Entity.class, box, Entity::isAlive)) {
            boolean hostileMob = entity instanceof Enemy;
            boolean hostileProj = entity instanceof Projectile proj && !(proj.getOwner() instanceof Player);
            if (!hostileMob && !hostileProj) {
                continue;
            }
            Vec3 delta = entity.position().subtract(center);
            double dist = delta.length();
            if (dist < 0.05 || dist > RADIUS) {
                continue;
            }
            double strength = hostileProj ? 0.85 : (0.45 * (1.0 - dist / (RADIUS + 2.0)) + 0.12);
            Vec3 push = delta.normalize().scale(strength);
            entity.setDeltaMovement(push.x, Math.max(entity.getDeltaMovement().y, 0.14), push.z);
            entity.hurtMarked = true;
            pushedAny = true;
        }
        if (pushedAny || lamp.ticks % 30 == 0) {
            serverLevel.sendParticles(ParticleTypes.END_ROD, center.x, center.y + 0.4, center.z, pushedAny ? 4 : 1, 0.3, 0.3, 0.3, 0.02);
        }
    }
}
