package thaumcraft.ultimate;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.focus.FocusItem;

/**
 * Twilight Forest x Thaumcraft Focus: Snow Queen's Blizzard (Набалдашник: Ледяная Буря).
 * Summons a 7-block glacial storm at aim point: deals 13.0 frost damage, deep-freezes enemies,
 * applies Slowness IV, and grants the caster an icy Absorption II barrier for 12s.
 */
public class SnowQueenFocusItem extends FocusItem {
    private static final AspectList COST = new AspectList()
        .add(Aspect.WATER, 45)
        .add(Aspect.AIR, 30)
        .add(Aspect.ORDER, 20);

    public SnowQueenFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0x7AE8FF;
    }

    @Override
    public AspectList getVisCost(ItemStack focus) {
        return COST;
    }

    @Override
    public boolean isVisCostPerTick(ItemStack focus) {
        return false;
    }

    @Override
    public String getSortingHelper(ItemStack focus) {
        return "SNOWQUEEN" + super.getSortingHelper(focus);
    }

    @Override
    public InteractionResult onFocusRightClick(ItemStack wand, Level level, Player player, @Nullable HitResult hit) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        if (player.getCooldowns().isOnCooldown(wand.getItem())) {
            return InteractionResult.PASS;
        }
        if (!player.getAbilities().instabuild
            && (!(wand.getItem() instanceof WandItem wandItem) || !wandItem.consumeAllVis(wand, player, COST, true, false))) {
            return InteractionResult.PASS;
        }

        Vec3 eye = player.getEyePosition();
        Vec3 end = eye.add(player.getLookAngle().scale(26.0));
        HitResult bHit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 center = bHit.getType() != HitResult.Type.MISS ? bHit.getLocation() : end;

        // Swirling blizzard crystal vortex
        for (int i = 0; i < 36; i++) {
            double ang = (Math.PI * 2.0 * i) / 36.0;
            double r = 2.0 + (i % 5) * 1.1;
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, center.x + Math.cos(ang) * r, center.y + 0.5 + (i % 3), center.z + Math.sin(ang) * r, 2, 0.25, 0.4, 0.25, 0.04);
        }
        serverLevel.sendParticles(ParticleTypes.CLOUD, center.x, center.y + 1.0, center.z, 24, 3.2, 0.8, 3.2, 0.04);
        serverLevel.playSound(null, BlockPos.containing(center), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.85F, 1.4F);
        serverLevel.playSound(null, player.blockPosition(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 0.7F, 1.2F);

        AABB area = new AABB(center.x - 7.0, center.y - 3.0, center.z - 7.0, center.x + 7.0, center.y + 4.0, center.z + 7.0);
        for (LivingEntity mob : serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive())) {
            mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 3));
            mob.setTicksFrozen(Math.min(mob.getTicksRequiredToFreeze() + 140, mob.getTicksFrozen() + 160));
            mob.hurt(serverLevel.damageSources().freeze(), 13.0F);
        }

        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 240, 1, true, false));
        player.getCooldowns().addCooldown(wand.getItem(), 26);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.focus_snow_queen.tooltip").withStyle(ChatFormatting.AQUA));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
