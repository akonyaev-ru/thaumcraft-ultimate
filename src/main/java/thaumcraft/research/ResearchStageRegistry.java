package thaumcraft.research;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;

/**
 * Registry for addon-provided multi-stage research keys (used by Forbidden Magic and similar addons).
 */
public final class ResearchStageRegistry {
    private static final Set<String> AUTOMATIC_STAGES = Collections.synchronizedSet(new LinkedHashSet<>());

    private ResearchStageRegistry() {
    }

    public static void registerAutomaticStages(List<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return;
        }
        for (String key : keys) {
            if (key != null && !key.isBlank()) {
                AUTOMATIC_STAGES.add(key);
            }
        }
    }

    public static Set<String> automaticStages() {
        synchronized (AUTOMATIC_STAGES) {
            return Set.copyOf(AUTOMATIC_STAGES);
        }
    }

    public static void unlockEligible(ServerPlayer player) {
        if (AUTOMATIC_STAGES.isEmpty()) {
            return;
        }
        boolean progress = true;
        int guard = 0;
        while (progress && guard++ < 16) {
            progress = false;
            for (String key : automaticStages()) {
                if (!ResearchManager.isComplete(player, key) && ResearchManager.hasRequisites(player, key)) {
                    if (ResearchManager.complete(player, key, false)) {
                        progress = true;
                    }
                }
            }
        }
    }
}
