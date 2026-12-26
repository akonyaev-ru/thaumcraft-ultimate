package thaumcraft.ultimate;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.arcane.ArcaneWorkbenchBlockEntity;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.registry.ModBlocks;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.Wands;

/**
 * Thaumcraft 6 Arcane Workbench Charger logic:
 * 1. Passively recharges any wand placed in the Arcane Workbench below using nearby Aura Nodes (16 blocks)
 *    or Aura Beacons (32 blocks).
 * 2. Allows direct wandless Arcane Workbench crafting by drawing Vis straight from nearby Aura Nodes!
 */
public class WorkbenchChargerBlockEntity extends TcBlockEntity {
    public static final int NODE_RANGE = 16;
    private int ticks;

    public WorkbenchChargerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WORKBENCH_CHARGER.get(), pos, state);
    }

    public static @javax.annotation.Nullable BlockPos findAdjacentCharger(Level level, BlockPos workbenchPos) {
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            BlockPos adj = workbenchPos.relative(dir);
            if (level.getBlockState(adj).is(ModBlocks.WORKBENCH_CHARGER.get())) {
                return adj;
            }
        }
        return null;
    }

    public static boolean hasChargerAbove(Level level, BlockPos workbenchPos) {
        return findAdjacentCharger(level, workbenchPos) != null;
    }

    private static List<NodeBlockEntity> findNearbyNodes(ServerLevel level, BlockPos origin) {
        List<NodeBlockEntity> nodes = new ArrayList<>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -6; dy <= 8; dy++) {
            for (int dx = -NODE_RANGE; dx <= NODE_RANGE; dx++) {
                for (int dz = -NODE_RANGE; dz <= NODE_RANGE; dz++) {
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (level.isLoaded(cursor) && level.getBlockEntity(cursor) instanceof NodeBlockEntity node) {
                        nodes.add(node);
                    }
                }
            }
        }
        return nodes;
    }

    /**
     * Checks or consumes Vis directly from nearby Aura Nodes when crafting at a Workbench
     * equipped with an Arcane Workbench Charger (no wand required in the slot!).
     */
    public static boolean consumeAuraVis(ServerLevel level, BlockPos workbenchPos, AspectList cost, boolean doIt) {
        BlockPos chargerPos = findAdjacentCharger(level, workbenchPos);
        if (chargerPos == null) {
            return false;
        }
        if (cost == null || cost.size() == 0) {
            return true;
        }
        List<NodeBlockEntity> nodes = findNearbyNodes(level, chargerPos);
        if (nodes.isEmpty()) {
            return false;
        }
        // Verify total available primal Vis across all nearby nodes
        for (Aspect aspect : cost.getAspects()) {
            int needed = cost.getAmount(aspect);
            if (needed <= 0) {
                continue;
            }
            int available = 0;
            for (NodeBlockEntity node : nodes) {
                available += Math.max(0, node.getAspects().getAmount(aspect));
            }
            if (available < needed) {
                return false;
            }
        }
        if (!doIt) {
            return true;
        }
        // Drain Vis proportionally from nearby nodes
        for (Aspect aspect : cost.getAspects()) {
            int remaining = cost.getAmount(aspect);
            for (NodeBlockEntity node : nodes) {
                if (remaining <= 0) {
                    break;
                }
                int have = node.getAspects().getAmount(aspect);
                int take = Math.min(have, remaining);
                if (take > 0 && node.takeFromContainer(aspect, take)) {
                    remaining -= take;
                    node.sync();
                }
            }
        }
        level.sendParticles(ParticleTypes.ENCHANT, chargerPos.getX() + 0.5, chargerPos.getY() + 0.6, chargerPos.getZ() + 0.5, 14, 0.3, 0.3, 0.3, 0.05);
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WorkbenchChargerBlockEntity charger) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        charger.ticks++;
        if (charger.ticks % 20 != 0) {
            return;
        }
        ArcaneWorkbenchBlockEntity workbench = null;
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values()) {
            if (serverLevel.getBlockEntity(pos.relative(dir)) instanceof ArcaneWorkbenchBlockEntity found) {
                workbench = found;
                break;
            }
        }
        if (workbench == null) {
            return;
        }
        ItemStack wand = workbench.getWand();
        if (wand.isEmpty() || !(wand.getItem() instanceof WandItem)) {
            return;
        }
        int maxVis = Wands.getMaxVis(wand);
        boolean changed = false;
        List<NodeBlockEntity> nodes = findNearbyNodes(serverLevel, pos);
        for (Aspect primal : Aspect.getPrimalAspects()) {
            int cur = Wands.getVis(wand, primal);
            if (cur >= maxVis) {
                continue;
            }
            int add = 0;
            for (NodeBlockEntity node : nodes) {
                if (node.getAspects().getAmount(primal) > 1) {
                    node.takeFromContainer(primal, 1);
                    node.sync();
                    add = Math.min(maxVis - cur, 100);
                    break;
                }
            }
            if (add > 0) {
                Wands.addRealVis(wand, primal, add, true);
                changed = true;
            }
        }
        if (changed) {
            workbench.markWandChanged();
            serverLevel.sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 5, 0.2, 0.2, 0.2, 0.02);
        }
    }
}
