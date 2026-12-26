package thaumcraft.ultimate;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import thaumcraft.Thaumcraft;
import thaumcraft.registry.ModItems;

@EventBusSubscriber(modid = Thaumcraft.MODID)
public final class KamiArmorEvents {
    private static final AttributeModifier ICHOR_STEP = new AttributeModifier(
        Thaumcraft.id("ichor_boots_step"), 0.6, AttributeModifier.Operation.ADD_VALUE
    );
    private static final AttributeModifier ICHOR_SPEED = new AttributeModifier(
        Thaumcraft.id("ichor_boots_speed"), 0.4, AttributeModifier.Operation.ADD_MULTIPLIED_BASE
    );
    private static final Set<UUID> FLIGHT_GRANTED = new HashSet<>();

    private KamiArmorEvents() {
    }

    @SubscribeEvent
    static void onLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        FLIGHT_GRANTED.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }

        // Helmet: Water Breathing, Night Vision, and passive saturation
        ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
        if (head.is(ModItems.ICHOR_HELMET.get())) {
            if (player.tickCount % 20 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 220, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, true, false));
            }
            if (player.tickCount % 80 == 0 && player.getFoodData().needsFood()) {
                player.getFoodData().eat(1, 0.5F);
            }
        }

        // Chestplate / Flyte Charm / Mega-Node Aura Beacon Tier 3+ (5,000+ Vis): creative flight
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        boolean wearingChest = chest.is(ModItems.ICHOR_CHESTPLATE.get())
            || TaintedMagicEvents.hasFlyteCharm(player)
            || AuraBeaconBlockEntity.hasFlightField(player);
        UUID id = player.getUUID();
        if (wearingChest) {
            if (!player.isCreative() && !player.isSpectator()) {
                FLIGHT_GRANTED.add(id);
                if (!player.getAbilities().mayfly) {
                    player.getAbilities().mayfly = true;
                    player.onUpdateAbilities();
                }
            }
        } else if (FLIGHT_GRANTED.remove(id)) {
            if (!player.isCreative() && !player.isSpectator()) {
                player.getAbilities().mayfly = false;
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            }
        }

        // Leggings: Fire/Lava immunity + poison/wither cleansing
        ItemStack legs = player.getItemBySlot(EquipmentSlot.LEGS);
        if (legs.is(ModItems.ICHOR_LEGGINGS.get())) {
            if (player.isOnFire()) {
                player.clearFire();
            }
            if (player.tickCount % 20 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 220, 0, true, false));
                player.removeEffect(MobEffects.POISON);
                player.removeEffect(MobEffects.WITHER);
            }
        }

        // Boots: Step height +0.6, +40% movement speed, fall negation
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        boolean wearingBoots = boots.is(ModItems.ICHOR_BOOTS.get());
        AttributeInstance step = player.getAttribute(Attributes.STEP_HEIGHT);
        if (step != null) {
            boolean hasStep = step.hasModifier(ICHOR_STEP.id());
            if (wearingBoots && !player.isShiftKeyDown()) {
                if (!hasStep) {
                    step.addTransientModifier(ICHOR_STEP);
                }
            } else if (hasStep) {
                step.removeModifier(ICHOR_STEP.id());
            }
        }
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            boolean hasSpeed = speed.hasModifier(ICHOR_SPEED.id());
            if (wearingBoots) {
                if (!hasSpeed) {
                    speed.addTransientModifier(ICHOR_SPEED);
                }
            } else if (hasSpeed) {
                speed.removeModifier(ICHOR_SPEED.id());
            }
        }
        if (wearingBoots) {
            player.resetFallDistance();
        }
    }

    @SubscribeEvent
    static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (event.getSource().is(DamageTypeTags.IS_FALL) && player.getItemBySlot(EquipmentSlot.FEET).is(ModItems.ICHOR_BOOTS.get())) {
            event.setCanceled(true);
            return;
        }
        if (event.getSource().is(DamageTypeTags.IS_FIRE) && player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.ICHOR_LEGGINGS.get())) {
            event.setCanceled(true);
            return;
        }
        if (event.getSource().is(DamageTypeTags.IS_PROJECTILE) && player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.ICHOR_CHESTPLATE.get())) {
            if (event.getSource().getDirectEntity() != null) {
                Vec3 back = event.getSource().getDirectEntity().getDeltaMovement().scale(-1.2);
                event.getSource().getDirectEntity().setDeltaMovement(back);
            }
            event.setCanceled(true);
        }
    }
}
