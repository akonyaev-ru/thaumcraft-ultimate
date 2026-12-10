package thaumcraft.ultimate;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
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

public class ShockwaveFocusItem extends FocusItem {
    private static final AspectList COST = new AspectList()
        .add(Aspect.AIR, 100)
        .add(Aspect.ENTROPY, 60);

    public ShockwaveFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0xA855F7;
    }

    @Override
    public AspectList getVisCost(ItemStack focus) {
        return COST;
    }

    @Override
    public String getSortingHelper(ItemStack focus) {
        return "SHOCKWAVE" + super.getSortingHelper(focus);
    }

    @Override
    public InteractionResult onFocusRightClick(ItemStack wand, Level level, Player player, @Nullable HitResult hit) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        if (player.getCooldowns().isOnCooldown(wand.getItem())) {
            return InteractionResult.PASS;
        }
        if (!(wand.getItem() instanceof WandItem wandItem) || !wandItem.consumeAllVis(wand, player, COST, true, false)) {
            return InteractionResult.PASS;
        }
        Vec3 center = player.position().add(0.0, 1.0, 0.0);
        double radius = 7.0;
        for (int a = 0; a < 36; a++) {
            double rad = Math.toRadians(a * 10);
            double px = center.x + Math.cos(rad) * 3.5;
            double pz = center.z + Math.sin(rad) * 3.5;
            serverLevel.sendParticles(ParticleTypes.SONIC_BOOM, px, center.y, pz, 1, 0.0, 0.0, 0.0, 0.0);
        }
        AABB area = player.getBoundingBox().inflate(radius);
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive());
        for (LivingEntity target : targets) {
            Vec3 away = target.position().subtract(player.position());
            double len = Math.max(0.2, away.horizontalDistance());
            target.push((away.x / len) * 2.0, 0.65, (away.z / len) * 2.0);
            target.hurtMarked = true;
            target.hurt(serverLevel.damageSources().indirectMagic(player, player), 9.0F);
        }
        for (Projectile proj : serverLevel.getEntitiesOfClass(Projectile.class, area, p -> p.isAlive() && p.getOwner() != player)) {
            proj.discard();
        }
        serverLevel.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 0.75F, 1.2F);
        player.getCooldowns().addCooldown(wand.getItem(), 24);
        return InteractionResult.SUCCESS;
    }
}
