package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Thaumcraft 6 Arcane Grapple Gun (Магический Крюк-кошка):
 * - RMB: Fires an arcane grappling tether up to 44 blocks to any block or mob, launching
 *   the player along the chain with soft landing protection.
 * - Shift+RMB: Cycles Pull Mode (Zip Launch / Smooth Glide / Pull Target Mob).
 */
public class GrappleGunItem extends Item {
    private static final double RANGE = 44.0;
    private static final int MODE_ZIP = 0;
    private static final int MODE_GLIDE = 1;
    private static final int MODE_PULL_MOB = 2;

    public GrappleGunItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int mode = UltimateKeys.GRAPPLE_MODE.getOrDefault(stack, MODE_ZIP);

        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                int next = (mode + 1) % 3;
                UltimateKeys.GRAPPLE_MODE.set(stack, next);
                player.displayClientMessage(
                    Component.translatable("tooltip.thaumcraft.grapple_gun.mode." + next).withStyle(ChatFormatting.GOLD),
                    true
                );
                level.playSound(null, player.blockPosition(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.6F, 1.3F);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            Vec3 eye = player.getEyePosition();
            Vec3 look = player.getLookAngle();
            Vec3 end = eye.add(look.scale(RANGE));

            // Check entity hit first for mob grappling
            AABB box = player.getBoundingBox().expandTowards(look.scale(RANGE)).inflate(1.2);
            EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                level, player, eye, end, box,
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator()
            );

            HitResult blockHit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            Vec3 anchor = null;
            Entity hitEntity = null;

            double blockDist = blockHit.getType() == HitResult.Type.MISS ? Double.MAX_VALUE : eye.distanceToSqr(blockHit.getLocation());
            if (entityHit != null && eye.distanceToSqr(entityHit.getLocation()) < blockDist) {
                hitEntity = entityHit.getEntity();
                anchor = entityHit.getLocation();
            } else if (blockHit.getType() != HitResult.Type.MISS) {
                anchor = blockHit.getLocation();
            }

            if (anchor == null) {
                level.playSound(null, player.blockPosition(), SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.5F, 1.4F);
                return InteractionResultHolder.fail(stack);
            }

            // Render glowing arcane chain particles along the tether
            Vec3 start = eye.add(look.scale(0.6)).add(0.0, -0.25, 0.0);
            double dist = start.distanceTo(anchor);
            int steps = Math.max(8, (int) (dist * 3.0));
            for (int i = 0; i <= steps; i++) {
                double t = i / (double) steps;
                Vec3 p = start.lerp(anchor, t);
                serverLevel.sendParticles(i % 3 == 0 ? ParticleTypes.END_ROD : ParticleTypes.CRIT, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            }

            if (mode == MODE_PULL_MOB && hitEntity instanceof LivingEntity target) {
                Vec3 pull = eye.subtract(target.position()).normalize().scale(1.65).add(0.0, 0.45, 0.0);
                target.setDeltaMovement(pull);
                target.hurtMarked = true;
                level.playSound(null, player.blockPosition(), SoundEvents.FISHING_BOBBER_RETRIEVE, SoundSource.PLAYERS, 0.9F, 0.85F);
            } else {
                Vec3 delta = anchor.subtract(player.position());
                double speed = mode == MODE_GLIDE ? Math.min(1.65, 0.7 + dist * 0.04) : Math.min(2.45, 1.05 + dist * 0.055);
                Vec3 vel = delta.normalize().scale(speed).add(0.0, mode == MODE_GLIDE ? 0.35 : 0.48, 0.0);
                player.setDeltaMovement(vel);
                player.hurtMarked = true;
                player.resetFallDistance();
                Tc6ArtifactsEvents.grantSafeLanding(player, 100);
                if (mode == MODE_GLIDE) {
                    player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 70, 0, true, false));
                }
                level.playSound(null, player.blockPosition(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 0.8F, 1.45F);
                level.playSound(null, player.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 0.7F, 1.2F);
            }
            player.getCooldowns().addCooldown(this, 10);
        }

        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int mode = UltimateKeys.GRAPPLE_MODE.getOrDefault(stack, MODE_ZIP);
        tooltip.add(Component.translatable("tooltip.thaumcraft.grapple_gun.mode." + mode).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.thaumcraft.grapple_gun.hint").withStyle(ChatFormatting.GRAY));
    }
}
