package thaumcraft.ultimate;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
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
 * Twilight Forest x Thaumcraft Focus: Hydra Flame (Набалдашник: Пламя Гидры).
 * - RMB: Unleashes a triple-headed Hydra flame cone (14 blocks, 14.0 fire-magic damage + 8s burn).
 * - Shift+RMB: Launches a Hydra Mortar blast at aim point (up to 28 blocks, 4.5-block radius, 18.0 damage, no griefing).
 */
public class HydraFlameFocusItem extends FocusItem {
    private static final AspectList COST = new AspectList()
        .add(Aspect.FIRE, 45)
        .add(Aspect.ENTROPY, 20);

    public HydraFlameFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0xFF4510;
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
        return "HYDRAFLAME" + super.getSortingHelper(focus);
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
        Vec3 forward = player.getLookAngle();

        if (player.isShiftKeyDown()) {
            // Hydra Mortar explosion at aim point
            Vec3 end = eye.add(forward.scale(28.0));
            HitResult bHit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            Vec3 pos = bHit.getType() != HitResult.Type.MISS ? bHit.getLocation() : end;
            serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, pos.x, pos.y + 0.3, pos.z, 1, 0, 0, 0, 0);
            serverLevel.sendParticles(ParticleTypes.FLAME, pos.x, pos.y + 0.4, pos.z, 45, 2.2, 0.9, 2.2, 0.08);
            serverLevel.sendParticles(ParticleTypes.LAVA, pos.x, pos.y + 0.4, pos.z, 18, 1.5, 0.8, 1.5, 0.06);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.9F, 0.7F);
            serverLevel.playSound(null, net.minecraft.core.BlockPos.containing(pos), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.85F, 0.9F);
            AABB area = new AABB(pos.x - 4.5, pos.y - 2.5, pos.z - 4.5, pos.x + 4.5, pos.y + 3.0, pos.z + 4.5);
            for (LivingEntity mob : serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e.isAlive())) {
                mob.igniteForSeconds(10);
                mob.hurt(serverLevel.damageSources().indirectMagic(player, player), 18.0F);
            }
            player.getCooldowns().addCooldown(wand.getItem(), 24);
        } else {
            // Triple-headed Hydra Flame cone
            for (double angleDeg : new double[]{-14.0, 0.0, 14.0}) {
                Vec3 dir = forward.yRot((float) Math.toRadians(angleDeg));
                for (int step = 1; step <= 14; step++) {
                    Vec3 p = eye.add(dir.scale(step)).add(0.0, -0.2, 0.0);
                    serverLevel.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 2, 0.2, 0.2, 0.2, 0.03);
                    if (step % 3 == 0) {
                        serverLevel.sendParticles(ParticleTypes.LAVA, p.x, p.y, p.z, 1, 0.15, 0.15, 0.15, 0.02);
                    }
                    AABB slice = new AABB(p.x - 1.3, p.y - 1.3, p.z - 1.3, p.x + 1.3, p.y + 1.3, p.z + 1.3);
                    for (LivingEntity mob : serverLevel.getEntitiesOfClass(LivingEntity.class, slice, e -> e != player && e.isAlive())) {
                        mob.igniteForSeconds(8);
                        mob.hurt(serverLevel.damageSources().indirectMagic(player, player), 14.0F);
                    }
                }
            }
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_SHOOT, SoundSource.PLAYERS, 0.75F, 1.15F);
            player.getCooldowns().addCooldown(wand.getItem(), 12);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.focus_hydra_flame.tooltip").withStyle(ChatFormatting.GOLD));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
