package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import thaumcraft.entity.boss.ThaumcraftBoss;
import thaumcraft.network.NodeZapPayload;
import thaumcraft.platform.ModNetwork;
import thaumcraft.registry.ModEntities;
import thaumcraft.registry.ModItems;
import thaumcraft.registry.ModSounds;

/**
 * Endgame Boss #2: Taint Matriarch (800 HP, 3 phases).
 * Summons Taintacles & Taint Swarms, lashes with taint tentacles, and teleports in Phase 3.
 * Drops the legendary Taint Heart (Curios amulet granting Poison/Wither/Warp cleansing).
 */
public class TaintMatriarchEntity extends ThaumcraftBoss {
    private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(TaintMatriarchEntity.class, EntityDataSerializers.INT);

    private int attackCooldown = 35;
    private int minionCooldown = 140;
    private int burstCooldown = 95;

    public TaintMatriarchEntity(EntityType<? extends TaintMatriarchEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.PINK);
        this.xpReward = 800;
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createBossAttributes()
            .add(Attributes.MAX_HEALTH, 800.0)
            .add(Attributes.ARMOR, 14.0)
            .add(Attributes.ATTACK_DAMAGE, 14.0)
            .add(Attributes.MOVEMENT_SPEED, 0.36)
            .add(Attributes.FOLLOW_RANGE, 48.0);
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
            int newPhase = ratio <= 0.33F ? 3 : (ratio <= 0.66F ? 2 : 1);
            if (newPhase != getPhase()) {
                this.entityData.set(DATA_PHASE, newPhase);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.2F, 0.75F + newPhase * 0.15F);
                serverLevel.sendParticles(ParticleTypes.WITCH, this.getX(), this.getY() + 1.6, this.getZ(), 45, 1.5, 1.5, 1.5, 0.12);
            }
            if (this.tickCount % 5 == 0) {
                serverLevel.sendParticles(ParticleTypes.WITCH, this.getX(), this.getY() + 1.5, this.getZ(), 4 + getPhase(), 1.1, 1.1, 1.1, 0.05);
            }
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.getSpawnTimer() > 0 || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Player target = serverLevel.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 44.0, e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator());
        if (target == null) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.85));
            return;
        }
        // Hover at menacing elevation around player
        double desiredY = target.getY() + 3.2;
        Vec3 toTarget = new Vec3(target.getX() - this.getX(), desiredY - this.getY(), target.getZ() - this.getZ());
        double dist = Math.max(0.1, toTarget.length());
        double speed = dist > 10.0 ? 0.24 : (dist < 5.0 ? -0.10 : 0.08);
        Vec3 strafe = new Vec3(-toTarget.z, 0.0, toTarget.x).normalize().scale(0.10 * Math.sin(this.tickCount * 0.04));
        this.setDeltaMovement(toTarget.normalize().scale(speed).add(strafe));

        int phase = getPhase();
        if (--attackCooldown <= 0) {
            attackCooldown = phase == 3 ? 22 : (phase == 2 ? 32 : 42);
            float dmg = phase == 3 ? 12.0F : (phase == 2 ? 10.0F : 8.0F);
            target.hurt(serverLevel.damageSources().indirectMagic(this, this), dmg);
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, phase >= 2 ? 1 : 0));
            if (phase >= 2) {
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
            }
            NodeZapPayload zap = new NodeZapPayload(
                (float) this.getX(), (float) (this.getY() + 1.5), (float) this.getZ(),
                (float) target.getX(), (float) (target.getY() + 1.0), (float) target.getZ()
            );
            ModNetwork.sendToNear(serverLevel, null, this.getX(), this.getY(), this.getZ(), 48.0, zap);
            serverLevel.playSound(null, this.blockPosition(), ModSounds.ZAP.get(), SoundSource.HOSTILE, 0.85F, 0.65F);
        }

        if (--minionCooldown <= 0) {
            minionCooldown = phase == 3 ? 140 : 200;
            // Summon 1 Taintacle near player + 1 Taint Swarm in phase 2+
            BlockPos spawnPos = target.blockPosition().offset(serverLevel.random.nextInt(5) - 2, 0, serverLevel.random.nextInt(5) - 2);
            var tentacle = ModEntities.TAINTACLE.get().create(serverLevel);
            if (tentacle != null) {
                tentacle.moveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5, 0.0F, 0.0F);
                serverLevel.addFreshEntity(tentacle);
            }
            if (phase >= 2) {
                var swarm = ModEntities.TAINT_SWARM.get().create(serverLevel);
                if (swarm != null) {
                    swarm.moveTo(this.getX(), this.getY() + 1.0, this.getZ(), 0.0F, 0.0F);
                    serverLevel.addFreshEntity(swarm);
                }
            }
            serverLevel.playSound(null, spawnPos, SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 1.0F, 0.6F);
        }

        if (--burstCooldown <= 0) {
            burstCooldown = phase == 3 ? 75 : 115;
            if (phase == 3) {
                // Teleport near player + taint shockwave ring
                double a = serverLevel.random.nextDouble() * Math.PI * 2.0;
                this.teleportTo(target.getX() + Math.cos(a) * 6.5, target.getY() + 3.0, target.getZ() + Math.sin(a) * 6.5);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 0.7F);
            }
            AABB area = this.getBoundingBox().inflate(7.5);
            List<Player> nearby = serverLevel.getEntitiesOfClass(Player.class, area, p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
            for (Player p : nearby) {
                p.hurt(serverLevel.damageSources().magic(), phase == 3 ? 13.0F : 9.0F);
                p.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
            }
            serverLevel.sendParticles(ParticleTypes.WITCH, this.getX(), this.getY() + 1.5, this.getZ(), 36, 3.0, 1.5, 3.0, 0.1);
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        this.spawnAtLocation(new ItemStack(ModItems.TAINT_HEART.get(), 1));
        this.spawnAtLocation(new ItemStack(ModItems.SHARD_OF_CREATION.get(), 2));
        this.spawnAtLocation(new ItemStack(ModItems.TAINTED_GOO.get(), 8));
        this.spawnAtLocation(new ItemStack(ModItems.TAINT_TENDRIL.get(), 6));
    }
}
