package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import thaumcraft.aspect.Aspect;
import thaumcraft.item.gear.Goggles;
import thaumcraft.item.gear.Repairable;
import thaumcraft.item.gear.RunicArmor;
import thaumcraft.node.Revealer;
import thaumcraft.platform.ArmorSlot;
import thaumcraft.platform.Registration;
import thaumcraft.platform.TcArmorMaterial;
import thaumcraft.wand.VisDiscountGear;

public class ShadowFortressArmorItem extends ArmorItem implements Repairable, RunicArmor, Goggles, Revealer, VisDiscountGear {
    private final ArmorSlot armorSlot;
    private final int visDiscount;

    public ShadowFortressArmorItem(TcArmorMaterial material, ArmorSlot slot, int visDiscount, Properties properties) {
        super(Registration.armorMaterial(material), Registration.armorType(slot), properties);
        this.armorSlot = slot;
        this.visDiscount = visDiscount;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide() && entity.tickCount % 30 == 0 && stack.isDamaged()) {
            stack.setDamageValue(Math.max(0, stack.getDamageValue() - 1));
        }
    }

    @Override
    public int getRunicCharge(ItemStack stack) {
        return 3;
    }

    @Override
    public int getVisDiscount(ItemStack stack, Player player, Aspect aspect) {
        return visDiscount;
    }

    @Override
    public boolean showNodes(ItemStack stack, LivingEntity entity) {
        return armorSlot == ArmorSlot.HELMET;
    }

    @Override
    public boolean showIngamePopups(ItemStack stack, LivingEntity entity) {
        return armorSlot == ArmorSlot.HELMET;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.visdiscount").append(": " + visDiscount + "%").withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.translatable("tc.shadow_armor." + armorSlot.name().toLowerCase()).withStyle(ChatFormatting.LIGHT_PURPLE));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
