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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import thaumcraft.item.gear.Repairable;
import thaumcraft.item.gear.TcMaterials;
import thaumcraft.platform.Registration;

public class PrimalBladeItem extends SwordItem implements Repairable {
    public PrimalBladeItem(Properties properties) {
        super(Registration.tier(TcMaterials.ICHOR_TOOL), properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide() && entity.tickCount % 30 == 0 && stack.isDamaged()) {
            stack.setDamageValue(Math.max(0, stack.getDamageValue() - 1));
        }
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.level() instanceof ServerLevel serverLevel && attacker instanceof Player player) {
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
            target.hurt(serverLevel.damageSources().indirectMagic(player, player), 5.0F);
            serverLevel.sendParticles(
                ParticleTypes.WITCH,
                target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                8, 0.25, 0.35, 0.25, 0.04
            );
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && !player.getCooldowns().isOnCooldown(this)) {
            if (level instanceof ServerLevel serverLevel) {
                Vec3 start = player.getEyePosition();
                Vec3 look = player.getLookAngle();
                double range = 14.0;
                for (int i = 1; i <= 14; i++) {
                    Vec3 p = start.add(look.scale(i));
                    serverLevel.sendParticles(ParticleTypes.PORTAL, p.x, p.y, p.z, 3, 0.12, 0.12, 0.12, 0.02);
                    serverLevel.sendParticles(ParticleTypes.WITCH, p.x, p.y, p.z, 2, 0.1, 0.1, 0.1, 0.02);
                }
                Vec3 end = start.add(look.scale(range));
                AABB box = new AABB(start, end).inflate(1.2);
                for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive())) {
                    if (target.getBoundingBox().inflate(0.6).clip(start, end).isPresent()) {
                        target.hurt(serverLevel.damageSources().indirectMagic(player, player), 12.0F);
                        target.addEffect(new MobEffectInstance(MobEffects.WITHER, 120, 1));
                    }
                }
                serverLevel.playSound(null, player.blockPosition(), SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 0.65F, 1.25F);
                player.getCooldowns().addCooldown(this, 30);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.primal_blade.tooltip").withStyle(ChatFormatting.DARK_PURPLE));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
