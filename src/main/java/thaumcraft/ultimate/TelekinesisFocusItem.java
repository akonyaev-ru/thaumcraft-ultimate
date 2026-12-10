package thaumcraft.ultimate;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import thaumcraft.Thaumcraft;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.registry.ModSounds;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.focus.FocusItem;

public class TelekinesisFocusItem extends FocusItem {
    private static final AspectList COST = new AspectList()
        .add(Aspect.AIR, 10)
        .add(Aspect.ORDER, 10)
        .add(Aspect.ENTROPY, 5);
    private static final ResourceLocation ORNAMENT = Thaumcraft.id("textures/item/focus_telekinesis_orn.png");

    public TelekinesisFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0xA855F7;
    }

    @Override
    public ResourceLocation getOrnamentTexture(ItemStack focus) {
        return ORNAMENT;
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
        return "TELEKINESIS" + super.getSortingHelper(focus);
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
        if (count % 4 == 0 && !player.getAbilities().instabuild) {
            if (!(wand.getItem() instanceof WandItem wandItem) || !wandItem.consumeAllVis(wand, player, COST, true, false)) {
                player.stopUsingItem();
                return;
            }
        }

        Vec3 look = player.getLookAngle().normalize();
        Vec3 anchor = player.getEyePosition().add(look.scale(6.0));
        AABB box = new AABB(anchor.x - 4.5, anchor.y - 4.5, anchor.z - 4.5, anchor.x + 4.5, anchor.y + 4.5, anchor.z + 4.5);
        List<Entity> targets = serverLevel.getEntities(player, box, e -> (e instanceof LivingEntity || e instanceof ItemEntity) && e.isAlive());

        boolean push = player.isShiftKeyDown();
        for (Entity entity : targets) {
            if (push) {
                Vec3 away = entity.position().subtract(player.getEyePosition());
                Vec3 pushVec = away.lengthSqr() > 0.01 ? away.normalize().scale(1.15) : look.scale(1.15);
                entity.setDeltaMovement(pushVec.x, Math.max(0.25, pushVec.y + 0.15), pushVec.z);
            } else {
                Vec3 pull = anchor.subtract(entity.position().add(0.0, entity.getBbHeight() * 0.5, 0.0));
                double dist = pull.length();
                double speed = Math.min(0.65, dist * 0.25);
                Vec3 vel = dist > 0.05 ? pull.normalize().scale(speed) : Vec3.ZERO;
                entity.setDeltaMovement(vel);
                entity.resetFallDistance();
            }
            entity.hurtMarked = true;
        }

        if (count % 3 == 0) {
            serverLevel.sendParticles(
                push ? ParticleTypes.CLOUD : ParticleTypes.WITCH,
                anchor.x, anchor.y, anchor.z,
                6, 0.6, 0.6, 0.6, 0.04
            );
        }
        if (count % 12 == 0) {
            serverLevel.playSound(null, player.blockPosition(), ModSounds.WIND.get(), SoundSource.PLAYERS, 0.35F, push ? 1.35F : 0.9F);
        }
    }
}
