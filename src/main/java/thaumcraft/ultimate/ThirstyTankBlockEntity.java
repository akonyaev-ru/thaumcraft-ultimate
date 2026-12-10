package thaumcraft.ultimate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.registry.ModBlockEntities;

/**
 * Automagy Thirsty Tank: infinite magical water vessel that passively irrigates
 * and accelerates crops/saplings within 6 blocks and extinguishes burning players.
 */
public class ThirstyTankBlockEntity extends TcBlockEntity {
    private int ticks;

    public ThirstyTankBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.THIRSTY_TANK.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ThirstyTankBlockEntity tank) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        tank.ticks++;
        if (tank.ticks % 30 != 0) {
            return;
        }
        // Extinguish nearby burning players
        for (Player player : serverLevel.getEntitiesOfClass(Player.class, new AABB(pos).inflate(6.0), Player::isOnFire)) {
            player.clearFire();
            serverLevel.sendParticles(ParticleTypes.SPLASH, player.getX(), player.getY() + 1.0, player.getZ(), 8, 0.3, 0.4, 0.3, 0.05);
        }
        // Irrigate 3 random positions within 6 blocks
        for (int attempt = 0; attempt < 3; attempt++) {
            int dx = serverLevel.random.nextInt(13) - 6;
            int dy = serverLevel.random.nextInt(5) - 2;
            int dz = serverLevel.random.nextInt(13) - 6;
            BlockPos target = pos.offset(dx, dy, dz);
            BlockState bs = serverLevel.getBlockState(target);
            if (bs.getBlock() instanceof BonemealableBlock growable && growable.isValidBonemealTarget(serverLevel, target, bs)) {
                if (growable.isBonemealSuccess(serverLevel, serverLevel.random, target, bs)) {
                    growable.performBonemeal(serverLevel, serverLevel.random, target, bs);
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5, 4, 0.25, 0.25, 0.25, 0.02);
                }
            }
        }
    }
}
