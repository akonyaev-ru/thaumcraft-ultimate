package thaumcraft.ultimate;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.registry.ModBlockEntities;

/**
 * Automagy Inventarium Core: unifies all nearby chests, barrels, and containers
 * within a 16-block radius into a single live 54-slot magical storage network.
 */
public class InventariumCoreBlockEntity extends TcBlockEntity {
    public static final int RANGE_XZ = 16;
    public static final int RANGE_Y = 8;
    private static final int MENU_SLOTS = 54;

    public InventariumCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INVENTARIUM_CORE.get(), pos, state);
    }

    public static List<Container> findNearbyContainers(ServerLevel level, BlockPos center) {
        List<Container> found = new ArrayList<>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -RANGE_Y; dy <= RANGE_Y; dy++) {
            for (int dx = -RANGE_XZ; dx <= RANGE_XZ; dx++) {
                for (int dz = -RANGE_XZ; dz <= RANGE_XZ; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }
                    cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (!level.isLoaded(cursor)) {
                        continue;
                    }
                    BlockEntity be = level.getBlockEntity(cursor);
                    if (be instanceof Container container && !(be instanceof InventariumCoreBlockEntity) && container.getContainerSize() > 0) {
                        found.add(container);
                    } else if (be != null && !(be instanceof InventariumCoreBlockEntity)) {
                        IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, cursor, null);
                        if (handler != null && handler.getSlots() > 0) {
                            found.add(new ItemHandlerContainerAdapter(handler, be));
                        }
                    }
                }
            }
        }
        return found;
    }

    /**
     * Inserts a stack into the first matching partial stack or empty slot across all linked containers.
     * Returns any leftover items that could not fit.
     */
    public static ItemStack depositStack(ServerLevel level, BlockPos center, ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        List<Container> containers = findNearbyContainers(level, center);
        return depositIntoContainers(containers, stack);
    }

    /**
     * Extracts 1 item matching the given Item from any container linked to this Inventarium Core.
     */
    public static boolean extractOne(ServerLevel level, BlockPos center, net.minecraft.world.item.Item item) {
        List<Container> containers = findNearbyContainers(level, center);
        for (Container container : containers) {
            for (int i = 0; i < container.getContainerSize(); i++) {
                ItemStack slot = container.getItem(i);
                if (!slot.isEmpty() && slot.is(item)) {
                    slot.shrink(1);
                    if (slot.isEmpty()) {
                        container.setItem(i, ItemStack.EMPTY);
                    }
                    container.setChanged();
                    return true;
                }
            }
        }
        return false;
    }

    public static ItemStack depositIntoContainers(List<Container> containers, ItemStack stack) {
        if (stack.isEmpty() || containers.isEmpty()) {
            return stack;
        }
        ItemStack remaining = stack.copy();
        // Pass 1: merge into existing partial stacks
        for (Container container : containers) {
            for (int i = 0; i < container.getContainerSize() && !remaining.isEmpty(); i++) {
                ItemStack slot = container.getItem(i);
                if (!slot.isEmpty() && ItemStack.isSameItemSameComponents(slot, remaining) && slot.getCount() < slot.getMaxStackSize()) {
                    int space = Math.min(container.getMaxStackSize(), slot.getMaxStackSize()) - slot.getCount();
                    int move = Math.min(space, remaining.getCount());
                    if (move > 0) {
                        slot.grow(move);
                        remaining.shrink(move);
                        container.setChanged();
                    }
                }
            }
        }
        // Pass 2: fill empty slots
        for (Container container : containers) {
            for (int i = 0; i < container.getContainerSize() && !remaining.isEmpty(); i++) {
                if (container.getItem(i).isEmpty() && container.canPlaceItem(i, remaining)) {
                    int move = Math.min(Math.min(container.getMaxStackSize(), remaining.getMaxStackSize()), remaining.getCount());
                    container.setItem(i, remaining.split(move));
                    container.setChanged();
                }
            }
        }
        return remaining;
    }

    public static void openNetwork(ServerLevel level, BlockPos center, ServerPlayer player) {
        List<Container> containers = findNearbyContainers(level, center);
        if (containers.isEmpty()) {
            player.displayClientMessage(Component.translatable("tc.inventarium.empty").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        NetworkProxyContainer proxy = new NetworkProxyContainer(containers);
        level.sendParticles(ParticleTypes.ENCHANT, center.getX() + 0.5, center.getY() + 1.1, center.getZ() + 0.5, 14, 0.35, 0.35, 0.35, 0.05);
        level.playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.55F, 1.2F);
        player.openMenu(new SimpleMenuProvider(
            (id, inv, p) -> ChestMenu.sixRows(id, inv, proxy),
            Component.translatable("tc.inventarium.title", containers.size())
        ));
    }

    /**
     * Live Container proxy exposing all linked chests within 16 blocks to Golems and Transfer API.
     */
    public static Container createLiveProxy(ServerLevel level, BlockPos center) {
        return new NetworkProxyContainer(findNearbyContainers(level, center), 540);
    }

    private record SlotRef(Container container, int slot) {
    }

    /**
     * Live proxy view backed directly by the real world containers so taking/placing
     * items never duplicates or loses anything.
     */
    private static final class NetworkProxyContainer implements Container {
        private final List<Container> containers;
        private final List<SlotRef> refs = new ArrayList<>();
        private final int reportedSize;

        NetworkProxyContainer(List<Container> containers) {
            this(containers, MENU_SLOTS);
        }

        NetworkProxyContainer(List<Container> containers, int maxSlots) {
            this.containers = containers;
            for (Container c : containers) {
                for (int i = 0; i < c.getContainerSize() && refs.size() < maxSlots; i++) {
                    if (!c.getItem(i).isEmpty()) {
                        refs.add(new SlotRef(c, i));
                    }
                }
            }
            for (Container c : containers) {
                for (int i = 0; i < c.getContainerSize() && refs.size() < maxSlots; i++) {
                    if (c.getItem(i).isEmpty()) {
                        refs.add(new SlotRef(c, i));
                    }
                }
            }
            this.reportedSize = maxSlots == MENU_SLOTS ? MENU_SLOTS : refs.size();
        }

        @Override
        public int getContainerSize() {
            return reportedSize;
        }

        @Override
        public boolean isEmpty() {
            for (SlotRef ref : refs) {
                if (!ref.container.getItem(ref.slot).isEmpty()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getItem(int index) {
            if (index < 0 || index >= refs.size()) {
                return ItemStack.EMPTY;
            }
            SlotRef ref = refs.get(index);
            return ref.container.getItem(ref.slot);
        }

        @Override
        public ItemStack removeItem(int index, int count) {
            if (index < 0 || index >= refs.size()) {
                return ItemStack.EMPTY;
            }
            SlotRef ref = refs.get(index);
            ItemStack out = ref.container.removeItem(ref.slot, count);
            ref.container.setChanged();
            return out;
        }

        @Override
        public ItemStack removeItemNoUpdate(int index) {
            if (index < 0 || index >= refs.size()) {
                return ItemStack.EMPTY;
            }
            SlotRef ref = refs.get(index);
            ItemStack out = ref.container.removeItemNoUpdate(ref.slot);
            ref.container.setChanged();
            return out;
        }

        @Override
        public void setItem(int index, ItemStack stack) {
            if (index >= 0 && index < refs.size()) {
                SlotRef ref = refs.get(index);
                ref.container.setItem(ref.slot, stack);
                ref.container.setChanged();
            } else if (!stack.isEmpty()) {
                depositIntoContainers(containers, stack);
            }
        }

        @Override
        public void setChanged() {
            for (Container c : containers) {
                c.setChanged();
            }
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void clearContent() {
            // Never wipe base chests on clearContent
        }
    }

    /**
     * Bridges NeoForge IItemHandler storages (e.g., ProjectE Alchemical Chests/Condensers,
     * Tom's Simple Storage) into the unified Inventarium Container view.
     */
    private static final class ItemHandlerContainerAdapter implements Container {
        private final IItemHandler handler;
        private final BlockEntity owner;

        ItemHandlerContainerAdapter(IItemHandler handler, BlockEntity owner) {
            this.handler = handler;
            this.owner = owner;
        }

        @Override
        public int getContainerSize() {
            return handler.getSlots();
        }

        @Override
        public boolean isEmpty() {
            for (int i = 0; i < handler.getSlots(); i++) {
                if (!handler.getStackInSlot(i).isEmpty()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getItem(int index) {
            if (index < 0 || index >= handler.getSlots()) {
                return ItemStack.EMPTY;
            }
            return handler.getStackInSlot(index);
        }

        @Override
        public ItemStack removeItem(int index, int count) {
            if (index < 0 || index >= handler.getSlots() || count <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack extracted = handler.extractItem(index, count, false);
            if (!extracted.isEmpty()) {
                owner.setChanged();
            }
            return extracted;
        }

        @Override
        public ItemStack removeItemNoUpdate(int index) {
            if (index < 0 || index >= handler.getSlots()) {
                return ItemStack.EMPTY;
            }
            ItemStack current = handler.getStackInSlot(index);
            if (current.isEmpty()) {
                return ItemStack.EMPTY;
            }
            return handler.extractItem(index, current.getCount(), false);
        }

        @Override
        public void setItem(int index, ItemStack stack) {
            if (index < 0 || index >= handler.getSlots()) {
                return;
            }
            ItemStack existing = handler.getStackInSlot(index);
            if (!existing.isEmpty()) {
                handler.extractItem(index, existing.getCount(), false);
            }
            if (!stack.isEmpty()) {
                handler.insertItem(index, stack, false);
            }
            owner.setChanged();
        }

        @Override
        public boolean canPlaceItem(int index, ItemStack stack) {
            return index >= 0 && index < handler.getSlots() && handler.isItemValid(index, stack);
        }

        @Override
        public void setChanged() {
            owner.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return !owner.isRemoved();
        }

        @Override
        public void clearContent() {
        }
    }
}
