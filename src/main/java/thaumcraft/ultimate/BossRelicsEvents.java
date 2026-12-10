package thaumcraft.ultimate;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import thaumcraft.Thaumcraft;
import thaumcraft.platform.Baubles;
import thaumcraft.registry.ModItems;
import thaumcraft.research.Warp;
import thaumcraft.research.WarpType;

/**
 * Passive effects for Endgame Boss trophies (Taint Heart & Hourglass of Eternity),
 * working seamlessly both in Curios slots and in the player's inventory.
 */
@EventBusSubscriber(modid = Thaumcraft.MODID)
public final class BossRelicsEvents {
    private BossRelicsEvents() {
    }

    private static boolean hasItem(Player player, Item item) {
        if (Baubles.hasAnyEquipped(player, item)) {
            return true;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (player.getInventory().getItem(i).is(item)) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || player.tickCount % 20 != 0) {
            return;
        }

        // Taint Heart: immunity to Poison/Wither/Nausea/Hunger + passive Warp cleansing
        if (hasItem(player, ModItems.TAINT_HEART.get())) {
            player.removeEffect(MobEffects.POISON);
            player.removeEffect(MobEffects.WITHER);
            player.removeEffect(MobEffects.CONFUSION);
            player.removeEffect(MobEffects.HUNGER);
            if (player instanceof ServerPlayer sp && player.tickCount % 80 == 0) {
                if (Warp.get(sp, WarpType.TEMPORARY) > 0) {
                    Warp.add(sp, -1, WarpType.TEMPORARY);
                } else if (Warp.get(sp, WarpType.STICKY) > 0) {
                    Warp.add(sp, -1, WarpType.STICKY);
                }
            }
        }

        // Hourglass of Eternity: Haste III + Speed II
        if (hasItem(player, ModItems.CHRONOS_HOURGLASS.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 80, 2, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 1, true, false));
        }
    }
}
