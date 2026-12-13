package thaumcraft.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import thaumcraft.Thaumcraft;

/**
 * Pure QoL helper: pressing Shift + Drop (Shift+Q by default) drops the entire stack
 * from the active hotbar slot or the hovered container slot (especially helpful on macOS
 * where vanilla Cmd+Q quits the game). Leaves Shift+Ctrl+Q untouched for Inventory Essentials.
 */
@EventBusSubscriber(modid = Thaumcraft.MODID, value = Dist.CLIENT)
public final class ShiftDropHandler {
    private ShiftDropHandler() {
    }

    @SubscribeEvent
    static void onClientTick(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return;
        }
        if (Screen.hasShiftDown() && !Screen.hasControlDown()) {
            while (mc.options.keyDrop.consumeClick()) {
                if (!mc.player.isSpectator() && mc.player.drop(true)) {
                    mc.player.swing(InteractionHand.MAIN_HAND);
                }
            }
        }
    }

    @SubscribeEvent
    static void onScreenKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> container)) {
            return;
        }
        if (!Screen.hasShiftDown() || Screen.hasControlDown()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) {
            return;
        }
        InputConstants.Key key = InputConstants.getKey(event.getKeyCode(), event.getScanCode());
        if (!mc.options.keyDrop.isActiveAndMatches(key)) {
            return;
        }
        Slot slot = container.getSlotUnderMouse();
        if (slot != null && slot.hasItem()) {
            mc.gameMode.handleInventoryMouseClick(container.getMenu().containerId, slot.index, 1, ClickType.THROW, mc.player);
            event.setCanceled(true);
        }
    }
}
