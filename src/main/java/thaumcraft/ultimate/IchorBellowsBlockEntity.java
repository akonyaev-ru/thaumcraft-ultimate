package thaumcraft.ultimate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.alchemy.AdvancedAlchemicalFurnaceBlockEntity;
import thaumcraft.alchemy.AlchemicalFurnaceBlockEntity;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.registry.ModBlocks;

/**
 * Ichor Bellows: golden endgame arcane bellows.
 * - Counts as 4 regular Arcane Bellows on any furnace or alchemical device.
 * - Actively accelerates Alchemical Furnaces, Advanced Alchemical Furnaces, and vanilla Furnaces (4x speed).
 * - Completely suppresses Flux Goo / Flux Gas spills from adjacent Crucibles and redirects
 *   spilled Essentia safely into a nearby Crystalline Essentia Vault (within 16 blocks).
 */
public class IchorBellowsBlockEntity extends TcBlockEntity {
    public static final int BELLOWS_EQUIVALENT = 4;
    private int ticks;

    public IchorBellowsBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ICHOR_BELLOWS.get(), pos, state);
    }

    /**
     * Checks whether any active (not redstone-paused) Ichor Bellows is within 2 blocks
     * (used by CrucibleBlockEntity to suppress Flux spills).
     */
    public static boolean hasNearbyIchorBellows(Level level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos adj = pos.relative(dir);
            if (level.isLoaded(adj)
                && level.getBlockState(adj).is(ModBlocks.ICHOR_BELLOWS.get())
                && !level.hasNeighborSignal(adj)) {
                return true;
            }
        }
        return false;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, IchorBellowsBlockEntity bellows) {
        if (!(level instanceof ServerLevel serverLevel) || level.hasNeighborSignal(pos)) {
            return;
        }
        bellows.ticks++;
        Direction facing = state.getValue(IchorBellowsBlock.FACING);
        BlockPos targetPos = pos.relative(facing);
        if (!serverLevel.isLoaded(targetPos)) {
            return;
        }
        BlockEntity target = serverLevel.getBlockEntity(targetPos);
        boolean active = false;

        if (target instanceof AlchemicalFurnaceBlockEntity alch) {
            if (alch.isBurning()) {
                alch.boostSmeltFromIchorBellows(3);
                active = true;
            }
        } else if (target instanceof AdvancedAlchemicalFurnaceBlockEntity adv) {
            adv.boostFromIchorBellows();
            active = true;
        } else if (target instanceof AbstractFurnaceBlockEntity furnace && bellows.ticks % 2 == 0) {
            CompoundTag tag = furnace.saveCustomOnly(serverLevel.registryAccess());
            int spent = tag.getInt("CookTime");
            if (spent > 0 && spent < 196) {
                tag.putInt("CookTime", Math.min(198, spent + 3));
                furnace.loadCustomOnly(tag, serverLevel.registryAccess());
                active = true;
            }
        }

        if (active && bellows.ticks % 25 == 0) {
            serverLevel.sendParticles(
                ParticleTypes.FLAME,
                pos.getX() + 0.5 + facing.getStepX() * 0.45,
                pos.getY() + 0.55 + facing.getStepY() * 0.45,
                pos.getZ() + 0.5 + facing.getStepZ() * 0.45,
                2,
                0.08,
                0.08,
                0.08,
                0.01
            );
        }
    }
}
