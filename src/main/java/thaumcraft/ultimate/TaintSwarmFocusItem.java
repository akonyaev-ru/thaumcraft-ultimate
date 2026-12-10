package thaumcraft.ultimate;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.focus.FocusItem;

public class TaintSwarmFocusItem extends FocusItem {
    private static final AspectList COST = new AspectList()
        .add(Aspect.ENTROPY, 35)
        .add(Aspect.WATER, 20)
        .add(Aspect.AIR, 20);

    public TaintSwarmFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0xC026D3;
    }

    @Override
    public AspectList getVisCost(ItemStack focus) {
        return COST;
    }

    @Override
    public boolean isVisCostPerTick(ItemStack focus) {
        return true;
    }

    @Override
    public String getSortingHelper(ItemStack focus) {
        return "TAINTSWARM" + super.getSortingHelper(focus);
    }

    @Override
    public InteractionResult onFocusRightClick(ItemStack wand, Level level, Player player, @Nullable HitResult hit) {
        player.startUsingItem(player.getUsedItemHand());
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUsingFocusTick(ItemStack wand, Player player, int count) {
        if (!(player.level() instanceof ServerLevel serverLevel) || count % 8 != 0) {
            return;
        }
        if (!(wand.getItem() instanceof WandItem wandItem) || !wandItem.consumeAllVis(wand, player, COST, true, false)) {
            player.stopUsingItem();
            return;
        }
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 center = start.add(look.scale(8.0));
        for (int i = 1; i <= 8; i++) {
            Vec3 p = start.add(look.scale(i));
            serverLevel.sendParticles(ParticleTypes.WITCH, p.x, p.y, p.z, 4, 0.45, 0.35, 0.45, 0.04);
        }
        List<LivingEntity> victims = serverLevel.getEntitiesOfClass(
            LivingEntity.class,
            new AABB(start, center).inflate(2.5),
            e -> e != player && e.isAlive()
        );
        for (LivingEntity victim : victims) {
            victim.hurt(serverLevel.damageSources().magic(), 7.0F);
            victim.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
            victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
        }
        serverLevel.playSound(null, player.blockPosition(), SoundEvents.BEE_LOOP_AGGRESSIVE, SoundSource.PLAYERS, 0.35F, 0.65F);
    }
}
