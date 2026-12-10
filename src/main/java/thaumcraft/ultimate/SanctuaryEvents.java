package thaumcraft.ultimate;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import thaumcraft.Thaumcraft;

/**
 * Sanctuary Obelisk world-protection hooks:
 * - Removes protected blocks from explosion blast lists (Creepers, TNT, Ghasts, Withers).
 * - Denies mob griefing (Enderman block theft, Creeper/Ravager/Silverfish block damage) inside Sanctuary radius.
 */
@EventBusSubscriber(modid = Thaumcraft.MODID)
public final class SanctuaryEvents {
    private SanctuaryEvents() {
    }

    @SubscribeEvent
    static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        Level level = event.getLevel();
        if (level.isClientSide()) {
            return;
        }
        event.getAffectedBlocks().removeIf(pos -> SanctuaryObeliskBlockEntity.isProtected(level, pos));
    }

    @SubscribeEvent
    static void onMobGriefing(EntityMobGriefingEvent event) {
        Entity entity = event.getEntity();
        if (entity == null || entity.level().isClientSide()) {
            return;
        }
        if (SanctuaryObeliskBlockEntity.isProtected(entity.level(), entity.blockPosition())) {
            event.setCanGrief(false);
        }
    }
}
