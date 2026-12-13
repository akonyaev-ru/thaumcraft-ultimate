package thaumcraft.ultimate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.compat.ValueInput;
import thaumcraft.compat.ValueOutput;
import thaumcraft.registry.ModBlockEntities;

/**
 * Thaumcraft 6 Flux Rift BlockEntity:
 * Pulses with dark void & portal particles, gently draws nearby hostile entities toward its core,
 * and stores stability/siphoned charge for Void Siphons.
 */
public class FluxRiftBlockEntity extends TcBlockEntity {
    private int ticks;
    private int stability = 100;
    private int stabilizedTicks;

    public FluxRiftBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUX_RIFT.get(), pos, state);
    }

    public int getStability() {
        return stability;
    }

    public boolean isStabilized() {
        return stabilizedTicks > 0;
    }

    public void stabilize() {
        stability = 100;
        stabilizedTicks = 60;
        setChanged();
    }

    public void drainForSiphon() {
        if (!isStabilized()) {
            stability = Math.max(10, stability - 2);
            setChanged();
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        stability = input.getIntOr("stability", 100);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("stability", stability);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FluxRiftBlockEntity rift) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        rift.ticks++;
        if (rift.stabilizedTicks > 0) {
            rift.stabilizedTicks--;
        }
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.6;
        double cz = pos.getZ() + 0.5;

        // Visual dark-purple swirling rift tear particles
        if (rift.ticks % 4 == 0) {
            double ang = (rift.ticks * 0.25) % (Math.PI * 2.0);
            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, cx + Math.cos(ang) * 0.6, cy + Math.sin(ang * 2.0) * 0.5, cz + Math.sin(ang) * 0.6, 2, 0.15, 0.25, 0.15, 0.02);
            serverLevel.sendParticles(ParticleTypes.SQUID_INK, cx, cy, cz, 1, 0.2, 0.5, 0.2, 0.01);
        }
        if (rift.ticks % 100 == 0) {
            serverLevel.playSound(null, pos, SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS, 0.35F, 0.55F);
        }

        // Gentle void pull on nearby monsters (disabled for players when stabilized)
        if (rift.ticks % 5 == 0) {
            AABB area = new AABB(pos).inflate(5.0);
            Vec3 center = new Vec3(cx, cy, cz);
            for (LivingEntity entity : serverLevel.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isAlive)) {
                if (entity instanceof Player p && (p.isCreative() || p.isSpectator() || rift.isStabilized())) {
                    continue;
                }
                double dist = entity.position().distanceTo(center);
                if (dist > 0.4 && dist < 5.0) {
                    Vec3 pull = center.subtract(entity.position()).normalize().scale(entity instanceof Player ? 0.04 : 0.12);
                    entity.setDeltaMovement(entity.getDeltaMovement().add(pull));
                    entity.hurtMarked = true;
                }
                if (dist < 1.2 && !(entity instanceof Player)) {
                    entity.hurt(serverLevel.damageSources().magic(), 2.0F);
                }
            }
        }
    }
}
