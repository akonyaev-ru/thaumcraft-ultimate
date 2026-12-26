package thaumcraft.ultimate;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import thaumcraft.Thaumcraft;
import thaumcraft.node.NodeBlockEntity;

/**
 * Mega-Node Apotheosis tier registry, milestone advancement granting,
 * and Tier-4 (10,000+ Vis) Immortal Sanctuary Shield handler.
 */
@EventBusSubscriber(modid = Thaumcraft.MODID)
public final class MegaNodeEvents {
    public static final int TIER_1_VIS = 1_000;
    public static final int TIER_2_VIS = 3_000;
    public static final int TIER_3_VIS = 5_000;
    public static final int TIER_4_VIS = 10_000;

    private static final long SHIELD_COOLDOWN_TICKS = 3600L; // 3 minutes
    private static final Map<UUID, Long> LAST_SHIELD = new ConcurrentHashMap<>();

    private MegaNodeEvents() {
    }

    public static int totalVis(NodeBlockEntity node) {
        if (node == null) {
            return 0;
        }
        return Math.max(node.getAspectsBase().visSize(), node.getAspects().visSize());
    }

    public static int tierFor(int totalVis) {
        if (totalVis >= TIER_4_VIS) {
            return 4;
        }
        if (totalVis >= TIER_3_VIS) {
            return 3;
        }
        if (totalVis >= TIER_2_VIS) {
            return 2;
        }
        if (totalVis >= TIER_1_VIS) {
            return 1;
        }
        return 0;
    }

    public static double radiusFor(int tier) {
        return switch (tier) {
            case 4 -> 128.0;
            case 3 -> 96.0;
            case 2 -> 72.0;
            case 1 -> 48.0;
            default -> AuraBeaconBlockEntity.RADIUS;
        };
    }

    public static double speedMultiplierFor(int tier) {
        return switch (tier) {
            case 4 -> 4.0;
            case 3 -> 3.0;
            case 2 -> 2.0;
            case 1 -> 1.5;
            default -> 1.0;
        };
    }

    public static void awardMilestones(ServerPlayer player, int totalVis) {
        if (totalVis >= TIER_1_VIS) {
            grantAdvancement(player, "arcane_horizons/mega_node_1k");
        }
        if (totalVis >= TIER_3_VIS) {
            grantAdvancement(player, "arcane_horizons/mega_node_5k");
        }
        if (totalVis >= TIER_4_VIS) {
            grantAdvancement(player, "arcane_horizons/mega_node_10k");
        }
    }

    private static void grantAdvancement(ServerPlayer player, String path) {
        if (player.getServer() == null) {
            return;
        }
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(Thaumcraft.MODID, path);
        AdvancementHolder holder = player.getServer().getAdvancements().get(id);
        if (holder == null) {
            return;
        }
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(holder);
        if (!progress.isDone()) {
            for (String criterion : progress.getRemainingCriteria()) {
                player.getAdvancements().award(holder, criterion);
            }
        }
    }

    @SubscribeEvent
    static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()) {
            return;
        }
        if (event.getAmount() < player.getHealth()) {
            return;
        }
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!AuraBeaconBlockEntity.hasApotheosisShield(player)) {
            return;
        }
        long now = serverLevel.getGameTime();
        Long last = LAST_SHIELD.get(player.getUUID());
        if (last != null && now - last < SHIELD_COOLDOWN_TICKS) {
            return;
        }
        LAST_SHIELD.put(player.getUUID(), now);
        event.setCanceled(true);
        player.setHealth(player.getMaxHealth());
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 2, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 240, 2, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 240, 0, true, false));
        serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, player.getX(), player.getY() + 1.0, player.getZ(), 40, 0.7, 1.0, 0.7, 0.2);
        serverLevel.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.9F, 1.1F);
        player.displayClientMessage(Component.translatable("tc.mega_node.shield_saved").withStyle(ChatFormatting.GOLD), true);
    }
}
