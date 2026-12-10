package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class VoidPuttyItem extends Item {
    public VoidPuttyItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack putty = player.getItemInHand(hand);
        InteractionHand otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack target = player.getItemInHand(otherHand);
        if (!canRepairStack(target)) {
            target = findDamagedInInventory(player);
        }
        if (!canRepairStack(target)) {
            if (!level.isClientSide()) {
                player.displayClientMessage(Component.translatable("tc.void_putty.none").withStyle(ChatFormatting.YELLOW), true);
            }
            return InteractionResultHolder.pass(putty);
        }
        if (level instanceof ServerLevel serverLevel) {
            target.setDamageValue(0);
            if (!player.getAbilities().instabuild) {
                putty.shrink(1);
            }
            serverLevel.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1.0, player.getZ(), 18, 0.4, 0.5, 0.4, 0.12);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.65F, 1.35F);
            player.displayClientMessage(
                Component.translatable("tc.void_putty.repaired", target.getHoverName()).withStyle(ChatFormatting.LIGHT_PURPLE),
                true
            );
        }
        return InteractionResultHolder.sidedSuccess(putty, level.isClientSide());
    }

    private static boolean canRepairStack(ItemStack stack) {
        return !stack.isEmpty() && stack.isDamageableItem() && stack.isDamaged();
    }

    private static ItemStack findDamagedInInventory(Player player) {
        for (ItemStack armor : player.getArmorSlots()) {
            if (canRepairStack(armor)) {
                return armor;
            }
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack s = player.getInventory().getItem(i);
            if (canRepairStack(s)) {
                return s;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.void_putty.tooltip").withStyle(ChatFormatting.LIGHT_PURPLE));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
