package thaumcraft.ultimate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import thaumcraft.Thaumcraft;

@EventBusSubscriber(modid = Thaumcraft.MODID)
public final class HorizonsEvents {
    public static final String KEY_QUICKSILVER = "th_quicksilver_limbs";
    public static final String KEY_DIAMOND = "th_diamond_skin";
    public static final String KEY_CHAMELEON = "th_chameleon_skin";
    public static final String KEY_ENDER = "th_ender_heart";
    private static final String KEY_ENDER_CD = "th_ender_heart_cd";

    private static final AttributeModifier DIAMOND_HEALTH = new AttributeModifier(
        Thaumcraft.id("th_diamond_skin_health"), 4.0, AttributeModifier.Operation.ADD_VALUE
    );

    private HorizonsEvents() {
    }

    @SubscribeEvent
    static void onPlayerClone(PlayerEvent.Clone event) {
        CompoundTag oldData = event.getOriginal().getPersistentData();
        CompoundTag newData = event.getEntity().getPersistentData();
        for (String key : new String[] {KEY_QUICKSILVER, KEY_DIAMOND, KEY_CHAMELEON, KEY_ENDER}) {
            if (oldData.getBoolean(key)) {
                newData.putBoolean(key, true);
            }
        }
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        int cd = data.getInt(KEY_ENDER_CD);
        if (cd > 0) {
            data.putInt(KEY_ENDER_CD, cd - 1);
        }

        if (data.getBoolean(KEY_QUICKSILVER) && player.tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 60, 1, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 60, 0, true, false));
        }

        boolean hasDiamond = data.getBoolean(KEY_DIAMOND);
        AttributeInstance maxHp = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHp != null) {
            if (hasDiamond) {
                if (!maxHp.hasModifier(DIAMOND_HEALTH.id())) {
                    maxHp.addTransientModifier(DIAMOND_HEALTH);
                }
                if (player.tickCount % 20 == 0) {
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, false));
                }
            } else if (maxHp.hasModifier(DIAMOND_HEALTH.id())) {
                maxHp.removeModifier(DIAMOND_HEALTH.id());
            }
        }

        if (data.getBoolean(KEY_CHAMELEON) && player.isShiftKeyDown()) {
            if (player.tickCount % 10 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 30, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, true, false));
            }
        }
    }

    @SubscribeEvent
    static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        CompoundTag data = player.getPersistentData();
        if (!data.getBoolean(KEY_ENDER) || data.getInt(KEY_ENDER_CD) > 0) {
            return;
        }
        float projected = player.getHealth() - event.getAmount();
        if (projected <= player.getMaxHealth() * 0.30F) {
            event.setCanceled(true);
            data.putInt(KEY_ENDER_CD, 900); // 45s cooldown
            player.heal(6.0F);
            // Emergency short-range blink to a safe nearby spot
            for (int tries = 0; tries < 10; tries++) {
                double a = player.getRandom().nextDouble() * Math.PI * 2.0;
                double dist = 5.0 + player.getRandom().nextDouble() * 5.0;
                double nx = player.getX() + Math.cos(a) * dist;
                double nz = player.getZ() + Math.sin(a) * dist;
                BlockPos dest = BlockPos.containing(nx, player.getY() + 1.0, nz);
                if (serverLevel.isEmptyBlock(dest) && serverLevel.isEmptyBlock(dest.above())) {
                    serverLevel.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 24, 0.5, 0.8, 0.5, 0.15);
                    player.teleportTo(nx, dest.getY(), nz);
                    serverLevel.playSound(null, dest, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.1F);
                    break;
                }
            }
        }
    }
}
