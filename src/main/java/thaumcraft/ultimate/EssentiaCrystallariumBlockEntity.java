package thaumcraft.ultimate;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.alchemy.AdvancedAlchemicalFurnaceBlockEntity;
import thaumcraft.alchemy.AlchemicalFurnaceBlockEntity;
import thaumcraft.alchemy.AlembicBlockEntity;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.aspect.AspectSource;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.compat.ValueInput;
import thaumcraft.compat.ValueOutput;
import thaumcraft.essentia.EssentiaTransport;
import thaumcraft.network.EssentiaSourceFxPayload;
import thaumcraft.platform.ModNetwork;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.registry.ModBlocks;
import thaumcraft.wand.WandInteractable;

/**
 * Crystalline Essentia Vault (Essentia Crystallarium):
 * Stores up to 4096 units of EVERY Aspect in a single magical 3D totem.
 * - Wirelessly supplies Infusion Matrix, Thaumatorium, Essentia Mirrors, and addons within 24 blocks.
 * - Wirelessly collects Essentia from nearby Alchemical Furnaces, Advanced Alchemical Furnaces,
 *   and Alembics within 16 blocks (zero pipes required).
 * - Preserves all stored Essentia when broken and moved.
 */
public class EssentiaCrystallariumBlockEntity extends TcBlockEntity implements AspectSource, EssentiaTransport, WandInteractable {
    public static final int MAX_PER_ASPECT = 4096;
    public static final int WIRELESS_PROVIDE_RANGE = 24;
    public static final int WIRELESS_COLLECT_RANGE = 16;

    private static final Map<ResourceKey<Level>, Set<BlockPos>> ACTIVE = new ConcurrentHashMap<>();

    private AspectList essentia = new AspectList();
    private @Nullable String selectedAspectTag;
    private int ticks;
    private final List<BlockPos> cachedProducers = new ArrayList<>();

