package thaumcraft.ultimate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import thaumcraft.Thaumcraft;
import thaumcraft.aspect.Aspect;
import thaumcraft.item.gear.RunicShield;
import thaumcraft.registry.ModEffects;
import thaumcraft.registry.ModItems;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.Wands;

@EventBusSubscriber(modid = Thaumcraft.MODID)
public final class UltimateIchorEvents {
    private static final AttributeModifier ULTIMATE_STEP = new AttributeModifier(
        Thaumcraft.id("ultimate_ichor_boots_step"), 0.6, AttributeModifier.Operation.ADD_VALUE
    );
    private static final AttributeModifier ULTIMATE_SPEED = new AttributeModifier(
        Thaumcraft.id("ultimate_ichor_boots_speed"), 0.5, AttributeModifier.Operation.ADD_MULTIPLIED_BASE
    );
    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final Aspect[] PRIMALS = {
        Aspect.AIR, Aspect.EARTH, Aspect.FIRE, Aspect.WATER, Aspect.ORDER, Aspect.ENTROPY
    };
    private static final float REDUCTION_PER_PIECE = 0.23F;
    private static final float MAX_DAMAGE_ABSORB = 1000.0F;
    private static final Map<UUID, Long> PULSE_COOLDOWN = new HashMap<>();

    private UltimateIchorEvents() {
    }

