package thaumcraft.ultimate;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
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

public class IchorPouchItem extends Item {
    private static final int SIZE = 54;

    public IchorPouchItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack pouch = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            SimpleContainer container = new SimpleContainer(SIZE) {
                @Override
                public boolean canPlaceItem(int slot, ItemStack stack) {
                    return !(stack.getItem() instanceof IchorPouchItem);
                }

                @Override
                public void setChanged() {
                    super.setChanged();
                    List<ItemStack> out = new ArrayList<>(SIZE);
                    for (int i = 0; i < SIZE; i++) {
                        out.add(getItem(i).copy());
                    }
                    UltimateKeys.POUCH_ITEMS.set(pouch, List.copyOf(out));
                }

                @Override
                public void stopOpen(Player user) {
                    super.stopOpen(user);
                    setChanged();
                }
            };
            List<ItemStack> saved = UltimateKeys.POUCH_ITEMS.get(pouch);
            if (saved != null) {
                for (int i = 0; i < Math.min(SIZE, saved.size()); i++) {
                    container.setItem(i, saved.get(i).copy());
                }
            }
            player.openMenu(new SimpleMenuProvider(
                (containerId, inv, p) -> ChestMenu.sixRows(containerId, inv, container),
                pouch.getHoverName()
            ));
        }
        return InteractionResultHolder.sidedSuccess(pouch, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        List<ItemStack> saved = UltimateKeys.POUCH_ITEMS.get(stack);
        int used = 0;
        if (saved != null) {
            for (ItemStack s : saved) {
                if (!s.isEmpty()) {
                    used++;
                }
            }
        }
        tooltip.add(Component.translatable("tooltip.thaumcraft.ichor_pouch", used, SIZE).withStyle(ChatFormatting.GOLD));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
