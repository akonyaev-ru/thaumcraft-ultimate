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

public class WitchingCloakItem extends Item {
    public enum Kind {
        RAVEN,
        WOLF,
        STORAGE
    }

    private static final int STORAGE_SIZE = 27;
    private final Kind kind;

    public WitchingCloakItem(Kind kind, Properties properties) {
        super(properties.stacksTo(1));
        this.kind = kind;
    }

    public Kind getKind() {
        return kind;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack cloak = player.getItemInHand(hand);
        if (kind == Kind.STORAGE) {
            if (!level.isClientSide()) {
                SimpleContainer container = new SimpleContainer(STORAGE_SIZE) {
                    @Override
                    public boolean canPlaceItem(int slot, ItemStack stack) {
                        return !(stack.getItem() instanceof WitchingCloakItem)
                            && !(stack.getItem() instanceof IchorPouchItem)
                            && !(stack.getItem() instanceof HungryBagItem);
                    }

                    @Override
                    public void setChanged() {
                        super.setChanged();
                        List<ItemStack> out = new ArrayList<>(STORAGE_SIZE);
                        for (int i = 0; i < STORAGE_SIZE; i++) {
                            out.add(getItem(i).copy());
                        }
                        UltimateKeys.POUCH_ITEMS.set(cloak, List.copyOf(out));
                    }

                    @Override
                    public void stopOpen(Player user) {
                        super.stopOpen(user);
                        setChanged();
                    }
                };
                List<ItemStack> saved = UltimateKeys.POUCH_ITEMS.get(cloak);
                if (saved != null) {
                    for (int i = 0; i < Math.min(STORAGE_SIZE, saved.size()); i++) {
                        container.setItem(i, saved.get(i).copy());
                    }
                }
                player.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> ChestMenu.threeRows(id, inv, container),
                    cloak.getHoverName()
                ));
            }
            return InteractionResultHolder.sidedSuccess(cloak, level.isClientSide());
        }
        return super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String key = switch (kind) {
            case RAVEN -> "tc.cloak_raven.tooltip";
            case WOLF -> "tc.cloak_wolf.tooltip";
            case STORAGE -> "tc.cloak_storage.tooltip";
        };
        tooltip.add(Component.translatable(key).withStyle(ChatFormatting.AQUA));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
