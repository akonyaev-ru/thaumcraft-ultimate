package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Portal Grimoire (Гримуар Порталов):
 * Connects directly to the world's entire Astral Waystone network.
 * - Shift+RMB: cycles through all discovered Astral Waystones (name, dimension, coordinates).
 * - RMB: opens an astral rift and teleports directly to the selected Waystone from any dimension!
 */
public class PortalGrimoireItem extends Item {
    public PortalGrimoireItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        AstralWaystoneData data = AstralWaystoneData.get(serverLevel.getServer());
        List<AstralWaystoneData.Entry> all = data.entries();
        if (all.isEmpty()) {
            player.displayClientMessage(Component.translatable("tc.portal_grimoire.empty").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResultHolder.consume(stack);
        }

        int idx = Math.floorMod(UltimateKeys.GRIMOIRE_INDEX.getOrDefault(stack, 0), all.size());
        if (player.isShiftKeyDown()) {
            int nextIdx = (idx + 1) % all.size();
            UltimateKeys.GRIMOIRE_INDEX.set(stack, nextIdx);
            AstralWaystoneData.Entry dest = all.get(nextIdx);
            BlockPos dp = dest.pos().pos();
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.85F, 1.2F);
            player.displayClientMessage(
                Component.translatable(
                    "tc.portal_grimoire.selected",
                    nextIdx + 1,
                    all.size(),
                    dest.name(),
                    AstralWaystoneData.formatDimension(dest.pos().dimension()),
                    dp.getX(), dp.getY(), dp.getZ()
                ).withStyle(ChatFormatting.LIGHT_PURPLE),
                true
            );
            return InteractionResultHolder.success(stack);
        }

        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.pass(stack);
        }

        AstralWaystoneData.Entry dest = all.get(idx);
        if (AstralWaystoneData.teleportTo(serverPlayer, dest)) {
            boolean nearBeacon = AuraBeaconBlockEntity.isNearActiveBeacon(serverLevel, player.blockPosition());
            player.getCooldowns().addCooldown(this, nearBeacon ? 40 : 100);
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.portal_grimoire.tooltip").withStyle(ChatFormatting.LIGHT_PURPLE));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
