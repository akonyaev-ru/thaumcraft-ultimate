package thaumcraft.ultimate;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import thaumcraft.Thaumcraft;
import thaumcraft.platform.Baubles;
import thaumcraft.registry.ModItems;

@EventBusSubscriber(modid = Thaumcraft.MODID)
public final class WitchingGadgetsEvents {
    private WitchingGadgetsEvents() {
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) {
            return;
        }
        boolean hasRaven = Baubles.hasAnyEquipped(player, ModItems.CLOAK_RAVEN.get());
        boolean hasLuck = Baubles.hasAnyEquipped(player, ModItems.WG_RING_LUCK.get());
        boolean hasHaste = Baubles.hasAnyEquipped(player, ModItems.WG_VAMBRACE_HASTE.get());
        boolean hasMagnet = Baubles.hasAnyCurio(player, s -> s.is(ModItems.WG_HUNGRY_BAG.get()) && HungryBagItem.isMagnetActive(s));

        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (s.isEmpty()) {
                continue;
            }
            if (s.is(ModItems.CLOAK_RAVEN.get())) {
                hasRaven = true;
            } else if (s.is(ModItems.WG_RING_LUCK.get())) {
                hasLuck = true;
            } else if (s.is(ModItems.WG_VAMBRACE_HASTE.get())) {
                hasHaste = true;
            } else if (s.is(ModItems.WG_HUNGRY_BAG.get()) && HungryBagItem.isMagnetActive(s)) {
                hasMagnet = true;
            }
        }

        if (hasRaven) {
            if (player.tickCount % 20 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 60, 1, true, false));
            }
            if (player.fallDistance > 2.2F) {
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 25, 0, true, false));
                player.resetFallDistance();
            }
        }

        if (hasLuck && player.tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.LUCK, 60, 1, true, false));
        }

        if (hasHaste && player.tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 60, 1, true, false));
        }

        if (hasMagnet && player.tickCount % 4 == 0 && player.level() instanceof ServerLevel serverLevel) {
            AABB area = player.getBoundingBox().inflate(8.0);
            for (ItemEntity item : serverLevel.getEntitiesOfClass(ItemEntity.class, area, e -> e.isAlive() && !e.hasPickUpDelay())) {
                item.setDeltaMovement(
                    (player.getX() - item.getX()) * 0.22,
                    (player.getY() + 0.5 - item.getY()) * 0.22,
                    (player.getZ() - item.getZ()) * 0.22
                );
                item.hurtMarked = true;
            }
        }
    }

    @SubscribeEvent
    static void onPlayerDamaged(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        if (event.getAmount() <= 0.5F) {
            return;
        }
        boolean hasWolf = Baubles.hasAnyEquipped(player, ModItems.CLOAK_WOLF.get());
        if (!hasWolf) {
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                if (player.getInventory().getItem(i).is(ModItems.CLOAK_WOLF.get())) {
                    hasWolf = true;
                    break;
                }
            }
        }
        if (hasWolf) {
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 1, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0, true, false));
            player.level().playSound(null, player.blockPosition(), SoundEvents.WOLF_GROWL, SoundSource.PLAYERS, 0.55F, 0.9F);
        }
    }
}
