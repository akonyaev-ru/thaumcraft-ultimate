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
 * Pocket Plane Key (Ключ Карманного Измерения):
 * - RMB outside Pocket Plane: saves your exact return coordinates and opens your personal arcane sanctuary.
 * - RMB inside Pocket Plane: returns you directly to the exact spot you entered from.
 * - Shift+RMB inside Pocket Plane: sets your current position as the sanctuary's new arrival point.
 */
public class PocketPlaneKeyItem extends Item {
    public PocketPlaneKeyItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.pass(stack);
        }

        PocketPlaneData data = PocketPlaneData.get(serverLevel.getServer());
        boolean inPocket = serverLevel.dimension().equals(PocketPlaneData.DIMENSION);

        if (inPocket && player.isShiftKeyDown()) {
            BlockPos newHome = player.blockPosition();
            data.setCustomHome(player.getUUID(), newHome);
            serverLevel.playSound(null, newHome, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.4F);
            player.displayClientMessage(
                Component.translatable("tc.pocket_plane.home_set", newHome.getX(), newHome.getY(), newHome.getZ())
                    .withStyle(ChatFormatting.GOLD),
                true
            );
            player.getCooldowns().addCooldown(this, 20);
            return InteractionResultHolder.success(stack);
        }

        boolean ok = inPocket ? data.leavePocketPlane(serverPlayer) : data.enterPocketPlane(serverPlayer);
        if (ok) {
            player.getCooldowns().addCooldown(this, 40);
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.pocket_plane_key.tooltip").withStyle(ChatFormatting.AQUA));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
