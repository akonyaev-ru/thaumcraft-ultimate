package thaumcraft.ultimate;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import thaumcraft.aspect.Aspect;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.node.NodeType;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.research.Warp;
import thaumcraft.research.WarpType;
import thaumcraft.wand.Wands;

/**
 * Aura Beacon: links to a live Aura Node within 2 blocks and broadcasts
 * wireless wand charging (32-block radius) + node-type base buffs!
 * Hybrid Aura Nodes grant BOTH type buffs simultaneously and charge wands 2.5x faster.
 */
public class AuraBeaconBlockEntity extends TcBlockEntity {
    public static final double RADIUS = 32.0;
    private static final Map<ResourceKey<Level>, Set<BlockPos>> ACTIVE = new ConcurrentHashMap<>();
    private int ticks;

    public AuraBeaconBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AURA_BEACON.get(), pos, state);
    }

    public static boolean isNearActiveBeacon(ServerLevel level, BlockPos target) {
        Set<BlockPos> set = ACTIVE.get(level.dimension());
        if (set == null || set.isEmpty()) {
            return false;
        }
        double rSq = RADIUS * RADIUS;
        for (BlockPos pos : set) {
            if (pos.distSqr(target) <= rSq && level.isLoaded(pos)
                && level.getBlockEntity(pos) instanceof AuraBeaconBlockEntity
                && findAttachedNode(level, pos) != null) {
                return true;
            }
        }
        return false;
    }

    public static void clearLevel(Level level) {
        ACTIVE.remove(level.dimension());
    }

    public static void clearAll() {
        ACTIVE.clear();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide()) {
            ACTIVE.computeIfAbsent(level.dimension(), k -> ConcurrentHashMap.newKeySet()).add(worldPosition.immutable());
        }
    }

    @Override
    public void setRemoved() {
        if (level != null && !level.isClientSide()) {
            Set<BlockPos> set = ACTIVE.get(level.dimension());
            if (set != null) {
                set.remove(worldPosition);
            }
        }
        super.setRemoved();
    }

    public static @Nullable NodeBlockEntity findAttachedNode(ServerLevel level, BlockPos center) {
        // Check directly above first (most natural placement), then within 2 blocks
        BlockEntity above = level.getBlockEntity(center.above());
        if (above instanceof NodeBlockEntity n) {
            return n;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    if (level.isLoaded(cursor) && level.getBlockEntity(cursor) instanceof NodeBlockEntity n) {
                        return n;
                    }
                }
            }
        }
        return null;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AuraBeaconBlockEntity beacon) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        beacon.ticks++;
        if (beacon.ticks % 20 != 0) {
            return;
        }
        NodeBlockEntity node = findAttachedNode(serverLevel, pos);
        if (node == null) {
            return;
        }

        // Subtle upward beacon beam particles
        serverLevel.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5, 2, 0.12, 0.35, 0.12, 0.02);

        boolean hybrid = node.getSecondaryNodeType() != null;
        int chargeCentivis = hybrid ? 250 : 100; // 2.5 vis/sec for hybrid, 1.0 vis/sec for normal

        List<ServerPlayer> players = serverLevel.getEntitiesOfClass(ServerPlayer.class, new AABB(pos).inflate(RADIUS), ServerPlayer::isAlive);
        for (ServerPlayer player : players) {
            // 1. Wirelessly recharge every wand/staff in the player's inventory
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack stack = player.getInventory().getItem(i);
                if (!stack.isEmpty() && Wands.isWand(stack)) {
                    for (Aspect primal : Aspect.getPrimalAspects()) {
                        if (Wands.getVis(stack, primal) < Wands.getMaxVis(stack)) {
                            Wands.addRealVis(stack, primal, chargeCentivis, true);
                        }
                    }
                }
            }

            // 2. Apply base buffs every 3 seconds (for hybrid nodes: BOTH buffs!)
            if (beacon.ticks % 60 == 0) {
                applyTypeBuff(player, node.getNodeType(), beacon.ticks);
                if (node.getSecondaryNodeType() != null) {
                    applyTypeBuff(player, node.getSecondaryNodeType(), beacon.ticks);
                }
            }
        }
    }

    private static void applyTypeBuff(ServerPlayer player, NodeType type, int ticks) {
        switch (type) {
            case STORM -> {
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 120, 1, true, false));
            }
            case TEMPORAL -> {
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 120, 1, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1, true, false));
            }
            case ELDRITCH -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 1, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false));
            }
            case ALCHEMICAL -> {
                player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120, 0, true, false));
                player.removeEffect(MobEffects.POISON);
                player.removeEffect(MobEffects.WITHER);
            }
            case VERDANT -> {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1, true, false));
                if (player.getFoodData().needsFood()) {
                    player.getFoodData().eat(1, 0.5F);
                }
            }
            case RESONANT -> {
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 120, 1, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.LUCK, 120, 1, true, false));
            }
            case PURE -> {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0, true, false));
                if (ticks % 240 == 0) {
                    if (Warp.get(player, WarpType.TEMPORARY) > 0) {
                        Warp.add(player, -1, WarpType.TEMPORARY);
                    } else if (Warp.get(player, WarpType.STICKY) > 0) {
                        Warp.add(player, -1, WarpType.STICKY);
                    }
                }
            }
            case HUNGRY -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 1, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 0, true, false));
            }
            default -> {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 120, 0, true, false));
            }
        }
    }
}