    public static int countPieces(Player player) {
        int count = 0;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            if (player.getItemBySlot(slot).getItem() instanceof UltimateIchorArmorItem) {
                count++;
            }
        }
        return count;
    }

    public static boolean hasWarpImmunity(Player player) {
        return player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.ULTIMATE_ICHOR_CHESTPLATE.get())
            || countPieces(player) >= 4;
    }

    @SubscribeEvent
    static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        PULSE_COOLDOWN.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }

        // Helmet: Water Breathing, Night Vision, auto-feed, auto-heal
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (head.is(ModItems.ULTIMATE_ICHOR_HELMET.get())) {
            if (player.tickCount % 20 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 220, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, true, false));
            }
            if (player.tickCount % 40 == 0 && player.getFoodData().needsFood()) {
                player.getFoodData().eat(2, 1.0F);
            }
            if (player.tickCount % 15 == 0 && player.isAlive() && player.getHealth() < player.getMaxHealth()) {
                player.heal(1.0F);
            }
        }

        // Chestplate: Warp & Taint cleansing (flight handled seamlessly in KamiArmorEvents)
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (chest.is(ModItems.ULTIMATE_ICHOR_CHESTPLATE.get()) && player.tickCount % 20 == 0) {
            clearWarpEffects(player);
        }

        // Leggings: Fire/Lava immunity + negative status cleansing
        ItemStack legs = player.getItemBySlot(EquipmentSlot.LEGS);
        if (legs.is(ModItems.ULTIMATE_ICHOR_LEGGINGS.get())) {
            if (player.isOnFire()) {
                player.clearFire();
            }
            if (player.tickCount % 20 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 220, 0, true, false));
                player.removeEffect(MobEffects.POISON);
                player.removeEffect(MobEffects.WITHER);
                player.removeEffect(MobEffects.WEAKNESS);
                player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                player.removeEffect(MobEffects.BLINDNESS);
                player.removeEffect(MobEffects.CONFUSION);
            }
        }

        // Boots: +50% speed, step assist +0.6, fall immunity
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        boolean wearingBoots = boots.is(ModItems.ULTIMATE_ICHOR_BOOTS.get());
        AttributeInstance step = player.getAttribute(Attributes.STEP_HEIGHT);
        if (step != null) {
            boolean hasStep = step.hasModifier(ULTIMATE_STEP.id());
            if (wearingBoots && !player.isShiftKeyDown()) {
                if (!hasStep) {
                    step.addTransientModifier(ULTIMATE_STEP);
                }
            } else if (hasStep) {
                step.removeModifier(ULTIMATE_STEP.id());
            }
        }
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            boolean hasSpeed = speed.hasModifier(ULTIMATE_SPEED.id());
            if (wearingBoots) {
                if (!hasSpeed) {
                    speed.addTransientModifier(ULTIMATE_SPEED);
                }
            } else if (hasSpeed) {
                speed.removeModifier(ULTIMATE_SPEED.id());
            }
        }
        if (wearingBoots) {
            player.resetFallDistance();
        }

        // Full 4-piece set bonus: passive inventory-wide Wand Vis recharge + accelerated Runic Shield regen
        if (player instanceof ServerPlayer serverPlayer && countPieces(serverPlayer) >= 4) {
            if (serverPlayer.tickCount % 20 == 0) {
                rechargeInventoryWands(serverPlayer);
            }
            if (serverPlayer.tickCount % 25 == 0) {
                RunicShield.rechargeBonus(serverPlayer, 1);
            }
        }
    }

    private static void clearWarpEffects(Player player) {
        player.removeEffect(ModEffects.BLURRED_VISION);
        player.removeEffect(ModEffects.DEATH_GAZE);
        player.removeEffect(ModEffects.VIS_EXHAUST);
        player.removeEffect(ModEffects.SUN_SCORNED);
        player.removeEffect(ModEffects.THAUMARHIA);
        player.removeEffect(ModEffects.UNNATURAL_HUNGER);
        player.removeEffect(ModEffects.TAINT_POISON);
        player.removeEffect(ModEffects.INFECTIOUS_VIS_EXHAUST);
    }

    private static void rechargeInventoryWands(ServerPlayer player) {
        int size = player.getInventory().getContainerSize();
        for (int i = 0; i < size; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.getItem() instanceof WandItem) {
                for (Aspect aspect : PRIMALS) {
                    Wands.addVis(stack, aspect, 100, true);
                }
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }

        if (event.getSource().is(DamageTypeTags.IS_FALL) && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.ULTIMATE_ICHOR_BOOTS.get())) {
            event.setCanceled(true);
            return;
        }
        if (event.getSource().is(DamageTypeTags.IS_FIRE) && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.ULTIMATE_ICHOR_LEGGINGS.get())) {
            event.setCanceled(true);
            return;
        }
        if (event.getSource().is(DamageTypeTags.IS_PROJECTILE) && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.ULTIMATE_ICHOR_CHESTPLATE.get())) {
            if (event.getSource().getDirectEntity() != null) {
                Vec3 back = event.getSource().getDirectEntity().getDeltaMovement().scale(-1.3);
                event.getSource().getDirectEntity().setDeltaMovement(back);
            }
            event.setCanceled(true);
            return;
        }

        int pieces = countPieces(player);
        if (pieces <= 0 || event.getAmount() <= 0.0F) {
            return;
        }

        // Gem-grade percentage damage absorption: 23% per piece -> 92% for full set (up to 1000 dmg absorbed)
        float reduction = Math.min(0.92F, pieces * REDUCTION_PER_PIECE);
        float absorbed = Math.min(MAX_DAMAGE_ABSORB, event.getAmount() * reduction);
        float remaining = Math.max(0.0F, event.getAmount() - absorbed);
        if (remaining < 0.05F) {
            event.setCanceled(true);
            return;
        }
        event.setAmount(remaining);

        // Emergency Astral Pulse on full set when dropping below 50% HP (5s cooldown)
        if (pieces >= 4 && player.getHealth() - remaining < player.getMaxHealth() * 0.5F && player.level() instanceof ServerLevel serverLevel) {
            long now = serverLevel.getGameTime();
            long last = PULSE_COOLDOWN.getOrDefault(player.getUUID(), 0L);
            if (now - last >= 100L) {
                PULSE_COOLDOWN.put(player.getUUID(), now);
                player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 60, 1, true, false));
                AABB area = player.getBoundingBox().inflate(5.0);
                List<LivingEntity> nearby = serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e instanceof Enemy);
                for (LivingEntity mob : nearby) {
                    Vec3 push = mob.position().subtract(player.position());
                    if (push.lengthSqr() > 1.0E-4) {
                        Vec3 dir = push.normalize().scale(1.1);
                        mob.push(dir.x, 0.35, dir.z);
                    }
                }
                serverLevel.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 24, 1.2, 0.8, 1.2, 0.12);
            }
        }
    }
}
