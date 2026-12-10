package thaumcraft.taint;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Registry allowing addons (such as Forbidden Magic) to declare blocks as Taint origins
 * and trigger taint spread into nearby blocks.
 */
public final class TaintOriginRegistry {
    private static final Set<Block> ORIGINS = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private TaintOriginRegistry() {
    }

    public static void register(Block block) {
        if (block != null) {
            ORIGINS.add(block);
        }
    }

    public static void unregister(Block block) {
        if (block != null) {
            ORIGINS.remove(block);
        }
    }

    public static boolean isOrigin(BlockState state) {
        if (state == null) {
            return false;
        }
        return ORIGINS.contains(state.getBlock()) || TaintSpread.isTaintBlock(state);
    }

    public static boolean spread(ServerLevel level, BlockPos origin, BlockPos target) {
        if (level == null || origin == null || target == null) {
            return false;
        }
        if (!level.hasChunkAt(origin) || !level.hasChunkAt(target)) {
            return false;
        }
        if (!isOrigin(level.getBlockState(origin))) {
            return false;
        }
        if (TaintSpread.spreadFibres(level, target)) {
            TaintBiomes.set(level, target, TaintBiomes.TAINTED_LAND);
            return true;
        }
        return TaintSpread.taintFromFlux(level, target);
    }
}
