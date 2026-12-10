package thaumcraft.ultimate;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AnvilRepairEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import thaumcraft.Thaumcraft;

/**
 * Removes Minecraft's frustrating "Too Expensive!" Anvil cap by keeping DataComponents.REPAIR_COST
 * gently capped at <= 8 and resetting it after Anvil operations so endgame Thaumcraft gear can
 * always be repaired and enchanted freely.
 */
@EventBusSubscriber(modid = Thaumcraft.MODID)
public final class AnvilComfortEvents {
    private static final int MAX_REPAIR_PENALTY = 8;

    private AnvilComfortEvents() {
    }

    @SubscribeEvent
    public static void onAnvilRepair(AnvilRepairEvent event) {
        ItemStack out = event.getOutput();
        if (!out.isEmpty() && out.getOrDefault(DataComponents.REPAIR_COST, 0) > MAX_REPAIR_PENALTY) {
            out.set(DataComponents.REPAIR_COST, MAX_REPAIR_PENALTY);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.tickCount % 40 != 0) {
            return;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack st = player.getInventory().getItem(i);
            if (!st.isEmpty() && st.getOrDefault(DataComponents.REPAIR_COST, 0) > MAX_REPAIR_PENALTY) {
                st.set(DataComponents.REPAIR_COST, MAX_REPAIR_PENALTY);
            }
        }
    }
}
