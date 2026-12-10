package thaumcraft.ultimate;

import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.platform.Teleport;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.Wands;
import thaumcraft.wand.focus.FocusItem;

/**
 * Focus: Rift Blink (Набалдашник «Разлом Телепортации»).
 * - RMB: instant short-range Blink up to 24 blocks along gaze (passes thin walls, grants 3s Slow Falling).
 * - Shift+RMB on a block: saves current standing location into up to 5 waypoint slots.
 * - Shift+RMB looking up (pitch < -25): cycles active waypoint slot (#1..#5).
 * - Shift+RMB looking forward in air: teleports to the active saved waypoint (even across dimensions!).
 */
public class RiftBlinkFocusItem extends FocusItem {
    public static final int MAX_WAYPOINTS = 5;
    private static final double BLINK_RANGE = 24.0;

    private static final AspectList BLINK_COST = new AspectList()
        .add(Aspect.AIR, 40)
        .add(Aspect.ENTROPY, 30);

    private static final AspectList RECALL_COST = new AspectList()
        .add(Aspect.AIR, 120)
        .add(Aspect.ORDER, 80)
        .add(Aspect.ENTROPY, 80);

    public RiftBlinkFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0xA855F7;
    }

    @Override
    public AspectList getVisCost(ItemStack focus) {
        return BLINK_COST;
    }

    @Override
    public boolean isVisCostPerTick(ItemStack focus) {
        return false;
    }

    @Override
    public String getSortingHelper(ItemStack focus) {
        return "RIFTBLINK" + super.getSortingHelper(focus);
    }

    @Override
    public InteractionResult onFocusRightClick(ItemStack wand, Level level, Player player, @Nullable HitResult hit) {
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack focusStack = Wands.getFocusItem(wand);

        if (player.isShiftKeyDown()) {
            List<GlobalPos> waypoints = new ArrayList<>(UltimateKeys.RIFT_WAYPOINTS.getOrDefault(focusStack, List.of()));
            int idx = UltimateKeys.RIFT_INDEX.getOrDefault(focusStack, 0);

            // 1. Shift+RMB looking up -> cycle active waypoint slot
            if (player.getXRot() < -25.0F) {
                if (waypoints.isEmpty()) {
                    player.displayClientMessage(Component.translatable("tc.focus_rift_blink.no_waypoints").withStyle(ChatFormatting.YELLOW), true);
                    return InteractionResult.SUCCESS;
                }
                int nextIdx = (idx + 1) % waypoints.size();
                UltimateKeys.RIFT_INDEX.set(focusStack, nextIdx);
                Wands.setFocus(wand, focusStack);
                GlobalPos wp = waypoints.get(nextIdx);
                serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.PLAYERS, 0.7F, 1.35F);
                player.displayClientMessage(
                    Component.translatable(
                        "tc.focus_rift_blink.waypoint_selected",
                        nextIdx + 1,
                        waypoints.size(),
                        wp.pos().getX(),
                        wp.pos().getY(),
                        wp.pos().getZ()
                    ).withStyle(ChatFormatting.LIGHT_PURPLE),
                    true
                );
                return InteractionResult.SUCCESS;
            }

            // 2. Shift+RMB on nearby block -> save current standing position as waypoint
            if (hit instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK
                && bhr.getLocation().distanceToSqr(player.getEyePosition()) <= 25.0) {
                GlobalPos current = GlobalPos.of(serverLevel.dimension(), player.blockPosition().immutable());
                int savedSlot;
                if (waypoints.size() < MAX_WAYPOINTS) {
                    waypoints.add(current);
                    savedSlot = waypoints.size() - 1;
                } else {
                    savedSlot = Math.floorMod(idx, MAX_WAYPOINTS);
                    waypoints.set(savedSlot, current);
                }
                UltimateKeys.RIFT_WAYPOINTS.set(focusStack, waypoints);
                UltimateKeys.RIFT_INDEX.set(focusStack, savedSlot);
                Wands.setFocus(wand, focusStack);
                serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.4F);
                serverLevel.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.4, 0.6, 0.4, 0.08);
                player.displayClientMessage(
                    Component.translatable(
                        "tc.focus_rift_blink.waypoint_saved",
                        savedSlot + 1,
                        MAX_WAYPOINTS,
                        current.pos().getX(),
                        current.pos().getY(),
                        current.pos().getZ()
                    ).withStyle(ChatFormatting.AQUA),
                    true
                );
                return InteractionResult.SUCCESS;
            }

            // 3. Shift+RMB looking forward in air -> recall to active waypoint
            if (waypoints.isEmpty()) {
                player.displayClientMessage(Component.translatable("tc.focus_rift_blink.no_waypoints").withStyle(ChatFormatting.YELLOW), true);
                return InteractionResult.PASS;
            }
            if (player.getCooldowns().isOnCooldown(wand.getItem())) {
                return InteractionResult.PASS;
            }
            if (!player.getAbilities().instabuild
                && (!(wand.getItem() instanceof WandItem wandItem) || !wandItem.consumeAllVis(wand, player, RECALL_COST, true, false))) {
                return InteractionResult.PASS;
            }
            int activeIdx = Math.floorMod(idx, waypoints.size());
            GlobalPos wp = waypoints.get(activeIdx);
            ServerLevel destLevel = serverPlayer.server.getLevel(wp.dimension());
            if (destLevel == null) {
                return InteractionResult.FAIL;
            }
            spawnRiftBurst(serverLevel, player.position());
            Vec3 dest = new Vec3(wp.pos().getX() + 0.5, wp.pos().getY() + 0.2, wp.pos().getZ() + 0.5);
            if (destLevel == serverLevel) {
                serverPlayer.teleportTo(dest.x, dest.y, dest.z);
            } else {
                Teleport.to(serverPlayer, destLevel, dest, player.getYRot(), player.getXRot());
            }
            player.resetFallDistance();
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false));
            spawnRiftBurst(destLevel, dest);
            destLevel.playSound(null, wp.pos(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.9F, 1.1F);
            player.displayClientMessage(
                Component.translatable("tc.focus_rift_blink.teleported", activeIdx + 1).withStyle(ChatFormatting.LIGHT_PURPLE),
                true
            );
            player.getCooldowns().addCooldown(wand.getItem(), 30);
            return InteractionResult.SUCCESS;
        }

        // Normal RMB: instant Blink up to 24 blocks along gaze
        if (player.getCooldowns().isOnCooldown(wand.getItem())) {
            return InteractionResult.PASS;
        }
        if (!player.getAbilities().instabuild
            && (!(wand.getItem() instanceof WandItem wandItem) || !wandItem.consumeAllVis(wand, player, BLINK_COST, true, false))) {
            return InteractionResult.PASS;
        }

        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 far = eye.add(look.scale(BLINK_RANGE));
        BlockHitResult clip = serverLevel.clip(new ClipContext(eye, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 target = far;
        if (clip.getType() == HitResult.Type.BLOCK) {
            // Try phasing through thin walls (up to 3 blocks behind impact) if safe air awaits; else land right before wall
            Vec3 hitLoc = clip.getLocation();
            Vec3 phased = findSafePointAlong(serverLevel, hitLoc.add(look.scale(1.5)), look, 4.0);
            target = phased != null ? phased : hitLoc.subtract(look.scale(0.85));
        }

        BlockPos destPos = BlockPos.containing(target);
        if (!isPassable(serverLevel, destPos) || !isPassable(serverLevel, destPos.above())) {
            // Pull back gently to nearest safe air spot along ray
            Vec3 safe = findSafeBacktrack(serverLevel, eye, target);
            if (safe == null) {
                return InteractionResult.PASS;
            }
            target = safe;
        }

        spawnRiftBurst(serverLevel, player.position());
        serverPlayer.teleportTo(target.x, target.y, target.z);
        player.resetFallDistance();
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false));
        spawnRiftBurst(serverLevel, target);
        serverLevel.playSound(null, BlockPos.containing(target), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.85F, 1.35F);
        player.getCooldowns().addCooldown(wand.getItem(), 12);
        return InteractionResult.SUCCESS;
    }

    private static @Nullable Vec3 findSafePointAlong(ServerLevel level, Vec3 start, Vec3 dir, double maxDist) {
        for (double d = 0.0; d <= maxDist; d += 0.6) {
            Vec3 cand = start.add(dir.scale(d));
            BlockPos p = BlockPos.containing(cand);
            if (isPassable(level, p) && isPassable(level, p.above())) {
                return new Vec3(p.getX() + 0.5, p.getY() + 0.1, p.getZ() + 0.5);
            }
        }
        return null;
    }

    private static @Nullable Vec3 findSafeBacktrack(ServerLevel level, Vec3 eye, Vec3 target) {
        for (int i = 1; i <= 20; i++) {
            Vec3 cand = target.lerp(eye, i / 20.0);
            BlockPos p = BlockPos.containing(cand);
            if (isPassable(level, p) && isPassable(level, p.above())) {
                return new Vec3(p.getX() + 0.5, p.getY() + 0.1, p.getZ() + 0.5);
            }
        }
        return null;
    }

    private static boolean isPassable(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    private static void spawnRiftBurst(ServerLevel level, Vec3 pos) {
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, pos.x, pos.y + 1.0, pos.z, 22, 0.4, 0.7, 0.4, 0.08);
        level.sendParticles(ParticleTypes.PORTAL, pos.x, pos.y + 1.0, pos.z, 18, 0.35, 0.6, 0.35, 0.15);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        List<GlobalPos> wps = UltimateKeys.RIFT_WAYPOINTS.getOrDefault(stack, List.of());
        if (!wps.isEmpty()) {
            int idx = Math.floorMod(UltimateKeys.RIFT_INDEX.getOrDefault(stack, 0), wps.size());
            GlobalPos wp = wps.get(idx);
            tooltip.add(
                Component.translatable("tc.focus_rift_blink.waypoint_selected", idx + 1, wps.size(), wp.pos().getX(), wp.pos().getY(), wp.pos().getZ())
                    .withStyle(ChatFormatting.LIGHT_PURPLE)
            );
        }
        tooltip.add(Component.translatable("tc.focus_rift_blink.tooltip").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
