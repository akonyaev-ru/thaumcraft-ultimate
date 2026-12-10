package thaumcraft.ultimate;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import thaumcraft.Thaumcraft;
import thaumcraft.registry.ModBlocks;

/**
 * Server-authoritative Jump/Sneak vertical elevator handler for Arcane Lift Pads.
 */
@EventBusSubscriber(modid = Thaumcraft.MODID)
public final class ArcaneLiftEvents {
    private static final class Track {
        double lastY;
        boolean wasOnPad;
        boolean wasSneaking;
        BlockPos lastPadPos;
        long cooldownUntilTick;
    }

    private static final Map<UUID, Track> TRACKS = new ConcurrentHashMap<>();

    private ArcaneLiftEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ServerLevel level = player.serverLevel();
        Track tr = TRACKS.computeIfAbsent(player.getUUID(), id -> new Track());
        long now = level.getGameTime();

        BlockPos feet = player.blockPosition();
        BlockPos padPos = null;
        if (level.getBlockState(feet).is(ModBlocks.ARCANE_LIFT_PAD.get())) {
            padPos = feet;
        } else if (level.getBlockState(feet.below()).is(ModBlocks.ARCANE_LIFT_PAD.get())
            && player.getY() - feet.getY() <= 0.35) {
            padPos = feet.below();
        }

        boolean sneaking = player.isShiftKeyDown();
        double curY = player.getY();

        if (now >= tr.cooldownUntilTick) {
            // 1. Jump impulse off a pad -> teleport UP
            if (tr.wasOnPad && tr.lastPadPos != null && (curY - tr.lastY) > 0.16) {
                BlockPos target = ArcaneLiftPadBlock.findFloorPad(level, tr.lastPadPos, 1);
                if (target != null) {
                    teleportFloor(level, player, tr.lastPadPos, target, true);
                    tr.cooldownUntilTick = now + 10;
                    tr.wasOnPad = false;
                    tr.wasSneaking = sneaking;
                    tr.lastY = player.getY();
                    tr.lastPadPos = target;
                    return;
                }
            }
            // 2. Sneak rising edge while standing on a pad -> teleport DOWN
            if (padPos != null && sneaking && !tr.wasSneaking) {
                BlockPos target = ArcaneLiftPadBlock.findFloorPad(level, padPos, -1);
                if (target != null) {
                    teleportFloor(level, player, padPos, target, false);
                    tr.cooldownUntilTick = now + 10;
                    tr.wasOnPad = false;
                    tr.wasSneaking = true;
                    tr.lastY = player.getY();
                    tr.lastPadPos = target;
                    return;
                }
            }
        }

        tr.wasOnPad = padPos != null;
        tr.lastPadPos = padPos;
        tr.wasSneaking = sneaking;
        tr.lastY = curY;
    }

    private static void teleportFloor(ServerLevel level, ServerPlayer player, BlockPos from, BlockPos to, boolean goingUp) {
        level.sendParticles(ParticleTypes.ENCHANT, from.getX() + 0.5, from.getY() + 0.4, from.getZ() + 0.5, 16, 0.35, 0.25, 0.35, 0.04);
        player.teleportTo(to.getX() + 0.5, to.getY() + 0.30, to.getZ() + 0.5);
        player.setDeltaMovement(0.0, 0.0, 0.0);
        player.hurtMarked = true;
        player.resetFallDistance();
        level.sendParticles(ParticleTypes.END_ROD, to.getX() + 0.5, to.getY() + 0.5, to.getZ() + 0.5, 18, 0.35, 0.4, 0.35, 0.03);
        level.playSound(null, to, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.75F, goingUp ? 1.45F : 0.95F);
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        TRACKS.remove(event.getEntity().getUUID());
    }

    public static void clearAll() {
        TRACKS.clear();
    }
}
