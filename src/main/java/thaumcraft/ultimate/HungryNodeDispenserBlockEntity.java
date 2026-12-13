package thaumcraft.ultimate;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.compat.ValueInput;
import thaumcraft.compat.ValueOutput;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.registry.ModBlockEntities;

/**
 * Magical Hungry Node Dispenser (Магический Дозатор):
 * Pulls 1 item every 15 ticks from any adjacent Chest/Barrel/Container (or from an
 * Automagy Inventarium Core within 8 blocks) and gently launches it directly into the
 * nearest Hungry Aura Node (including Hybrid Hungry nodes) within 6 blocks so the node
 * grows its Vis automatically. Apply a redstone signal to pause feeding.
 */
public class HungryNodeDispenserBlockEntity extends TcBlockEntity {
    private static final int NODE_RANGE_XZ = 6;
    private static final int NODE_RANGE_Y = 5;
    private static final int INVENTARIUM_RANGE = 8;

    private int ticks;
    private int fedCount;

    public HungryNodeDispenserBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HUNGRY_NODE_DISPENSER.get(), pos, state);
    }

    public int getFedCount() {
        return fedCount;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        fedCount = input.getIntOr("fedCount", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("fedCount", fedCount);
    }

    public static @Nullable NodeBlockEntity findNearbyHungryNode(ServerLevel level, BlockPos origin) {
        NodeBlockEntity best = null;
        double bestDist = Double.MAX_VALUE;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -NODE_RANGE_Y; dy <= NODE_RANGE_Y; dy++) {
            for (int dx = -NODE_RANGE_XZ; dx <= NODE_RANGE_XZ; dx++) {
                for (int dz = -NODE_RANGE_XZ; dz <= NODE_RANGE_XZ; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (!level.isLoaded(cursor)) {
                        continue;
                    }
                    if (level.getBlockEntity(cursor) instanceof NodeBlockEntity node && node.isHungry()) {
                        double d = origin.distSqr(cursor);
                        if (d < bestDist) {
                            bestDist = d;
                            best = node;
                        }
                    }
                }
            }
        }
        return best;
    }

    public static List<Container> findSourceContainers(ServerLevel level, BlockPos origin) {
        List<Container> sources = new ArrayList<>();
        // 1. Directly adjacent containers (chests, barrels, hoppers, etc.)
        for (Direction dir : Direction.values()) {
            BlockPos adj = origin.relative(dir);
            if (!level.isLoaded(adj)) {
                continue;
            }
            BlockEntity be = level.getBlockEntity(adj);
            if (be instanceof Container container && !(be instanceof InventariumCoreBlockEntity) && container.getContainerSize() > 0) {
                sources.add(container);
            }
        }
        if (!sources.isEmpty()) {
            return sources;
        }
        // 2. Fallback: nearest Automagy Inventarium Core within 8 blocks
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -4; dy <= 4; dy++) {
            for (int dx = -INVENTARIUM_RANGE; dx <= INVENTARIUM_RANGE; dx++) {
                for (int dz = -INVENTARIUM_RANGE; dz <= INVENTARIUM_RANGE; dz++) {
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (level.isLoaded(cursor) && level.getBlockEntity(cursor) instanceof InventariumCoreBlockEntity) {
                        return InventariumCoreBlockEntity.findNearbyContainers(level, cursor);
                    }
                }
            }
        }
        return sources;
    }

    private static ItemStack pullOneItem(List<Container> sources) {
        for (Container container : sources) {
            for (int i = 0; i < container.getContainerSize(); i++) {
                ItemStack stack = container.getItem(i);
                if (!stack.isEmpty()) {
                    ItemStack taken = container.removeItem(i, 1);
                    if (!taken.isEmpty()) {
                        container.setChanged();
                        return taken;
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack pullFromAdjacentItemHandler(ServerLevel level, BlockPos origin) {
        for (Direction dir : Direction.values()) {
            BlockPos adj = origin.relative(dir);
            if (!level.isLoaded(adj)) {
                continue;
            }
            BlockEntity be = level.getBlockEntity(adj);
            if (be instanceof InventariumCoreBlockEntity) {
                continue;
            }
            IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, adj, dir.getOpposite());
            if (handler == null) {
                handler = level.getCapability(Capabilities.ItemHandler.BLOCK, adj, null);
            }
            if (handler == null) {
                continue;
            }
            for (int i = 0; i < handler.getSlots(); i++) {
                ItemStack peek = handler.getStackInSlot(i);
                if (!peek.isEmpty()) {
                    ItemStack taken = handler.extractItem(i, 1, false);
                    if (!taken.isEmpty()) {
                        return taken;
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, HungryNodeDispenserBlockEntity dispenser) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        dispenser.ticks++;
        if (dispenser.ticks % 15 != 0 || serverLevel.hasNeighborSignal(pos)) {
            return;
        }
        NodeBlockEntity hungry = findNearbyHungryNode(serverLevel, pos);
        if (hungry == null) {
            return;
        }
        // 1. Try direct NeoForge IItemHandler (ProjectE Condensers, Alchemical Chests, Tom's Storage, etc.)
        ItemStack offering = pullFromAdjacentItemHandler(serverLevel, pos);
        // 2. Fallback to vanilla Containers and nearby Automagy Inventarium Core
        if (offering.isEmpty()) {
            List<Container> sources = findSourceContainers(serverLevel, pos);
            if (!sources.isEmpty()) {
                offering = pullOneItem(sources);
            }
        }
        if (offering.isEmpty()) {
            return;
        }

        Vec3 start = Vec3.atCenterOf(pos).add(0.0, 0.7, 0.0);
        Vec3 target = Vec3.atCenterOf(hungry.getBlockPos());
        Vec3 velocity = target.subtract(start).scale(0.16);
        ItemEntity dropped = new ItemEntity(serverLevel, start.x, start.y, start.z, offering);
        dropped.setDeltaMovement(velocity);
        dropped.setPickUpDelay(40);
        serverLevel.addFreshEntity(dropped);

        dispenser.fedCount++;
        dispenser.setChanged();
        serverLevel.sendParticles(ParticleTypes.WITCH, start.x, start.y, start.z, 5, 0.15, 0.15, 0.15, 0.02);
    }
}
