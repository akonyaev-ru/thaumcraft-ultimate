package thaumcraft.ultimate;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import javax.annotation.Nullable;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.registry.ModItems;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.focus.FocusItem;

public class CelestialRecallFocusItem extends FocusItem {
    private static final AspectList COST = new AspectList()
        .add(Aspect.AIR, 1000)
        .add(Aspect.ORDER, 1000)
        .add(Aspect.WATER, 1000);

    public CelestialRecallFocusItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getFocusColor(ItemStack focus) {
        return 0x55EEFF;
    }

    @Override
    public AspectList getVisCost(ItemStack focus) {
        return COST;
    }

    @Override
    public int getActivationCooldown(ItemStack focus) {
        return 2000;
    }

    @Override
    public String getSortingHelper(ItemStack focus) {
        return "CELESTIALRECALL" + super.getSortingHelper(focus);
    }

    @Override
    public InteractionResult onFocusRightClick(ItemStack wand, Level level, Player player, @Nullable HitResult hit) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack pearl = ItemStack.EMPTY;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack candidate = player.getInventory().getItem(i);
            if (candidate.is(ModItems.SKY_PEARL.get()) && UltimateKeys.SKY_PEARL_TARGET.has(candidate)) {
                pearl = candidate;
                break;
            }
        }
        if (pearl.isEmpty()) {
            player.displayClientMessage(Component.translatable("tc.celestial_recall.no_pearl").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResult.FAIL;
        }
        if (!player.getAbilities().instabuild && (!(wand.getItem() instanceof WandItem wandItem) || !wandItem.consumeAllVis(wand, player, COST, true, false))) {
            return InteractionResult.FAIL;
        }
        return SkyPearlItem.teleportToBound(serverPlayer, pearl) ? InteractionResult.CONSUME : InteractionResult.FAIL;
    }
}
