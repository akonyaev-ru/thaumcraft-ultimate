package thaumcraft.ultimate;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import thaumcraft.item.tool.ToolKeys;

public class HungryBagItem extends Item {
    private static final int SIZE = 27;

    public HungryBagItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static boolean isMagnetActive(ItemStack stack) {
        return ToolKeys.getOrientation(stack) == 0;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack bag = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                int next = isMagnetActive(bag) ? 1 : 0;
                ToolKeys.setOrientation(bag, next);
                level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5F, next == 0 ? 1.3F : 0.85F);
                player.displayClientMessage(
                    Component.translatable(next == 0 ? "tc.hungry_bag.magnet_on" : "tc.hungry_bag.magnet_off").withStyle(ChatFormatting.GOLD),
                    true
                );
            }
            return InteractionResultHolder.sidedSuccess(bag, level.isClientSide());
        }

        if (!level.isClientSide()) {
            SimpleContainer container = new SimpleContainer(SIZE) {
                @Override
                public boolean canPlaceItem(int slot, ItemStack stack) {
                    return !(stack.getItem() instanceof HungryBagItem)
                        && !(stack.getItem() instanceof WitchingCloakItem)
                        && !(stack.getItem() instanceof IchorPouchItem);
                }

                @Override
                public void setChanged() {
                    super.setChanged();
                    List<ItemStack> out = new ArrayList<>(SIZE);
                    for (int i = 0; i < SIZE; i++) {
                        out.add(getItem(i).copy());
                    }
                    UltimateKeys.POUCH_ITEMS.set(bag, List.copyOf(out));
                }

                @Override
                public void stopOpen(Player user) {
                    super.stopOpen(user);
                    setChanged();
                }
            };
            List<ItemStack> saved = UltimateKeys.POUCH_ITEMS.get(bag);
            if (saved != null) {
                for (int i = 0; i < Math.min(SIZE, saved.size()); i++) {
                    container.setItem(i, saved.get(i).copy());
                }
            }
            player.openMenu(new SimpleMenuProvider(
                (id, inv, p) -> ChestMenu.threeRows(id, inv, container),
                bag.getHoverName()
            ));
        }
        return InteractionResultHolder.sidedSuccess(bag, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(isMagnetActive(stack) ? "tc.hungry_bag.magnet_on" : "tc.hungry_bag.magnet_off").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tc.hungry_bag.tooltip").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
