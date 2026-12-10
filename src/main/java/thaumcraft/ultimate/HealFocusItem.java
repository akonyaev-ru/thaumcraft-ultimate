package thaumcraft.ultimate;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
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

public class HealFocusItem extends FocusItem {
    private static final AspectList COST = new AspectList()
        .add(Aspect.ORDER, 30)
        .add(Aspect.WATER, 20)
        .add(Aspect.EARTH, 15);

    public HealFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0x4ADE80;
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
        return "HEAL" + super.getSortingHelper(focus);
    }

    @Override
    public InteractionResult onFocusRightClick(ItemStack wand, Level level, Player player, @Nullable HitResult hit) {
        player.startUsingItem(player.getUsedItemHand());
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUsingFocusTick(ItemStack wand, Player player, int count) {
        if (!(player.level() instanceof ServerLevel serverLevel) || count % 10 != 0) {
            return;
        }

        // Heal friendly target in front of player if aimed at one, otherwise heal self
        LivingEntity patient = findFriendlyTarget(serverLevel, player);
        if (patient == null) {
            patient = player;
        }

        boolean needsHeal = patient.getHealth() < patient.getMaxHealth()
            || patient.hasEffect(MobEffects.POISON)
            || patient.hasEffect(MobEffects.WITHER)
            || patient.hasEffect(MobEffects.WEAKNESS)
            || patient.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)
            || (patient instanceof Player p && p.getFoodData().needsFood());

        if (!needsHeal) {
            return;
        }

        if (!player.getAbilities().instabuild) {
            if (!(wand.getItem() instanceof WandItem wandItem) || !wandItem.consumeAllVis(wand, player, COST, true, false)) {
                player.stopUsingItem();
                return;
            }
        }

        patient.heal(2.5F);
        patient.removeEffect(MobEffects.POISON);
        patient.removeEffect(MobEffects.WITHER);
        patient.removeEffect(MobEffects.WEAKNESS);
        patient.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        if (patient instanceof Player p && p.getFoodData().needsFood()) {
            p.getFoodData().eat(1, 0.5F);
        }

        serverLevel.sendParticles(ParticleTypes.HEART, patient.getX(), patient.getY() + patient.getBbHeight() + 0.2, patient.getZ(), 4, 0.35, 0.25, 0.35, 0.02);
        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, patient.getX(), patient.getY() + patient.getBbHeight() * 0.5, patient.getZ(), 8, 0.45, 0.45, 0.45, 0.02);
        serverLevel.playSound(null, patient.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.65F, 1.35F);
    }

    private static @Nullable LivingEntity findFriendlyTarget(ServerLevel level, Player player) {
        Vec3 start = player.getEyePosition();
        Vec3 end = start.add(player.getLookAngle().scale(6.0));
        AABB box = new AABB(start, end).inflate(0.75);
        List<LivingEntity> list = level.getEntitiesOfClass(LivingEntity.class, box, e -> e != player && e.isAlive() && !(e instanceof Enemy));
        for (LivingEntity e : list) {
            if (e.getBoundingBox().inflate(0.35).clip(start, end).isPresent()) {
                return e;
            }
        }
        return null;
    }
}
