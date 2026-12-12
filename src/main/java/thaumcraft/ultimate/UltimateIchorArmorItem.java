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

/**
 * Astral Sovereign Ultimate Ichor Armor (3D):
 * Fusion of KAMI Ichor Armor and ProjectE Gem Armor.
 * - Unbreakable, +6 Runic Shield per piece (+24 total), -30% Vis discount (8/8/7/7%).
 * - Built-in Goggles of Revealing in helmet.
 * - 23% damage absorption per piece (92% full set), auto-heal, flight, projectile reflection,
 *   fire/lava/fall/poison/wither/warp immunity, passive wand Vis recharge across inventory.
 */
public class UltimateIchorArmorItem extends ArmorItem implements Repairable, RunicArmor, Goggles, Revealer, VisDiscountGear {
    private final ArmorSlot armorSlot;
    private final int visDiscount;

    public UltimateIchorArmorItem(TcArmorMaterial material, ArmorSlot slot, int visDiscount, Properties properties) {
        super(Registration.armorMaterial(material), Registration.armorType(slot), properties);
        this.armorSlot = slot;
        this.visDiscount = visDiscount;
    }

    public ArmorSlot armorSlot() {
        return armorSlot;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide() && stack.isDamaged()) {
            stack.setDamageValue(0);
        }
    }

    @Override
    public int getRunicCharge(ItemStack stack) {
        return 6;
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
        tooltip.add(Component.translatable("tooltip.thaumcraft.ultimate_ichor_armor.absorption").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.thaumcraft.ultimate_ichor_armor." + armorSlot.name().toLowerCase()).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.thaumcraft.ultimate_ichor_armor.set_bonus").withStyle(ChatFormatting.LIGHT_PURPLE));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
