package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.research.Warp;
import thaumcraft.research.WarpType;

public class SaunaStoveBlockEntity extends TcBlockEntity {
    private int ticks;

    public SaunaStoveBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SAUNA_STOVE.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SaunaStoveBlockEntity stove) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        stove.ticks++;
        if (stove.ticks % 12 == 0) {
            serverLevel.sendParticles(
                ParticleTypes.CLOUD,
                pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5,
                3, 0.35, 0.25, 0.35, 0.02
            );
        }
        if (stove.ticks % 40 != 0) {
            return;
        }
        AABB room = new AABB(pos).inflate(6.0);
        List<ServerPlayer> players = serverLevel.getEntitiesOfClass(ServerPlayer.class, room, p -> p.isAlive());
        for (ServerPlayer player : players) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0, true, false));
            if (player.getFoodData().needsFood()) {
                player.getFoodData().eat(1, 0.5F);
            }
            // Every 6 seconds gently wash away temporary and sticky Warp!
            if (stove.ticks % 120 == 0) {
                if (Warp.get(player, WarpType.TEMPORARY) > 0) {
                    Warp.add(player, -1, WarpType.TEMPORARY);
                } else if (Warp.get(player, WarpType.STICKY) > 0) {
                    Warp.add(player, -1, WarpType.STICKY);
                }
                serverLevel.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.25F, 1.4F);
            }
        }
    }
}
