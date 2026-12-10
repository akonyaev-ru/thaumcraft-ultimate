package thaumcraft.ultimate;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.focus.FocusItem;

public class DeflectFocusItem extends FocusItem {
    private static final AspectList COST = new AspectList()
        .add(Aspect.AIR, 15)
        .add(Aspect.ORDER, 15);

    public DeflectFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0x38BDF8;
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
        return "DEFLECT" + super.getSortingHelper(focus);
    }

    @Override
    public InteractionResult onFocusRightClick(ItemStack wand, Level level, Player player, @Nullable HitResult hit) {
        player.startUsingItem(player.getUsedItemHand());
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUsingFocusTick(ItemStack wand, Player player, int count) {
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (count % 5 == 0 && !player.getAbilities().instabuild) {
            if (!(wand.getItem() instanceof WandItem wandItem) || !wandItem.consumeAllVis(wand, player, COST, true, false)) {
                player.stopUsingItem();
                return;
            }
        }

        Vec3 center = player.position().add(0.0, player.getBbHeight() * 0.5, 0.0);
        AABB dome = new AABB(center.x - 4.5, center.y - 3.5, center.z - 4.5, center.x + 4.5, center.y + 3.5, center.z + 4.5);

        // 1. Reflect incoming projectiles back at full speed
        List<Projectile> projectiles = serverLevel.getEntitiesOfClass(Projectile.class, dome, p -> p.isAlive() && p.getOwner() != player);
        for (Projectile proj : projectiles) {
            Vec3 away = proj.position().subtract(center);
            Vec3 dir = away.lengthSqr() > 0.01 ? away.normalize() : player.getLookAngle().normalize();
            double speed = Math.max(1.2, proj.getDeltaMovement().length() * 1.35);
            proj.setDeltaMovement(dir.scale(speed));
            proj.setOwner(player);
            proj.hurtMarked = true;
            serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, proj.getX(), proj.getY(), proj.getZ(), 8, 0.15, 0.15, 0.15, 0.08);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.7F, 1.35F);
        }

        // 2. Push hostile mobs back away from the barrier
        AABB closeDome = new AABB(center.x - 3.2, center.y - 2.5, center.z - 3.2, center.x + 3.2, center.y + 2.5, center.z + 3.2);
        List<LivingEntity> hostiles = serverLevel.getEntitiesOfClass(LivingEntity.class, closeDome, e -> e instanceof Enemy && e.isAlive());
        for (LivingEntity mob : hostiles) {
            Vec3 away = mob.position().subtract(player.position());
            Vec3 push = away.lengthSqr() > 0.01 ? away.normalize().scale(0.65) : player.getLookAngle().normalize().scale(0.65);
            mob.setDeltaMovement(push.x, Math.max(0.2, mob.getDeltaMovement().y), push.z);
            mob.hurtMarked = true;
        }

        // 3. Visual shield ring around the player
        if (count % 3 == 0) {
            for (int i = 0; i < 8; i++) {
                double angle = (i / 8.0) * Math.PI * 2.0 + (count * 0.15);
                double px = center.x + Math.cos(angle) * 2.2;
                double pz = center.z + Math.sin(angle) * 2.2;
                serverLevel.sendParticles(ParticleTypes.END_ROD, px, center.y, pz, 1, 0.0, 0.15, 0.0, 0.01);
            }
        }
    }
}
