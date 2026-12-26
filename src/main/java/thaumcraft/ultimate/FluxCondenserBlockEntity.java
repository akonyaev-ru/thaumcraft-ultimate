package thaumcraft.ultimate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.compat.ValueInput;
import thaumcraft.compat.ValueOutput;
import thaumcraft.platform.Transfer;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.registry.ModItems;

/**
 * TC6 Flux Condenser BlockEntity:
 * Periodically purifies nearby flux goo / taint blocks and negative flux debuffs within 24 blocks,
 * condensing scrubbed flux into primal Vis Shards into adjacent containers.
 */
public class FluxCondenserBlockEntity extends TcBlockEntity {
    public static final int PROGRESS_MAX = 600; // ~30s per shard (2x faster when actively scrubbing flux/taint)

    private int ticks;
    private int progress;
    private int totalShards;

    public FluxCondenserBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUX_CONDENSER.get(), pos, state);
    }

    public int getProgress() {
        return progress;
    }

    public int getTotalShards() {
        return totalShards;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        progress = input.getIntOr("progress", 0);
        totalShards = input.getIntOr("totalShards", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("progress", progress);
        output.putInt("totalShards", totalShards);
    }

    private static Item randomPrimalShard(ServerLevel level) {
        return switch (level.getRandom().nextInt(6)) {
            case 0 -> ModItems.AIR_SHARD.get();
            case 1 -> ModItems.FIRE_SHARD.get();
            case 2 -> ModItems.WATER_SHARD.get();
            case 3 -> ModItems.EARTH_SHARD.get();
            case 4 -> ModItems.ORDER_SHARD.get();
            default -> ModItems.ENTROPY_SHARD.get();
        };
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FluxCondenserBlockEntity cond) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        cond.ticks++;
        if (cond.ticks % 20 != 0 || serverLevel.hasNeighborSignal(pos)) {
            return;
        }

        boolean scrubbed = false;
        // Sample 12 random positions in a 24-block radius to gently clean flux goo / taint fibre / taint crust
        for (int i = 0; i < 12; i++) {
            int dx = serverLevel.getRandom().nextInt(49) - 24;
            int dy = serverLevel.getRandom().nextInt(17) - 8;
            int dz = serverLevel.getRandom().nextInt(49) - 24;
            BlockPos probe = pos.offset(dx, dy, dz);
            if (!serverLevel.isLoaded(probe)) {
                continue;
            }
            String path = BuiltInRegistries.BLOCK.getKey(serverLevel.getBlockState(probe).getBlock()).getPath();
            if (path.contains("flux_goo") || path.contains("flux_gas") || path.contains("taint_fibre")) {
                serverLevel.setBlock(probe, Blocks.AIR.defaultBlockState(), 3);
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, probe.getX() + 0.5, probe.getY() + 0.5, probe.getZ() + 0.5, 4, 0.25, 0.25, 0.25, 0.02);
                scrubbed = true;
            }
        }

        // Cleanse poison/wither/hunger debuffs from nearby players
        AABB area = new AABB(pos).inflate(24.0);
        for (Player player : serverLevel.getEntitiesOfClass(Player.class, area, Player::isAlive)) {
            if (player.hasEffect(MobEffects.WITHER)) {
                player.removeEffect(MobEffects.WITHER);
                scrubbed = true;
            }
            if (player.hasEffect(MobEffects.POISON)) {
                player.removeEffect(MobEffects.POISON);
                scrubbed = true;
            }
        }

        double beaconMult = AuraBeaconBlockEntity.getMachineSpeedMultiplier(serverLevel, pos);
        cond.progress += (int) Math.round((scrubbed ? 40.0 : 20.0) * beaconMult);
        if (cond.ticks % 40 == 0) {
            serverLevel.sendParticles(ParticleTypes.WITCH, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, scrubbed ? 6 : 2, 0.2, 0.2, 0.2, 0.02);
        }

        if (cond.progress >= PROGRESS_MAX) {
            cond.progress = 0;
            cond.totalShards++;
            ItemStack shard = new ItemStack(randomPrimalShard(serverLevel), 1);
            for (Direction dir : Direction.values()) {
                if (shard.isEmpty()) {
                    break;
                }
                BlockPos adj = pos.relative(dir);
                if (Transfer.hasItems(serverLevel, adj, dir.getOpposite())) {
                    shard = Transfer.insert(serverLevel, adj, dir.getOpposite(), shard, false);
                }
            }
            if (!shard.isEmpty()) {
                ItemEntity drop = new ItemEntity(serverLevel, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5, shard);
                drop.setDeltaMovement(0.0, 0.16, 0.0);
                serverLevel.addFreshEntity(drop);
            }
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.65F, 1.3F);
        }
        cond.setChanged();
    }
}
