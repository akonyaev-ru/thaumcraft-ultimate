package thaumcraft.ultimate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.alchemy.CrucibleBlockEntity;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.registry.ModBlockEntities;

/**
 * Automagy Alchemical Boiler: infinite boiling water source that automatically
 * fills and heats nearby Crucibles and water cauldrons within 3 blocks.
 */
public class AlchemicalBoilerBlockEntity extends TcBlockEntity {
    private int ticks;

    public AlchemicalBoilerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ALCHEMICAL_BOILER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AlchemicalBoilerBlockEntity boiler) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        boiler.ticks++;
        if (boiler.ticks % 20 == 0) {
            serverLevel.sendParticles(ParticleTypes.CLOUD, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 2, 0.2, 0.15, 0.2, 0.015);
        }
        if (boiler.ticks % 40 != 0) {
            return;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -1; dy <= 2; dy++) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    BlockEntity be = serverLevel.getBlockEntity(cursor);
                    if (be instanceof CrucibleBlockEntity crucible) {
                        if (crucible.getWaterAmount() < 1000) {
                            crucible.fillWater(250);
                        }
                        if (crucible.getHeat() < 180) {
                            crucible.setHeat(180);
                        }
                        serverLevel.sendParticles(ParticleTypes.SPLASH, cursor.getX() + 0.5, cursor.getY() + 0.9, cursor.getZ() + 0.5, 4, 0.2, 0.1, 0.2, 0.02);
                    } else {
                        BlockState bs = serverLevel.getBlockState(cursor);
                        if (bs.is(Blocks.CAULDRON)) {
                            serverLevel.setBlockAndUpdate(cursor, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
                        } else if (bs.is(Blocks.WATER_CAULDRON) && bs.getValue(LayeredCauldronBlock.LEVEL) < 3) {
                            serverLevel.setBlockAndUpdate(cursor, bs.setValue(LayeredCauldronBlock.LEVEL, 3));
                        }
                    }
                }
            }
        }
    }
}
