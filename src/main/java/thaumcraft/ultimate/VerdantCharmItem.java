package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * Thaumcraft 6 Verdant Charm (Амулет Зелени):
 * Passively heals the wearer, restores hunger, and purges Poison/Wither/Hunger/Nausea
 * while carried in Curios or inventory.
 */
public class VerdantCharmItem extends Item {
    public VerdantCharmItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.thaumcraft.verdant_charm.1").withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.translatable("tooltip.thaumcraft.verdant_charm.2").withStyle(ChatFormatting.GRAY));
    }
}
