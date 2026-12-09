package thaumcraft.ultimate;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import javax.annotation.Nullable;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.wand.Wands;
import thaumcraft.wand.focus.FocusItem;

public class XpDrainFocusItem extends FocusItem {
    private static final AspectList EMPTY_COST = new AspectList();

    public XpDrainFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0x55FF55;
    }

    @Override
    public AspectList getVisCost(ItemStack focus) {
        return EMPTY_COST;
    }

    @Override
    public boolean isVisCostPerTick(ItemStack focus) {
        return true;
    }

    @Override
    public String getSortingHelper(ItemStack focus) {
        return "XPDRAIN" + super.getSortingHelper(focus);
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
        // Pull nearby XP orbs toward the player
        AABB area = player.getBoundingBox().inflate(10.0);
        for (ExperienceOrb orb : serverLevel.getEntitiesOfClass(ExperienceOrb.class, area)) {
            orb.setDeltaMovement(
                (player.getX() - orb.getX()) * 0.18,
                (player.getY() + 0.8 - orb.getY()) * 0.18,
                (player.getZ() - orb.getZ()) * 0.18
            );
        }

        // Every 6 ticks convert 15 XP into +5 vis of every primal aspect (500 centivis)
        if (count % 6 == 0 && player.totalExperience >= 15) {
            boolean needed = false;
            int maxVis = Wands.getMaxVis(wand);
            for (Aspect primal : Aspect.getPrimalAspects()) {
                if (Wands.getVis(wand, primal) < maxVis) {
                    needed = true;
                    break;
                }
            }
            if (!needed) {
                return;
            }
            player.giveExperiencePoints(-15);
            for (Aspect primal : Aspect.getPrimalAspects()) {
                Wands.addVis(wand, primal, 500, true);
            }
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.3F, 1.3F);
        }
    }
}
