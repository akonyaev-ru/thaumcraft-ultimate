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
import thaumcraft.aspect.Aspect;
import thaumcraft.network.NodeZapPayload;
import thaumcraft.platform.ModNetwork;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.Wands;

/**
 * Twilight Forest x Thaumcraft Relic: Scepter of the Twilight Forest (Скипетр Сумеречного Леса).
 * - Passive (anywhere in inventory): recharges all six primal Vis in every Wand in the player's
 *   inventory (+1 Vis/2s in any dimension, +3 Vis/2s inside The Twilight Forest!).
 * - Active (RMB): fires a triple Lich Twilight Bolt (3 emerald-gold arcane beams, 11 dmg each,
 *   siphoning +2 HP on hit).
 */
public class TwilightScepterItem extends Item {
    public TwilightScepterItem(Properties properties) {
        super(properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide() || !(entity instanceof Player player) || player.tickCount % 40 != 0) {
            return;
        }
        boolean inTwilight = "twilightforest".equals(level.dimension().location().getNamespace());
        int amount = inTwilight ? 300 : 100; // 3.0 Vis in Twilight Forest, 1.0 Vis elsewhere
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack item = player.getInventory().getItem(i);
            if (item.getItem() instanceof WandItem) {
                int max = Wands.getMaxVis(item);
                for (Aspect primal : Aspect.getPrimalAspects()) {
                    int cur = Wands.getVis(item, primal);
                    if (cur < max) {
                        Wands.addRealVis(item, primal, Math.min(amount, max - cur), true);
                    }
                }
            }
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            Vec3 eye = player.getEyePosition();
            Vec3 forward = player.getLookAngle();
            boolean healed = false;

            for (double angleDeg : new double[]{-8.0, 0.0, 8.0}) {
                Vec3 dir = forward.yRot((float) Math.toRadians(angleDeg));
                Vec3 end = eye.add(dir.scale(34.0));
                AABB search = player.getBoundingBox().expandTowards(dir.scale(34.0)).inflate(1.2);
                EntityHitResult eHit = ProjectileUtil.getEntityHitResult(
                    level, player, eye, end, search,
                    e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator()
                );
                HitResult bHit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
                Vec3 hitPos;
                LivingEntity target = null;
                double bDist = bHit.getType() == HitResult.Type.MISS ? Double.MAX_VALUE : eye.distanceToSqr(bHit.getLocation());
                if (eHit != null && eye.distanceToSqr(eHit.getLocation()) < bDist && eHit.getEntity() instanceof LivingEntity living) {
                    hitPos = eHit.getLocation();
                    target = living;
                } else if (bHit.getType() != HitResult.Type.MISS) {
                    hitPos = bHit.getLocation();
                } else {
                    hitPos = end;
                }

                Vec3 start = eye.add(dir.scale(0.6)).add(0.0, -0.15, 0.0);
                ModNetwork.sendToNear(
                    serverLevel, null, hitPos.x, hitPos.y, hitPos.z, 48.0,
                    new NodeZapPayload((float) start.x, (float) start.y, (float) start.z, (float) hitPos.x, (float) hitPos.y, (float) hitPos.z)
                );
                int steps = Math.max(8, (int) (start.distanceTo(hitPos) * 2.0));
                for (int i = 0; i <= steps; i += 2) {
                    Vec3 p = start.lerp(hitPos, i / (double) steps);
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.x, p.y, p.z, 1, 0.04, 0.04, 0.04, 0.01);
                }

                if (target != null) {
                    target.hurt(serverLevel.damageSources().indirectMagic(player, player), 11.0F);
                    if (!healed) {
                        player.heal(2.0F);
                        healed = true;
                    }
                }
            }
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.EVOKER_CAST_SPELL, SoundSource.PLAYERS, 0.8F, 1.35F);
            player.getCooldowns().addCooldown(this, 16);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.thaumcraft.twilight_scepter.1").withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.translatable("tooltip.thaumcraft.twilight_scepter.2").withStyle(ChatFormatting.AQUA));
    }
}
