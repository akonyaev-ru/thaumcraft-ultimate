package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import thaumcraft.item.gear.Repairable;
import thaumcraft.item.gear.TcMaterials;
import thaumcraft.item.tool.ToolKeys;
import thaumcraft.network.NodeZapPayload;
import thaumcraft.platform.ModNetwork;
import thaumcraft.platform.Registration;

public class AwakenedIchorSwordItem extends SwordItem implements Repairable {
    public AwakenedIchorSwordItem(Properties properties) {
        super(Registration.tier(TcMaterials.ICHOR_TOOL), properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide() && stack.isDamaged()) {
            stack.setDamageValue(0);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                int next = ToolKeys.getOrientation(stack) == 0 ? 1 : 0;
                ToolKeys.setOrientation(stack, next);
                level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5F, 1.2F + next * 0.2F);
                player.displayClientMessage(
                    Component.translatable("tooltip.thaumcraft.ichor_sword.mode." + next).withStyle(ChatFormatting.GOLD),
                    true
                );
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return super.use(level, player, hand);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.level() instanceof ServerLevel serverLevel && attacker instanceof Player player) {
            int mode = ToolKeys.getOrientation(stack);
            if (mode == 0) {
                target.igniteForSeconds(4.0F);
                player.heal(1.5F);
            } else {
                AABB area = target.getBoundingBox().inflate(3.5);
                for (LivingEntity other : serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e != target && e != player && e instanceof Enemy)) {
                    other.hurt(serverLevel.damageSources().playerAttack(player), 9.0F);
                    other.knockback(0.6, player.getX() - other.getX(), player.getZ() - other.getZ());
                    NodeZapPayload zap = new NodeZapPayload(
                        (float) target.getX(), (float) (target.getY() + 1.0), (float) target.getZ(),
                        (float) other.getX(), (float) (other.getY() + 1.0), (float) other.getZ()
                    );
                    ModNetwork.sendToNear(serverLevel, null, target.getX(), target.getY(), target.getZ(), 24.0, zap);
                }
            }
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int mode = ToolKeys.getOrientation(stack) == 0 ? 0 : 1;
        tooltip.add(Component.translatable("tooltip.thaumcraft.ichor_sword.mode." + mode).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.thaumcraft.ichor_tool.switch").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
