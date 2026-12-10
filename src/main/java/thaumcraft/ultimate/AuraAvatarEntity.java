package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.core.BlockPos;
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

public class AuraAvatarEntity extends ThaumcraftBoss {
    private static final EntityDataAccessor<Integer> DATA_PHASE = SynchedEntityData.defineId(AuraAvatarEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_FROM_HYBRID = SynchedEntityData.defineId(AuraAvatarEntity.class, EntityDataSerializers.BOOLEAN);

    private int attackCooldown = 30;
    private int specialCooldown = 90;
    private int minionCooldown = 180;
    private int teleportCooldown = 100;

    public AuraAvatarEntity(EntityType<? extends AuraAvatarEntity> type, Level level) {
        super(type, level, BossEvent.BossBarColor.PURPLE);
        this.xpReward = 500;
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createBossAttributes()
            .add(Attributes.MAX_HEALTH, 600.0)
            .add(Attributes.ARMOR, 12.0)
            .add(Attributes.ATTACK_DAMAGE, 12.0)
            .add(Attributes.MOVEMENT_SPEED, 0.38)
            .add(Attributes.FOLLOW_RANGE, 48.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PHASE, 1);
        builder.define(DATA_FROM_HYBRID, false);
    }

    public int getPhase() {
        return this.entityData.get(DATA_PHASE);
    }

    public boolean isFromHybrid() {
        return this.entityData.get(DATA_FROM_HYBRID);
    }

    public void setFromHybrid(boolean fromHybrid) {
        this.entityData.set(DATA_FROM_HYBRID, fromHybrid);
    }

    @Override
    public void generateName() {
        // Keep clean localized boss name "Avatar of the Aura" / "Воплощение Ауры"
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        this.setNoGravity(true);
        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            float ratio = this.getMaxHealth() > 0.0F ? this.getHealth() / this.getMaxHealth() : 1.0F;
            int newPhase = ratio <= 0.33F ? 3 : (ratio <= 0.66F ? 2 : 1);
            if (newPhase != getPhase()) {
                this.entityData.set(DATA_PHASE, newPhase);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.2F, 0.9F + newPhase * 0.15F);
                serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, this.getX(), this.getY() + 1.5, this.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
            }
            if (this.tickCount % 4 == 0) {
                var particle = switch (getPhase()) {
                    case 1 -> ParticleTypes.ELECTRIC_SPARK;
                    case 2 -> ParticleTypes.WITCH;
                    default -> ParticleTypes.END_ROD;
                };
                serverLevel.sendParticles(particle, this.getX(), this.getY() + 1.5, this.getZ(), 5, 1.1, 1.1, 1.1, 0.04);
            }
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.getSpawnTimer() > 0 || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        Player target = serverLevel.getNearestPlayer(this.getX(), this.getY(), this.getZ(), 42.0, e -> e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator());
        if (target == null) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.85));
            return;
        }
        this.setTarget(target);

        int phase = getPhase();
        // Smooth hovering orbit at ~7.5 blocks distance and +2.8 blocks above target
        double orbitAngle = (this.tickCount * (phase == 3 ? 0.055 : 0.035));
        double desiredRadius = phase == 2 ? 6.5 : 8.0;
        double desiredX = target.getX() + Math.cos(orbitAngle) * desiredRadius;
        double desiredY = target.getY() + 3.0 + Math.sin(this.tickCount * 0.08) * 0.7;
        double desiredZ = target.getZ() + Math.sin(orbitAngle) * desiredRadius;
        Vec3 move = new Vec3(desiredX - this.getX(), desiredY - this.getY(), desiredZ - this.getZ());
        double dist = move.length();
        double speed = phase == 3 ? 0.34 : 0.24;
        if (dist > 0.2) {
            this.setDeltaMovement(move.normalize().scale(Math.min(speed, dist * 0.2)));
        }
        this.getLookControl().setLookAt(target, 30.0F, 30.0F);

        List<Player> nearbyPlayers = serverLevel.getEntitiesOfClass(
            Player.class,
            new AABB(this.blockPosition()).inflate(28.0),
            p -> p.isAlive() && !p.isCreative() && !p.isSpectator()
        );

        // Primary attack: Chain Aura Zap
        if (--attackCooldown <= 0) {
            attackCooldown = phase == 3 ? 26 : (phase == 2 ? 36 : 46);
            float dmg = phase == 3 ? 11.0F : (phase == 2 ? 9.0F : 7.5F);
            for (Player p : nearbyPlayers) {
                if (p.distanceTo(this) <= 24.0F) {
                    zapTarget(serverLevel, p, dmg);
                }
            }
        }

        // Phase-specific special ability
        if (--specialCooldown <= 0) {
            if (phase == 1) {
                specialCooldown = 100;
                strikeLightningNear(serverLevel, target);
            } else if (phase == 2) {
                specialCooldown = 85;
                // Hungry gravity pull + Temporal slow
                for (Player p : nearbyPlayers) {
                    Vec3 pull = this.position().subtract(p.position()).normalize().scale(0.55);
                    p.setDeltaMovement(p.getDeltaMovement().add(pull.x, 0.22, pull.z));
                    p.hurtMarked = true;
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                }
                serverLevel.playSound(null, this.blockPosition(), ModSounds.WIND.get(), SoundSource.HOSTILE, 1.0F, 0.65F);
            } else {
                specialCooldown = 75;
                // Phase 3: Chaos pulse — lightning + close-range shockwave
                strikeLightningNear(serverLevel, target);
                for (Player p : nearbyPlayers) {
                    if (p.distanceTo(this) < 6.0F) {
                        Vec3 away = p.position().subtract(this.position()).normalize().scale(1.1);
                        p.setDeltaMovement(away.x, 0.45, away.z);
                        p.hurtMarked = true;
                        p.hurt(serverLevel.damageSources().indirectMagic(this, this), 10.0F);
                    }
                }
                serverLevel.sendParticles(ParticleTypes.SONIC_BOOM, this.getX(), this.getY() + 1.5, this.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 0.85F, 1.3F);
            }
        }

        // Phase 2+: summon Wisps periodically
        if (phase >= 2 && --minionCooldown <= 0) {
            minionCooldown = 260;
            for (int i = 0; i < 2; i++) {
                var wisp = ModEntities.WISP.get().create(serverLevel);
                if (wisp != null) {
                    double a = this.getRandom().nextDouble() * Math.PI * 2.0;
                    wisp.moveTo(this.getX() + Math.cos(a) * 3.0, this.getY() + 1.0, this.getZ() + Math.sin(a) * 3.0, 0.0F, 0.0F);
                    wisp.setTarget(target);
                    serverLevel.addFreshEntity(wisp);
                }
            }
            serverLevel.playSound(null, this.blockPosition(), ModSounds.WISPLIVE.get(), SoundSource.HOSTILE, 1.0F, 1.0F);
        }

        // Phase 3: short chaos blink around arena
        if (phase == 3 && --teleportCooldown <= 0) {
            teleportCooldown = 95;
            double a = this.getRandom().nextDouble() * Math.PI * 2.0;
            double nx = target.getX() + Math.cos(a) * 9.0;
            double ny = target.getY() + 3.5;
            double nz = target.getZ() + Math.sin(a) * 9.0;
            BlockPos dest = BlockPos.containing(nx, ny, nz);
            if (serverLevel.isEmptyBlock(dest) && serverLevel.isEmptyBlock(dest.above())) {
                serverLevel.sendParticles(ParticleTypes.PORTAL, this.getX(), this.getY() + 1.5, this.getZ(), 24, 0.8, 0.8, 0.8, 0.2);
                this.teleportTo(nx, ny, nz);
                serverLevel.playSound(null, dest, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.0F, 0.85F);
            }
        }
    }

    private void zapTarget(ServerLevel level, Player target, float damage) {
        NodeZapPayload zap = new NodeZapPayload(
            (float) this.getX(), (float) (this.getY() + 1.5), (float) this.getZ(),
            (float) target.getX(), (float) (target.getY() + 1.0), (float) target.getZ()
        );
        ModNetwork.sendToNear(level, null, this.getX(), this.getY(), this.getZ(), 48.0, zap);
        target.hurt(level.damageSources().indirectMagic(this, this), damage);
        level.playSound(null, target.blockPosition(), ModSounds.ZAP.get(), SoundSource.HOSTILE, 0.7F, 0.85F);
    }

    private void strikeLightningNear(ServerLevel level, Player target) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            double ox = (this.getRandom().nextDouble() - 0.5) * 3.0;
            double oz = (this.getRandom().nextDouble() - 0.5) * 3.0;
            bolt.moveTo(target.getX() + ox, target.getY(), target.getZ() + oz);
            level.addFreshEntity(bolt);
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        int hearts = isFromHybrid() ? 2 : 1;
        this.spawnAtLocation(new ItemStack(ModItems.PRIMAL_AURA_HEART.get(), hearts));
        this.spawnAtLocation(new ItemStack(ModItems.ICHOR.get(), 4 + this.getRandom().nextInt(5)));
        this.spawnAtLocation(new ItemStack(ModItems.BALANCED_SHARD.get(), 3));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("FromHybridNode", isFromHybrid());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setFromHybrid(tag.getBoolean("FromHybridNode"));
    }
}
