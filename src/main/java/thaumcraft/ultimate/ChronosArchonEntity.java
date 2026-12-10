package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import thaumcraft.entity.boss.ThaumcraftBoss;
import thaumcraft.network.NodeZapPayload;
import thaumcraft.platform.ModNetwork;
import thaumcraft.registry.ModItems;
import thaumcraft.registry.ModSounds;

/**
 * Endgame Boss #3: Chronos Archon (1000 HP, 3 phases).
 * Reflects enemy projectiles, triggers Time-Stop fields, strikes with golden temporal beams,
 * and rewinds its own health once (+150 HP) upon entering Phase 3!
 * Drops the legendary Hourglass of Eternity.
 */
public class ChronosArchonEntity extends ThaumcraftBoss {
    private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(ChronosArchonEntity.class, EntityDataSerializers.INT);

    private int attackCooldown = 32;
    private int timeStopCooldown = 140;
    private boolean rewoundOnce = false;

    public ChronosArchonEntity(EntityType<? extends ChronosArchonEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.YELLOW);
        this.xpReward = 1000;
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createBossAttributes()
            .add(Attributes.MAX_HEALTH, 1000.0)
            .add(Attributes.ARMOR, 16.0)
            .add(Attributes.ATTACK_DAMAGE, 15.0)
            .add(Attributes.MOVEMENT_SPEED, 0.40)
            .add(Attributes.FOLLOW_RANGE, 52.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PHASE, 1);
    }

    public int getPhase() {
        return this.entityData.get(DATA_PHASE);
    }

    @Override
    public void generateName() {
        // Keep clean localized boss name
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(true);
        if (this.level() instanceof ServerLevel serverLevel) {
            float ratio = this.getMaxHealth() > 0.0F ? this.getHealth() / this.getMaxHealth() : 1.0F;
            // One-time Time Rewind when dropping below 25% HP!
            if (!rewoundOnce && ratio <= 0.25F && this.isAlive()) {
                rewoundOnce = true;
                this.heal(150.0F);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.HOSTILE, 1.2F, 0.85F);
                serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.8, this.getZ(), 55, 2.0, 2.0, 2.0, 0.14);
            }

            float newRatio = this.getMaxHealth() > 0.0F ? this.getHealth() / this.getMaxHealth() : 1.0F;
            int newPhase = (rewoundOnce || newRatio <= 0.33F) ? 3 : (newRatio <= 0.66F ? 2 : 1);
            if (newPhase != getPhase()) {
                this.entityData.set(DATA_PHASE, newPhase);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 1.3F, 0.8F + newPhase * 0.2F);
                serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.7, this.getZ(), 38, 1.6, 1.6, 1.6, 0.1);
            }

            // Deflect incoming enemy projectiles back at the attacker!
            if (this.tickCount % 3 == 0) {
                AABB shield = this.getBoundingBox().inflate(3.0);
                for (Projectile proj : serverLevel.getEntitiesOfClass(Projectile.class, shield, p -> p.isAlive() && p.getOwner() != this)) {
                    Vec3 v = proj.getDeltaMovement();
                    proj.setDeltaMovement(-v.x * 1.35, -v.y * 1.15 + 0.1, -v.z * 1.35);
                    proj.setOwner(this);
                    proj.hurtMarked = true;
                    serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, proj.getX(), proj.getY(), proj.getZ(), 6, 0.15, 0.15, 0.15, 0.05);
                }
            }
            if (this.tickCount % 5 == 0) {
                serverLevel.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.7, this.getZ(), 3 + getPhase(), 1.2, 1.2, 1.2, 0.03);
            }
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.getSpawnTimer() > 0 || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Player target = serverLevel.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 46.0, e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator());
        if (target == null) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.85));
            return;
        }
        double desiredY = target.getY() + 3.6;
        Vec3 toTarget = new Vec3(target.getX() - this.getX(), desiredY - this.getY(), target.getZ() - this.getZ());
        double dist = Math.max(0.1, toTarget.length());
        double speed = dist > 11.0 ? 0.28 : (dist < 5.5 ? -0.12 : 0.09);
        Vec3 orbit = new Vec3(-toTarget.z, 0.0, toTarget.x).normalize().scale(0.14 * Math.cos(this.tickCount * 0.05));
        this.setDeltaMovement(toTarget.normalize().scale(speed).add(orbit));

        int phase = getPhase();
        if (--attackCooldown <= 0) {
            attackCooldown = phase == 3 ? 18 : (phase == 2 ? 28 : 38);
            float dmg = phase == 3 ? 13.0F : (phase == 2 ? 11.0F : 9.0F);
            target.hurt(serverLevel.damageSources().indirectMagic(this, this), dmg);
            NodeZapPayload zap = new NodeZapPayload(
                (float) this.getX(), (float) (this.getY() + 1.8), (float) this.getZ(),
                (float) target.getX(), (float) (target.getY() + 1.0), (float) target.getZ()
            );
            ModNetwork.sendToNear(serverLevel, null, this.getX(), this.getY(), this.getZ(), 48.0, zap);
            serverLevel.playSound(null, this.blockPosition(), ModSounds.ZAP.get(), SoundSource.HOSTILE, 0.85F, 1.35F);
        }

        if (--timeStopCooldown <= 0) {
            timeStopCooldown = phase == 3 ? 95 : 150;
            // Time-Stop Field + lightning blink strike!
            List<Player> players = serverLevel.getEntitiesOfClass(
                Player.class,
                this.getBoundingBox().inflate(18.0),
                p -> p.isAlive() && !p.isCreative() && !p.isSpectator()
            );
            for (Player p : players) {
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
                p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 60, 1));
            }
            if (phase >= 2) {
                double a = serverLevel.random.nextDouble() * Math.PI * 2.0;
                this.teleportTo(target.getX() + Math.cos(a) * 7.5, target.getY() + 3.5, target.getZ() + Math.sin(a) * 7.5);
                LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(serverLevel);
                if (bolt != null) {
                    bolt.moveTo(target.getX(), target.getY(), target.getZ());
                    bolt.setVisualOnly(false);
                    serverLevel.addFreshEntity(bolt);
                }
            }
            serverLevel.playSound(null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 0.7F, 1.4F);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("RewoundOnce", rewoundOnce);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        rewoundOnce = tag.getBoolean("RewoundOnce");
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        this.spawnAtLocation(new ItemStack(ModItems.CHRONOS_HOURGLASS.get(), 1));
        this.spawnAtLocation(new ItemStack(ModItems.PRIMAL_AURA_HEART.get(), 2));
        this.spawnAtLocation(new ItemStack(ModItems.ICHOR.get(), 6));
    }
}
