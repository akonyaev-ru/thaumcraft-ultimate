package thaumcraft.ultimate;

import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.compat.ValueInput;
import thaumcraft.compat.ValueOutput;
import thaumcraft.registry.ModBlockEntities;

/**
 * Thaumcraft 6 Automated Crossbow Turret logic:
 * - Basic Turret: 18-block range, fires every 25 ticks, 8.0 arcane bolt damage.
 * - Advanced Turret (Clockwork Mind): 28-block range, fires every 14 ticks, 13.0 arcane bolt damage +
 *   Slowness II + Glowing, targeting highest-threat visible monsters.
 */
public class CrossbowTurretBlockEntity extends TcBlockEntity {
    private int ticks;
    private int shotsFired;

    public CrossbowTurretBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CROSSBOW_TURRET.get(), pos, state);
    }

    public int getShotsFired() {
        return shotsFired;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        shotsFired = input.getIntOr("shotsFired", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("shotsFired", shotsFired);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CrossbowTurretBlockEntity turret) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        boolean advanced = state.getBlock() instanceof CrossbowTurretBlock b && b.isAdvanced();
        turret.ticks++;
        int interval = advanced ? 14 : 25;
        if (turret.ticks % interval != 0 || serverLevel.hasNeighborSignal(pos)) {
            return;
        }

        double range = advanced ? 28.0 : 18.0;
        Vec3 muzzle = new Vec3(pos.getX() + 0.5, pos.getY() + 0.92, pos.getZ() + 0.5);
        AABB box = new AABB(pos).inflate(range, range * 0.65, range);
        List<Monster> targets = serverLevel.getEntitiesOfClass(Monster.class, box, LivingEntity::isAlive);
        if (targets.isEmpty()) {
            return;
        }
        targets.sort(Comparator.comparingDouble(m -> m.distanceToSqr(muzzle)));

        Monster chosen = null;
        for (Monster candidate : targets) {
            Vec3 aim = candidate.getEyePosition().add(0.0, -0.2, 0.0);
            HitResult hit = serverLevel.clip(new ClipContext(muzzle, aim, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, candidate));
            if (hit.getType() == HitResult.Type.MISS || hit.getLocation().distanceToSqr(aim) < 2.25) {
                chosen = candidate;
                break;
            }
        }
        if (chosen == null) {
            return;
        }

        Vec3 aim = chosen.getEyePosition().add(0.0, -0.2, 0.0);
        double dist = muzzle.distanceTo(aim);
        int steps = Math.max(6, (int) (dist * 2.5));
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            Vec3 p = muzzle.lerp(aim, t);
            serverLevel.sendParticles(
                advanced ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.CRIT,
                p.x, p.y, p.z, 1, 0, 0, 0, 0
            );
        }

        float dmg = advanced ? 13.0F : 8.0F;
        chosen.hurt(serverLevel.damageSources().magic(), dmg);
        if (advanced) {
            chosen.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
            chosen.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0));
            serverLevel.sendParticles(ParticleTypes.ENCHANTED_HIT, aim.x, aim.y, aim.z, 8, 0.25, 0.25, 0.25, 0.05);
        }

        serverLevel.playSound(null, pos, SoundEvents.CROSSBOW_SHOOT, SoundSource.BLOCKS, 0.85F, advanced ? 1.25F : 1.0F);
        turret.shotsFired++;
        turret.setChanged();
    }
}