    public EssentiaCrystallariumBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ESSENTIA_CRYSTALLARIUM.get(), pos, state);
    }

    public static List<BlockPos> getActiveVaultsInRange(Level level, BlockPos origin, int range) {
        Set<BlockPos> positions = ACTIVE.get(level.dimension());
        if (positions == null || positions.isEmpty()) {
            return List.of();
        }
        int rangeSq = range * range;
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos pos : positions) {
            if (pos.equals(origin)) {
                continue;
            }
            if (pos.distSqr(origin) <= rangeSq && level.isLoaded(pos)
                && level.getBlockState(pos).is(ModBlocks.ESSENTIA_CRYSTALLARIUM.get())) {
                found.add(pos);
            }
        }
        return found;
    }

    public static @Nullable EssentiaCrystallariumBlockEntity findNearestVault(ServerLevel level, BlockPos origin, int range) {
        Set<BlockPos> positions = ACTIVE.get(level.dimension());
        if (positions == null || positions.isEmpty()) {
            return null;
        }
        double bestDist = (double) range * range;
        EssentiaCrystallariumBlockEntity best = null;
        for (BlockPos pos : positions) {
            double d = pos.distSqr(origin);
            if (d <= bestDist && level.isLoaded(pos)
                && level.getBlockEntity(pos) instanceof EssentiaCrystallariumBlockEntity vault) {
                bestDist = d;
                best = vault;
            }
        }
        return best;
    }

    public static void clearLevel(Level level) {
        ACTIVE.remove(level.dimension());
    }

    public static void clearAll() {
        ACTIVE.clear();
    }

    private void registerActive() {
        if (level != null && !level.isClientSide()) {
            ACTIVE.computeIfAbsent(level.dimension(), k -> ConcurrentHashMap.newKeySet())
                .add(worldPosition.immutable());
        }
    }

    private void unregisterActive() {
        if (level != null && !level.isClientSide()) {
            Set<BlockPos> set = ACTIVE.get(level.dimension());
            if (set != null) {
                set.remove(worldPosition);
            }
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        registerActive();
    }

    @Override
    public void setRemoved() {
        unregisterActive();
        super.setRemoved();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        unregisterActive();
        super.preRemoveSideEffects(pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, EssentiaCrystallariumBlockEntity vault) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        vault.ticks++;
        if (vault.ticks == 1) {
            vault.registerActive();
        }
        if (vault.ticks % 60 == 1) {
            vault.refreshProducers(serverLevel, pos);
        }
        if (vault.ticks % 10 == 0 && !vault.cachedProducers.isEmpty()) {
            vault.collectFromProducers(serverLevel, pos);
        }
        if (vault.ticks % 40 == 0 && vault.essentia.visSize() > 0) {
            serverLevel.sendParticles(
                ParticleTypes.ENCHANT,
                pos.getX() + 0.5,
                pos.getY() + 1.05,
                pos.getZ() + 0.5,
                3,
                0.22,
                0.25,
                0.22,
                0.02
            );
        }
    }

    private void refreshProducers(ServerLevel level, BlockPos origin) {
        cachedProducers.clear();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -6; dy <= 6; dy++) {
            for (int dx = -WIRELESS_COLLECT_RANGE; dx <= WIRELESS_COLLECT_RANGE; dx++) {
                for (int dz = -WIRELESS_COLLECT_RANGE; dz <= WIRELESS_COLLECT_RANGE; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (!level.isLoaded(cursor)) {
                        continue;
                    }
                    BlockEntity be = level.getBlockEntity(cursor);
                    if (be instanceof AlchemicalFurnaceBlockEntity
                        || be instanceof AdvancedAlchemicalFurnaceBlockEntity
                        || be instanceof AlembicBlockEntity) {
                        cachedProducers.add(cursor.immutable());
                    }
                }
            }
        }
    }

    private void collectFromProducers(ServerLevel level, BlockPos origin) {
        for (BlockPos prodPos : cachedProducers) {
            if (!level.isLoaded(prodPos)) {
                continue;
            }
            BlockEntity be = level.getBlockEntity(prodPos);
            if (be instanceof AlembicBlockEntity alembic) {
                Aspect asp = alembic.getAspect();
                int avail = alembic.getAmount();
                if (asp != null && avail > 0) {
                    int space = MAX_PER_ASPECT - essentia.getAmount(asp);
                    int pull = Math.min(Math.min(avail, 4), space);
                    if (pull > 0 && alembic.takeFromContainer(asp, pull)) {
                        essentia.add(asp, pull);
                        emitCollectTrail(level, origin, prodPos, asp);
                        sync();
                    }
                }
            } else if (be instanceof AlchemicalFurnaceBlockEntity furnace) {
                AspectList list = furnace.getAspects();
                if (list.size() > 0) {
                    int budget = 4;
                    Aspect fxAspect = null;
                    for (Aspect asp : List.copyOf(list.getAspects())) {
                        if (budget <= 0) {
                            break;
                        }
                        int avail = list.getAmount(asp);
                        int space = MAX_PER_ASPECT - essentia.getAmount(asp);
                        int pull = Math.min(Math.min(avail, budget), space);
                        if (pull > 0 && furnace.takeFromContainer(asp, pull)) {
                            essentia.add(asp, pull);
                            budget -= pull;
                            fxAspect = asp;
                        }
                    }
                    if (fxAspect != null) {
                        furnace.sync();
                        emitCollectTrail(level, origin, prodPos, fxAspect);
                        sync();
                    }
                }
            } else if (be instanceof AdvancedAlchemicalFurnaceBlockEntity advFurnace) {
                AspectList list = advFurnace.getAspects();
                if (list.size() > 0) {
                    int budget = 8;
                    Aspect fxAspect = null;
                    for (Aspect asp : List.copyOf(list.getAspects())) {
                        if (budget <= 0) {
                            break;
                        }
                        int avail = list.getAmount(asp);
                        int space = MAX_PER_ASPECT - essentia.getAmount(asp);
                        int pull = Math.min(Math.min(avail, budget), space);
                        if (pull > 0 && advFurnace.takeFromContainer(asp, pull)) {
                            essentia.add(asp, pull);
                            budget -= pull;
                            fxAspect = asp;
                        }
                    }
                    if (fxAspect != null) {
                        emitCollectTrail(level, origin, prodPos, fxAspect);
                        sync();
                    }
                }
            }
        }
    }

    public static void emitCollectTrail(ServerLevel level, BlockPos targetPos, BlockPos sourcePos, Aspect aspect) {
        int dx = targetPos.getX() - sourcePos.getX();
        int dy = targetPos.getY() - sourcePos.getY();
        int dz = targetPos.getZ() - sourcePos.getZ();
        if (Math.abs(dx) <= 127 && Math.abs(dy) <= 127 && Math.abs(dz) <= 127) {
            ModNetwork.sendToNear(
                level,
                null,
                targetPos.getX(),
                targetPos.getY(),
                targetPos.getZ(),
                32.0,
                new EssentiaSourceFxPayload(targetPos, (byte) dx, (byte) dy, (byte) dz, aspect.getColor())
            );
        }
    }

    public int getTotalEssentia() {
        return essentia.visSize();
    }

    public int getUniqueAspectCount() {
        int count = 0;
        for (Aspect a : essentia.getAspects()) {
            if (essentia.getAmount(a) > 0) {
                count++;
            }
        }
        return count;
    }

    public List<Aspect> getSortedAspects() {
        List<Aspect> list = new ArrayList<>();
        for (Aspect a : essentia.getAspects()) {
            if (essentia.getAmount(a) > 0) {
                list.add(a);
            }
        }
        list.sort(Comparator.comparingInt((Aspect a) -> essentia.getAmount(a)).reversed().thenComparing(Aspect::getTag));
        return list;
    }

    public @Nullable Aspect getSelectedAspect() {
        if (selectedAspectTag != null) {
            Aspect resolved = Aspect.getAspect(selectedAspectTag);
            if (resolved != null && essentia.getAmount(resolved) > 0) {
                return resolved;
            }
        }
        List<Aspect> sorted = getSortedAspects();
        return sorted.isEmpty() ? null : sorted.get(0);
    }

    public void setSelectedAspect(@Nullable Aspect aspect) {
        this.selectedAspectTag = aspect != null ? aspect.getTag() : null;
        sync();
    }

    public @Nullable Aspect cycleSelectedAspect() {
        List<Aspect> sorted = getSortedAspects();
        if (sorted.isEmpty()) {
            selectedAspectTag = null;
            sync();
            return null;
        }
        int idx = -1;
        if (selectedAspectTag != null) {
            for (int i = 0; i < sorted.size(); i++) {
                if (sorted.get(i).getTag().equals(selectedAspectTag)) {
                    idx = i;
                    break;
                }
            }
        }
        Aspect next = sorted.get((idx + 1) % sorted.size());
        selectedAspectTag = next.getTag();
        sync();
        return next;
    }

    public int getComparatorSignal() {
        int total = essentia.visSize();
        if (total <= 0) {
            return 0;
        }
        return Math.min(15, 1 + (total * 14) / (MAX_PER_ASPECT * 4));
    }

    @Override
    public AspectList getAspects() {
        return essentia;
    }

    @Override
    public void setAspects(AspectList aspects) {
        essentia = aspects.copy();
        sync();
    }

    @Override
    public int addToContainer(Aspect aspect, int amount) {
        if (aspect == null || amount <= 0) {
            return amount;
        }
        int current = essentia.getAmount(aspect);
        int space = Math.max(0, MAX_PER_ASPECT - current);
        int added = Math.min(amount, space);
        if (added > 0) {
            essentia.add(aspect, added);
            if (selectedAspectTag == null) {
                selectedAspectTag = aspect.getTag();
            }
            sync();
        }
        return amount - added;
    }

    @Override
    public boolean takeFromContainer(Aspect aspect, int amount) {
        if (aspect == null || amount <= 0) {
            return false;
        }
        if (essentia.getAmount(aspect) >= amount) {
            essentia.remove(aspect, amount);
            sync();
            return true;
        }
        return false;
    }

    @Override
    public boolean doesContainerContainAmount(Aspect aspect, int amount) {
        return aspect != null && essentia.getAmount(aspect) >= amount;
    }

    @Override
    public int containerContains(Aspect aspect) {
        return aspect != null ? essentia.getAmount(aspect) : 0;
    }

    @Override
    public boolean doesContainerAccept(Aspect aspect) {
        return aspect != null && essentia.getAmount(aspect) < MAX_PER_ASPECT;
    }

    @Override
    public boolean isConnectable(@Nullable Direction face) {
        return true;
    }

    @Override
    public boolean canInputFrom(@Nullable Direction face) {
        return true;
    }

    @Override
    public boolean canOutputTo(@Nullable Direction face) {
        return true;
    }

    @Override
    public void setSuction(@Nullable Aspect aspect, int amount) {
    }

    @Override
    public boolean renderExtendedTube() {
        return false;
    }

    @Override
    public int getMinimumSuction() {
        return 32;
    }

    @Override
    public @Nullable Aspect getSuctionType(@Nullable Direction face) {
        return null;
    }

    @Override
    public int getSuctionAmount(@Nullable Direction face) {
        return 48;
    }

    @Override
    public @Nullable Aspect getEssentiaType(@Nullable Direction face) {
        return getSelectedAspect();
    }

    @Override
    public int getEssentiaAmount(@Nullable Direction face) {
        Aspect sel = getSelectedAspect();
        return sel != null ? essentia.getAmount(sel) : 0;
    }

    @Override
    public int takeEssentia(Aspect aspect, int amount, Direction face) {
        return canOutputTo(face) && takeFromContainer(aspect, amount) ? amount : 0;
    }

    @Override
    public int addEssentia(Aspect aspect, int amount, Direction face) {
        return canInputFrom(face) ? amount - addToContainer(aspect, amount) : 0;
    }

    @Override
    public InteractionResult onWandUseOn(Level useLevel, BlockPos pos, Player player, ItemStack wand, Direction side) {
        if (!useLevel.isClientSide() && useLevel instanceof ServerLevel serverLevel) {
            refreshProducers(serverLevel, pos);
            collectFromProducers(serverLevel, pos);
        }
        return InteractionResult.sidedSuccess(useLevel.isClientSide());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        essentia = input.read("essentia", AspectList.CODEC).orElseGet(AspectList::new);
        String tag = input.getStringOr("selectedAspect", "");
        selectedAspectTag = tag.isEmpty() ? null : tag;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.store("essentia", AspectList.CODEC, essentia);
        if (selectedAspectTag != null) {
            output.putString("selectedAspect", selectedAspectTag);
        }
    }
}
