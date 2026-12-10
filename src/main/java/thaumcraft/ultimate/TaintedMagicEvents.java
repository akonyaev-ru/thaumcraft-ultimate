package thaumcraft.ultimate;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import thaumcraft.Thaumcraft;
import thaumcraft.platform.Baubles;
import thaumcraft.registry.ModItems;

@EventBusSubscriber(modid = Thaumcraft.MODID)
public final class TaintedMagicEvents {
    private static final AttributeModifier VOIDWALKER_STEP = new AttributeModifier(
        Thaumcraft.id("voidwalker_boots_step"), 0.6, AttributeModifier.Operation.ADD_VALUE
    );
    private static final AttributeModifier VOIDWALKER_SPEED = new AttributeModifier(
        Thaumcraft.id("voidwalker_boots_speed"), 0.35, AttributeModifier.Operation.ADD_MULTIPLIED_BASE
    );

    private TaintedMagicEvents() {
    }

    public static boolean hasFlyteCharm(Player player) {
        if (Baubles.hasAnyEquipped(player, ModItems.FLYTE_CHARM.get())) {
            return true;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(ModItems.FLYTE_CHARM.get())) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }

        // Boots of the Voidwalker: Step height +0.6, +35% speed, Jump Boost II, fall negation
        ItemStack boots = player.getItemBySlot(EquipmentSlot.FEET);
        boolean wearingVoidwalker = boots.is(ModItems.VOIDWALKER_BOOTS.get());

        AttributeInstance step = player.getAttribute(Attributes.STEP_HEIGHT);
        if (step != null) {
            boolean hasStep = step.hasModifier(VOIDWALKER_STEP.id());
            if (wearingVoidwalker && !player.isShiftKeyDown()) {
                if (!hasStep) {
                    step.addTransientModifier(VOIDWALKER_STEP);
                }
            } else if (hasStep) {
                step.removeModifier(VOIDWALKER_STEP.id());
            }
        }

        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) {
            boolean hasSpeed = speed.hasModifier(VOIDWALKER_SPEED.id());
            if (wearingVoidwalker) {
                if (!hasSpeed) {
                    speed.addTransientModifier(VOIDWALKER_SPEED);
                }
            } else if (hasSpeed) {
                speed.removeModifier(VOIDWALKER_SPEED.id());
            }
        }

        if (wearingVoidwalker) {
            player.resetFallDistance();
            if (player.tickCount % 20 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 60, 1, true, false));
            }
        }

        // Full Shadow Fortress set bonus (3+ pieces): Resistance I + Night Vision
        if (player.tickCount % 20 == 0) {
            int pieces = 0;
            if (player.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.SHADOW_FORTRESS_HELMET.get())) pieces++;
            if (player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.SHADOW_FORTRESS_CHESTPLATE.get())) pieces++;
            if (player.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.SHADOW_FORTRESS_LEGGINGS.get())) pieces++;
            if (wearingVoidwalker) pieces++;
            if (pieces >= 3) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false));
            }
        }
    }
}
