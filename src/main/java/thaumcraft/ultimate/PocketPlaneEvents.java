package thaumcraft.ultimate;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import thaumcraft.Thaumcraft;

/**
 * Safety guardian for the Pocket Plane: rescues any player who slips off the floating island
 * below Y=32 and returns them softly to their sanctuary home point with zero fall damage.
 */
@EventBusSubscriber(modid = Thaumcraft.MODID)
public final class PocketPlaneEvents {
    private PocketPlaneEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!level.dimension().equals(PocketPlaneData.DIMENSION)) {
            return;
        }
        if (player.getY() < 32.0) {
            BlockPos home = PocketPlaneData.get(level.getServer()).getHomePos(player.getUUID());
            player.teleportTo(home.getX() + 0.5, home.getY() + 0.2, home.getZ() + 0.5);
            player.setDeltaMovement(0.0, 0.0, 0.0);
            player.hurtMarked = true;
            player.resetFallDistance();
            level.sendParticles(ParticleTypes.END_ROD, home.getX() + 0.5, home.getY() + 1.0, home.getZ() + 0.5, 22, 0.4, 0.6, 0.4, 0.04);
            level.playSound(null, home, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.35F);
            player.displayClientMessage(Component.translatable("tc.pocket_plane.rescued").withStyle(ChatFormatting.AQUA), true);
        }
    }
}
