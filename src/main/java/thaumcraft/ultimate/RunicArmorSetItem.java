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
 * Thaumic Dyes / Ancient Runic Armor Sets:
 * 1. RUNIC_GUARDIAN: +6 Runic Shield per piece (+24 total), 2x faster shield recharge, Resistance I & passive shield regen on full set.
 * 2. CRIMSON_PALADIN: +2 Runic Shield per piece, Fire Resistance (2+ pcs), Strength I (4 pcs), melee lifesteal (4% per piece = 16% full set).
 * 3. ARCHMAGE: -35% total Vis discount (9/10/9/7%), built-in Goggles of Revealing in Hood, soft landing + gentle wand Vis regen on full set.
 */
public class RunicArmorSetItem extends ArmorItem implements Repairable, RunicArmor, Goggles, Revealer, VisDiscountGear {
    public enum SetKind {
        RUNIC_GUARDIAN("runic_guardian", ChatFormatting.AQUA),
        CRIMSON_PALADIN("crimson_paladin", ChatFormatting.RED),
        ARCHMAGE("archmage", ChatFormatting.LIGHT_PURPLE);

        private final String key;
        private final ChatFormatting color;

        SetKind(String key, ChatFormatting color) {
            this.key = key;
            this.color = color;
        }

        public String key() {
            return key;
        }

        public ChatFormatting color() {
            return color;
        }
    }

    private final SetKind setKind;
    private final ArmorSlot armorSlot;
    private final int runicCharge;
    private final int visDiscount;

    public RunicArmorSetItem(
        SetKind setKind,
        TcArmorMaterial material,
        ArmorSlot slot,
        int runicCharge,
        int visDiscount,
        Properties properties
    ) {
        super(Registration.armorMaterial(material), Registration.armorType(slot), properties);
        this.setKind = setKind;
        this.armorSlot = slot;
        this.runicCharge = runicCharge;
        this.visDiscount = visDiscount;
    }

    public SetKind setKind() {
        return setKind;
    }

    public ArmorSlot armorSlot() {
        return armorSlot;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide() && entity.tickCount % 40 == 0 && stack.isDamaged()) {
            stack.setDamageValue(Math.max(0, stack.getDamageValue() - 1));
        }
    }

    @Override
    public int getRunicCharge(ItemStack stack) {
        return runicCharge;
    }

    @Override
    public int getVisDiscount(ItemStack stack, Player player, Aspect aspect) {
        return visDiscount;
    }

    @Override
    public boolean showNodes(ItemStack stack, LivingEntity entity) {
        return setKind == SetKind.ARCHMAGE && armorSlot == ArmorSlot.HELMET;
    }

    @Override
    public boolean showIngamePopups(ItemStack stack, LivingEntity entity) {
        return setKind == SetKind.ARCHMAGE && armorSlot == ArmorSlot.HELMET;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (visDiscount > 0) {
            tooltip.add(Component.translatable("tc.visdiscount").append(": " + visDiscount + "%").withStyle(ChatFormatting.DARK_PURPLE));
        }
        tooltip.add(Component.translatable("tc.armor_set." + setKind.key() + ".bonus").withStyle(setKind.color()));
        if (setKind == SetKind.ARCHMAGE && armorSlot == ArmorSlot.HELMET) {
            tooltip.add(Component.translatable("tc.armor_set.archmage.goggles").withStyle(ChatFormatting.GOLD));
        }
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
