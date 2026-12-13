package thaumcraft.ultimate;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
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
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.network.NodeZapPayload;
import thaumcraft.platform.ModNetwork;
import thaumcraft.wand.WandItem;

/**
 * Thaumic Augmentation Impulse Cannon (Импульсная Пушка):
 * Shift+RMB switches between 3 Vis lenses:
 *  0 - Focused Beam (40 blocks, 16 armor-piercing magic dmg)
 *  1 - Railgun Piercer (44 blocks, pierces all enemies along the line for 14 dmg)
 *  2 - Burst Shockwave (24 blocks, 5-block AOE blast for 12 dmg + strong knockback)
 */
public class ImpulseCannonItem extends Item {
    private static final AspectList VIS_COST = new AspectList()
        .add(Aspect.AIR, 25)
        .add(Aspect.ENTROPY, 20)
        .add(Aspect.ORDER, 15);

    public ImpulseCannonItem(Properties properties) {
        super(properties);
    }

    public static int getLens(ItemStack stack) {
        return Math.floorMod(UltimateKeys.IMPULSE_LENS.getOrDefault(stack, 0), 3);
    }

    private static boolean consumeVis(Player player) {
        if (player.getAbilities().instabuild) {
            return true;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack inv = player.getInventory().getItem(i);
            if (inv.getItem() instanceof WandItem wand && wand.consumeAllVis(inv, player, VIS_COST, true, false)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        ServerLevel serverLevel = (ServerLevel) level;

        if (player.isShiftKeyDown()) {
            int next = (getLens(stack) + 1) % 3;
            UltimateKeys.IMPULSE_LENS.set(stack, next);
            player.displayClientMessage(Component.translatable("tc.impulse_cannon.lens." + next).withStyle(ChatFormatting.AQUA), true);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.6F, 1.4F);
            return InteractionResultHolder.success(stack);
        }

        if (!consumeVis(player)) {
            player.displayClientMessage(Component.translatable("tc.impulse_cannon.no_vis").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }

        int lens = getLens(stack);
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 muzzle = eye.add(look.scale(0.8)).add(0.0, -0.15, 0.0);

        if (lens == 0) {
            // Focused Beam
            Vec3 end = eye.add(look.scale(40.0));
            HitResult bHit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            double maxDistSq = bHit.getType() == HitResult.Type.MISS ? 1600.0 : eye.distanceToSqr(bHit.getLocation());
            AABB box = player.getBoundingBox().expandTowards(look.scale(40.0)).inflate(1.2);
            EntityHitResult eHit = ProjectileUtil.getEntityHitResult(
                level, player, eye, end, box,
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator()
            );
            Vec3 hitPos = bHit.getType() != HitResult.Type.MISS ? bHit.getLocation() : end;
            if (eHit != null && eye.distanceToSqr(eHit.getLocation()) < maxDistSq && eHit.getEntity() instanceof LivingEntity living) {
                hitPos = eHit.getLocation();
                living.hurt(serverLevel.damageSources().indirectMagic(player, player), 16.0F);
                serverLevel.sendParticles(ParticleTypes.END_ROD, hitPos.x, hitPos.y, hitPos.z, 12, 0.25, 0.25, 0.25, 0.06);
            }
            ModNetwork.sendToNear(serverLevel, null, hitPos.x, hitPos.y, hitPos.z, 56.0,
                new NodeZapPayload((float) muzzle.x, (float) muzzle.y, (float) muzzle.z, (float) hitPos.x, (float) hitPos.y, (float) hitPos.z));
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.7F, 1.8F);
            player.getCooldowns().addCooldown(this, 14);
        } else if (lens == 1) {
            // Piercing Railgun
            Vec3 end = eye.add(look.scale(44.0));
            HitResult bHit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            Vec3 stop = bHit.getType() != HitResult.Type.MISS ? bHit.getLocation() : end;
            double len = eye.distanceTo(stop);
            Set<Integer> hitIds = new HashSet<>();
            for (double d = 1.0; d <= len; d += 1.0) {
                Vec3 p = eye.add(look.scale(d));
                if (((int) d) % 2 == 0) {
                    serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 2, 0.08, 0.08, 0.08, 0.02);
                }
                AABB slice = new AABB(p.x - 0.9, p.y - 0.9, p.z - 0.9, p.x + 0.9, p.y + 0.9, p.z + 0.9);
                for (LivingEntity mob : serverLevel.getEntitiesOfClass(LivingEntity.class, slice, e -> e != player && e.isAlive())) {
                    if (hitIds.add(mob.getId())) {
                        mob.hurt(serverLevel.damageSources().indirectMagic(player, player), 14.0F);
                    }
                }
            }
            ModNetwork.sendToNear(serverLevel, null, stop.x, stop.y, stop.z, 56.0,
                new NodeZapPayload((float) muzzle.x, (float) muzzle.y, (float) muzzle.z, (float) stop.x, (float) stop.y, (float) stop.z));
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.65F, 1.55F);
            player.getCooldowns().addCooldown(this, 22);
        } else {
            // Burst Shockwave
            Vec3 end = eye.add(look.scale(24.0));
            HitResult bHit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            Vec3 pos = bHit.getType() != HitResult.Type.MISS ? bHit.getLocation() : end;
            ModNetwork.sendToNear(serverLevel, null, pos.x, pos.y, pos.z, 48.0,
                new NodeZapPayload((float) muzzle.x, (float) muzzle.y, (float) muzzle.z, (float) pos.x, (float) pos.y, (float) pos.z));
            serverLevel.sendParticles(ParticleTypes.SONIC_BOOM, pos.x, pos.y + 0.3, pos.z, 1, 0, 0, 0, 0);
            serverLevel.sendParticles(ParticleTypes.CLOUD, pos.x, pos.y + 0.3, pos.z, 24, 1.8, 0.6, 1.8, 0.08);
            AABB area = new AABB(pos.x - 5.0, pos.y - 3.0, pos.z - 5.0, pos.x + 5.0, pos.y + 3.5, pos.z + 5.0);
            for (LivingEntity mob : serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive())) {
                mob.hurt(serverLevel.damageSources().indirectMagic(player, player), 12.0F);
                Vec3 push = mob.position().subtract(pos);
                if (push.lengthSqr() > 0.01) {
                    Vec3 kb = push.normalize().scale(1.35);
                    mob.setDeltaMovement(kb.x, Math.max(0.45, mob.getDeltaMovement().y + 0.35), kb.z);
                    mob.hurtMarked = true;
                }
            }
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.6F, 1.4F);
            player.getCooldowns().addCooldown(this, 26);
        }
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.impulse_cannon.lens." + getLens(stack)).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.thaumcraft.impulse_cannon.desc").withStyle(ChatFormatting.GOLD));
    }
}
