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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.focus.FocusItem;

public class DarkMatterFocusItem extends FocusItem {
    private static final AspectList COST = new AspectList()
        .add(Aspect.ENTROPY, 120)
        .add(Aspect.FIRE, 60);

    public DarkMatterFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0x581C87;
    }

    @Override
    public AspectList getVisCost(ItemStack focus) {
        return COST;
    }

    @Override
    public String getSortingHelper(ItemStack focus) {
        return "DARKMATTER" + super.getSortingHelper(focus);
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
        Vec3 start = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 end = start.add(look.scale(24.0));
        BlockHitResult blockHit = serverLevel.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 impact = blockHit.getType() != HitResult.Type.MISS ? blockHit.getLocation() : end;

        // Check living entity hit along ray
        AABB rayBox = new AABB(start, impact).inflate(0.9);
        double bestDist = impact.distanceToSqr(start);
        for (LivingEntity e : serverLevel.getEntitiesOfClass(LivingEntity.class, rayBox, t -> t != player && t.isAlive())) {
            var opt = e.getBoundingBox().inflate(0.5).clip(start, impact);
            if (opt.isPresent() && opt.get().distanceToSqr(start) < bestDist) {
                bestDist = opt.get().distanceToSqr(start);
                impact = opt.get();
            }
        }

        // Dark matter trail + implosion burst
        double dist = Math.max(1.0, start.distanceTo(impact));
        int steps = (int) Math.min(28, dist * 1.4);
        for (int i = 1; i <= steps; i++) {
            Vec3 p = start.lerp(impact, i / (double) steps);
            serverLevel.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 2, 0.08, 0.08, 0.08, 0.01);
            serverLevel.sendParticles(ParticleTypes.PORTAL, p.x, p.y, p.z, 2, 0.1, 0.1, 0.1, 0.02);
        }
        serverLevel.sendParticles(ParticleTypes.EXPLOSION, impact.x, impact.y, impact.z, 2, 0.25, 0.25, 0.25, 0.0);
        serverLevel.sendParticles(ParticleTypes.WITCH, impact.x, impact.y, impact.z, 28, 1.2, 1.2, 1.2, 0.08);

        List<LivingEntity> victims = serverLevel.getEntitiesOfClass(
            LivingEntity.class,
            new AABB(impact, impact).inflate(3.5),
            e -> e != player && e.isAlive()
        );
        for (LivingEntity victim : victims) {
            victim.hurt(serverLevel.damageSources().indirectMagic(player, player), 12.0F);
            victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 120, 1));
        }
        serverLevel.playSound(null, impact.x, impact.y, impact.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.85F, 0.65F);
        player.getCooldowns().addCooldown(wand.getItem(), 16);
        return InteractionResult.SUCCESS;
    }
}
