package thaumcraft.essentia;

import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import thaumcraft.Thaumcraft;
import thaumcraft.ultimate.ArcaneLiftEvents;
import thaumcraft.ultimate.AuraBeaconBlockEntity;
import thaumcraft.ultimate.EssentiaCrystallariumBlockEntity;
import thaumcraft.ultimate.SanctuaryObeliskBlockEntity;

@EventBusSubscriber(modid = Thaumcraft.MODID)
public final class EssentiaEvents {
    private EssentiaEvents() {
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (event.getLevel() instanceof Level level) {
            EssentiaHandler.clearLevel(level);
            EssentiaCrystallariumBlockEntity.clearLevel(level);
            AuraBeaconBlockEntity.clearLevel(level);
            SanctuaryObeliskBlockEntity.clearLevel(level);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        EssentiaHandler.clearAll();
        EssentiaCrystallariumBlockEntity.clearAll();
        AuraBeaconBlockEntity.clearAll();
        SanctuaryObeliskBlockEntity.clearAll();
        ArcaneLiftEvents.clearAll();
    }
}
