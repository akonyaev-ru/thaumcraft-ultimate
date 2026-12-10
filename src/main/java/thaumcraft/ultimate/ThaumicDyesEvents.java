package thaumcraft.ultimate;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import thaumcraft.Thaumcraft;
import thaumcraft.aspect.Aspect;
import thaumcraft.item.gear.RunicShield;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.Wands;

/**
 * Set bonuses for Thaumic Dyes / Ancient Runic Armor sets:
 * - Runic Guardian: passive +1 Runic Shield regen every 2s & Resistance I on full set.
 * - Crimson Paladin: Fire Resistance (2+ pcs), Strength I (4 pcs), melee lifesteal (4% per piece).
 * - Archmage Robes: Speed I & soft landing with boots, Night Vision + gentle wand Vis recharge on full set.
 */
@EventBusSubscriber(modid = Thaumcraft.MODID)
public final class ThaumicDyesEvents {
    private static final EquipmentSlot[] ARMOR_SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };
    private static final Aspect[] PRIMALS = {
        Aspect.AIR, Aspect.EARTH, Aspect.FIRE, Aspect.WATER, Aspect.ORDER, Aspect.ENTROPY
    };

    private ThaumicDyesEvents() {
    }

    public static int countSetPieces(Player player, RunicArmorSetItem.SetKind kind) {
        int count = 0;
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            if (player.getItemBySlot(slot).getItem() instanceof RunicArmorSetItem piece && piece.setKind() == kind) {
                count++;
            }
        }
        return count;
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        int guardian = countSetPieces(serverPlayer, RunicArmorSetItem.SetKind.RUNIC_GUARDIAN);
        if (guardian >= 4) {
            if (serverPlayer.tickCount % 40 == 0) {
                RunicShield.rechargeBonus(serverPlayer, 1);
            }
            if (serverPlayer.tickCount % 20 == 0) {
                serverPlayer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0, true, false));
            }
        }

        int paladin = countSetPieces(serverPlayer, RunicArmorSetItem.SetKind.CRIMSON_PALADIN);
        if (paladin >= 2) {
            if (serverPlayer.isOnFire()) {
                serverPlayer.clearFire();
            }
            if (serverPlayer.tickCount % 20 == 0) {
                serverPlayer.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 80, 0, true, false));
                if (paladin >= 4) {
                    serverPlayer.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 80, 0, true, false));
                }
            }
        }

        int archmage = countSetPieces(serverPlayer, RunicArmorSetItem.SetKind.ARCHMAGE);
        if (serverPlayer.getItemBySlot(EquipmentSlot.FEET).getItem() instanceof RunicArmorSetItem boots
            && boots.setKind() == RunicArmorSetItem.SetKind.ARCHMAGE) {
            serverPlayer.resetFallDistance();
            if (serverPlayer.tickCount % 20 == 0) {
                serverPlayer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 0, true, false));
            }
        }
        if (archmage >= 4 && serverPlayer.tickCount % 20 == 0) {
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false));
            // Gentle ambient Vis regeneration into held wand
            ItemStack main = serverPlayer.getMainHandItem();
            ItemStack off = serverPlayer.getOffhandItem();
            ItemStack wand = main.getItem() instanceof WandItem ? main : (off.getItem() instanceof WandItem ? off : ItemStack.EMPTY);
            if (!wand.isEmpty()) {
                Aspect aspect = PRIMALS[serverPlayer.getRandom().nextInt(PRIMALS.length)];
                Wands.addVis(wand, aspect, 5, true);
            }
        }
    }

    @SubscribeEvent
    static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer attacker)) {
            return;
        }
        LivingEntity target = event.getEntity();
        if (target == attacker || event.getAmount() <= 0.0F) {
            return;
        }
        int paladin = countSetPieces(attacker, RunicArmorSetItem.SetKind.CRIMSON_PALADIN);
        if (paladin <= 0) {
            return;
        }
        // 4% lifesteal per piece (16% with full 4-piece Crimson Paladin set), capped at 6 HP per hit
        float heal = Math.min(6.0F, event.getAmount() * 0.04F * paladin);
        if (heal >= 0.25F && attacker.getHealth() < attacker.getMaxHealth()) {
            attacker.heal(heal);
            if (attacker.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                    ParticleTypes.CRIMSON_SPORE,
                    target.getX(),
                    target.getY() + target.getBbHeight() * 0.5,
                    target.getZ(),
                    6,
                    0.3,
                    0.3,
                    0.3,
                    0.02
                );
            }
        }
    }
}
