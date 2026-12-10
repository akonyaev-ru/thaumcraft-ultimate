package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.compat.ValueInput;
import thaumcraft.compat.ValueOutput;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.registry.ModBlocks;
import thaumcraft.registry.ModItems;

/**
 * Crystal Growth Totem (Кристальный Тотем Роста — Таумическая Теплица):
 * - Accelerates crops, flowers, Greatwood & Silverwood saplings within a 9-block radius.
 * - Every 15 seconds, automatically harvests magical Thaumcraft flora (Shimmerleaf, Cinderpearl,
 *   Ethereal Bloom, Silverwood/Greatwood Saplings) and/or Elemental Shards directly into
 *   nearby chests or an Inventarium Core (within 6 blocks) with zero ground-drop lag!
 */
public class CrystalGrowthTotemBlockEntity extends TcBlockEntity {
    public static final int GROWTH_RADIUS = 9;
    public static final int DEPOSIT_RADIUS = 6;
    public static final int MODE_BOTH = 0;
    public static final int MODE_FLORA = 1;
    public static final int MODE_SHARDS = 2;

    private int mode = MODE_BOTH;
    private int ticks;
    private int harvestCounter;

    public CrystalGrowthTotemBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRYSTAL_GROWTH_TOTEM.get(), pos, state);
    }

    public int getMode() {
        return mode;
    }

    public int cycleMode() {
        mode = (mode + 1) % 3;
        sync();
        return mode;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CrystalGrowthTotemBlockEntity totem) {
        if (!(level instanceof ServerLevel serverLevel) || level.hasNeighborSignal(pos)) {
            return;
        }
        totem.ticks++;
        RandomSource rand = serverLevel.getRandom();

        // 1. Gentle growth acceleration (every 15 ticks, sample 6 nearby blocks -> zero lag)
        if (totem.ticks % 15 == 0) {
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            for (int tries = 0; tries < 6; tries++) {
                int dx = rand.nextInt(GROWTH_RADIUS * 2 + 1) - GROWTH_RADIUS;
                int dy = rand.nextInt(5) - 2;
                int dz = rand.nextInt(GROWTH_RADIUS * 2 + 1) - GROWTH_RADIUS;
                cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                if (!serverLevel.isLoaded(cursor)) {
                    continue;
                }
                BlockState target = serverLevel.getBlockState(cursor);
                if (target.isRandomlyTicking() && target.getBlock() instanceof BonemealableBlock) {
                    target.randomTick(serverLevel, cursor.immutable(), rand);
                    serverLevel.sendParticles(
                        ParticleTypes.HAPPY_VILLAGER,
                        cursor.getX() + 0.5,
                        cursor.getY() + 0.5,
                        cursor.getZ() + 0.5,
                        2,
                        0.25,
                        0.25,
                        0.25,
                        0.02
                    );
                }
            }
        }

        // 2. Every 15 seconds (300 ticks): harvest magical flora / elemental shards into nearby Chest / Inventarium
        if (totem.ticks % 300 == 0) {
            ItemStack produced = totem.rollHarvest(rand);
            if (!produced.isEmpty() && depositNearby(serverLevel, pos, produced)) {
                serverLevel.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    pos.getX() + 0.5,
                    pos.getY() + 1.15,
                    pos.getZ() + 0.5,
                    10,
                    0.35,
                    0.35,
                    0.35,
                    0.04
                );
            }
        }
    }

    private ItemStack rollHarvest(RandomSource rand) {
        boolean flora = switch (mode) {
            case MODE_FLORA -> true;
            case MODE_SHARDS -> false;
            default -> (harvestCounter++ % 2) == 0;
        };
        if (flora) {
            int r = rand.nextInt(10);
            if (r < 3) return new ItemStack(ModBlocks.SHIMMERLEAF.get());
            if (r < 6) return new ItemStack(ModBlocks.CINDERPEARL.get());
            if (r < 8) return new ItemStack(ModBlocks.ETHEREAL_BLOOM.get());
            if (r == 8) return new ItemStack(ModBlocks.SILVERWOOD_SAPLING.get());
            return new ItemStack(ModBlocks.GREATWOOD_SAPLING.get());
        } else {
            int r = rand.nextInt(13);
            return switch (r) {
                case 0, 1 -> new ItemStack(ModItems.AIR_SHARD.get());
                case 2, 3 -> new ItemStack(ModItems.FIRE_SHARD.get());
                case 4, 5 -> new ItemStack(ModItems.WATER_SHARD.get());
                case 6, 7 -> new ItemStack(ModItems.EARTH_SHARD.get());
                case 8, 9 -> new ItemStack(ModItems.ORDER_SHARD.get());
                case 10, 11 -> new ItemStack(ModItems.ENTROPY_SHARD.get());
                default -> new ItemStack(ModItems.BALANCED_SHARD.get());
            };
        }
    }

    private static boolean depositNearby(ServerLevel level, BlockPos origin, ItemStack stack) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        // Pass 1: Inventarium Core within 6 blocks
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -DEPOSIT_RADIUS; dx <= DEPOSIT_RADIUS; dx++) {
                for (int dz = -DEPOSIT_RADIUS; dz <= DEPOSIT_RADIUS; dz++) {
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (!level.isLoaded(cursor)) {
                        continue;
                    }
                    if (level.getBlockEntity(cursor) instanceof InventariumCoreBlockEntity) {
                        ItemStack rem = InventariumCoreBlockEntity.depositStack(level, cursor, stack);
                        if (rem.getCount() < stack.getCount()) {
                            return true;
                        }
                    }
                }
            }
        }
        // Pass 2: Adjacent or nearby chest/barrel (within 3 blocks)
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (!level.isLoaded(cursor)) {
                        continue;
                    }
                    BlockEntity be = level.getBlockEntity(cursor);
                    if (be instanceof Container container && container.getContainerSize() > 0) {
                        ItemStack rem = InventariumCoreBlockEntity.depositIntoContainers(List.of(container), stack);
                        if (rem.getCount() < stack.getCount()) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        mode = Math.floorMod(input.getIntOr("mode", MODE_BOTH), 3);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("mode", mode);
    }
}
