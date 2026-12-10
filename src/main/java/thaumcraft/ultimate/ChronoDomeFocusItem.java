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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.focus.FocusItem;

/**
 * Focus: Temporal Dome (Набалдашник «Временной Купол»).
 * Creates a 7-block shimmering Chrono Dome for 10 seconds: slows hostile mobs and enemy
 * projectiles inside while accelerating furnaces, Infusion Matrix, Aura Nodes, and crops by 4x.
 */
public class ChronoDomeFocusItem extends FocusItem {
    private static final AspectList COST = new AspectList()
        .add(Aspect.ORDER, 80)
        .add(Aspect.AIR, 60)
        .add(Aspect.ENTROPY, 40);

    public ChronoDomeFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0x4DE8E0;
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
        return "CHRONODOME" + super.getSortingHelper(focus);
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

        BlockPos center = hit instanceof BlockHitResult bhr ? bhr.getBlockPos() : player.blockPosition();
        ChronoDomeManager.spawnDome(serverLevel, center, player.getUUID());
        serverLevel.playSound(null, center, SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.9F, 1.45F);
        serverLevel.sendParticles(ParticleTypes.END_ROD, center.getX() + 0.5, center.getY() + 1.0, center.getZ() + 0.5, 28, 2.5, 1.2, 2.5, 0.04);
        player.displayClientMessage(
            Component.translatable("tc.focus_chrono_dome.deployed", ChronoDomeManager.RADIUS, ChronoDomeManager.DURATION_TICKS / 20)
                .withStyle(ChatFormatting.AQUA),
            true
        );
        player.getCooldowns().addCooldown(wand.getItem(), 60);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.focus_chrono_dome.tooltip").withStyle(ChatFormatting.AQUA));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
