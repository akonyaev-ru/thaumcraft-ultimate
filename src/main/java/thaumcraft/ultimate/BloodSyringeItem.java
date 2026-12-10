package thaumcraft.ultimate;

import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import thaumcraft.entity.boss.ThaumcraftBoss;

public class BloodSyringeItem extends Item {
    public BloodSyringeItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target instanceof Player || target instanceof ThaumcraftBoss || target.getMaxHealth() > 150.0F) {
            if (!player.level().isClientSide()) {
                player.displayClientMessage(Component.translatable("tc.blood_syringe.invalid").withStyle(ChatFormatting.RED), true);
            }
            return InteractionResult.sidedSuccess(player.level().isClientSide());
        }
        if (!player.level().isClientSide()) {
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).toString();
            UltimateKeys.SYRINGE_ENTITY.set(stack, id);
            target.hurt(player.damageSources().playerAttack(player), 1.0F);
            player.level().playSound(null, target.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 0.8F, 1.2F);
            player.displayClientMessage(
                Component.translatable("tc.blood_syringe.sampled", target.getType().getDescription()).withStyle(ChatFormatting.RED),
                true
            );
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String id = UltimateKeys.SYRINGE_ENTITY.get(stack);
        if (id != null && !id.isEmpty()) {
            Optional<EntityType<?>> opt = EntityType.byString(id);
            Component name = opt.map(EntityType::getDescription).orElse(Component.literal(id));
            tooltip.add(Component.translatable("tc.blood_syringe.tooltip_filled", name).withStyle(ChatFormatting.RED));
        } else {
            tooltip.add(Component.translatable("tc.blood_syringe.tooltip_empty").withStyle(ChatFormatting.GRAY));
        }
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
