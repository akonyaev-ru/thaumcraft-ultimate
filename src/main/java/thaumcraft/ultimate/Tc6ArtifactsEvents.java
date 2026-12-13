package thaumcraft.ultimate;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import thaumcraft.Thaumcraft;
import thaumcraft.platform.Baubles;
import thaumcraft.registry.ModItems;

/**
 * Runtime handlers for Thaumcraft 6 Mobility & Utility Artifacts:
 * - Cloudstepper Ring: air-leap charges (RMB or brief Shift-tap in mid-air), fall immunity, jump boost
 * - Verdant Charm: passive healing, food restoration, and debuff cleansing
 * - Grapple Gun: temporary fall-damage grace window after grappling
 */
@EventBusSubscriber(modid = Thaumcraft.MODID)
public final class Tc6ArtifactsEvents {
    private static final int MAX_CLOUD_LEAPS = 3;
    private static final Map<UUID, Integer> AIR_LEAPS_LEFT = new ConcurrentHashMap<>();
    private static final Map<UUID, Boolean> PREV_CROUCHING = new ConcurrentHashMap<>();
    private static final Map<UUID, Integer> SAFE_LANDING_UNTIL = new ConcurrentHashMap<>();

    private Tc6ArtifactsEvents() {
    }

    public static void grantSafeLanding(Player player, int ticks) {
        SAFE_LANDING_UNTIL.put(player.getUUID(), player.tickCount + ticks);
    }

    public static boolean tryCloudLeap(ServerLevel level, Player player) {
        if (player.onGround() || player.getAbilities().flying) {
            return false;
        }
        int left = AIR_LEAPS_LEFT.getOrDefault(player.getUUID(), MAX_CLOUD_LEAPS);
        if (left <= 0) {
            return false;
        }
        AIR_LEAPS_LEFT.put(player.getUUID(), left - 1);
        Vec3 look = player.getLookAngle();
        Vec3 cur = player.getDeltaMovement();
        player.setDeltaMovement(cur.x * 0.5 + look.x * 0.42, 0.62, cur.z * 0.5 + look.z * 0.42);
        player.hurtMarked = true;
        player.resetFallDistance();
        CloudstepperRingItem.spawnCloudBurst(level, player);
        return true;
    }

    private static boolean hasItem(Player player, net.minecraft.world.item.Item item) {
        if (Baubles.hasAnyEquipped(player, item)) {
            return true;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (!s.isEmpty() && s.is(item)) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    static void onPlayerTick(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (player.level().isClientSide() || !(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        UUID id = player.getUUID();
        boolean hasCloud = hasItem(player, ModItems.CLOUDSTEPPER_RING.get());
        boolean hasVerdant = hasItem(player, ModItems.VERDANT_CHARM.get());

        if (hasCloud) {
            if (player.onGround() || player.isInWater()) {
                AIR_LEAPS_LEFT.put(id, MAX_CLOUD_LEAPS);
            } else {
                boolean crouching = player.isShiftKeyDown();
                boolean wasCrouching = PREV_CROUCHING.getOrDefault(id, false);
                if (crouching && !wasCrouching && player.getDeltaMovement().y < 0.15) {
                    tryCloudLeap(serverLevel, player);
                }
                PREV_CROUCHING.put(id, crouching);
            }
            player.resetFallDistance();
            if (player.tickCount % 30 == 0) {
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 60, 0, true, false));
            }
        } else {
            PREV_CROUCHING.remove(id);
        }

        if (hasVerdant && player.tickCount % 60 == 0) {
            boolean acted = false;
            if (player.getHealth() < player.getMaxHealth()) {
                player.heal(1.5F);
                acted = true;
            }
            if (player.getFoodData().needsFood()) {
                player.getFoodData().eat(1, 0.6F);
                acted = true;
            }
            if (player.hasEffect(MobEffects.POISON)) {
                player.removeEffect(MobEffects.POISON);
                acted = true;
            }
            if (player.hasEffect(MobEffects.WITHER)) {
                player.removeEffect(MobEffects.WITHER);
                acted = true;
            }
            if (player.hasEffect(MobEffects.HUNGER)) {
                player.removeEffect(MobEffects.HUNGER);
                acted = true;
            }
            if (player.hasEffect(MobEffects.CONFUSION)) {
                player.removeEffect(MobEffects.CONFUSION);
                acted = true;
            }
            if (acted) {
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, player.getX(), player.getY() + 1.0, player.getZ(), 4, 0.35, 0.4, 0.35, 0.02);
            }
        }
    }

    @SubscribeEvent
    static void onFallDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()) {
            return;
        }
        if (!event.getSource().is(DamageTypeTags.IS_FALL)) {
            return;
        }
        int until = SAFE_LANDING_UNTIL.getOrDefault(player.getUUID(), -1);
        if (player.tickCount <= until || hasItem(player, ModItems.CLOUDSTEPPER_RING.get())) {
            event.setCanceled(true);
            player.resetFallDistance();
        }
    }
}
