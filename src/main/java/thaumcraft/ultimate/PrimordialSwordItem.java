package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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

public class PrimordialSwordItem extends SwordItem implements Repairable {
    private static final int MODES = 6;

    public PrimordialSwordItem(Properties properties) {
        super(Registration.tier(TcMaterials.ICHOR_TOOL), properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide() && entity.tickCount % 40 == 0 && stack.isDamaged()) {
            stack.setDamageValue(Math.max(0, stack.getDamageValue() - 1));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                int next = (ToolKeys.getOrientation(stack) + 1) % MODES;
                ToolKeys.setOrientation(stack, next);
                level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7F, 1.0F + next * 0.1F);
                player.displayClientMessage(
                    Component.translatable("tc.primordial_sword.mode." + next).withStyle(ChatFormatting.GOLD),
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
            int mode = Math.floorMod(ToolKeys.getOrientation(stack), MODES);
            switch (mode) {
                case 0 -> { // Fire: ignite + burst
                    target.igniteForSeconds(6.0F);
                    target.hurt(serverLevel.damageSources().onFire(), 4.0F);
                }
                case 1 -> { // Water: slow + weaken + heal attacker
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 1));
                    player.heal(2.0F);
                }
                case 2 -> { // Air: chain lightning to nearby enemies
                    AABB area = target.getBoundingBox().inflate(4.5);
                    for (LivingEntity other : serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e != target && e != player && e instanceof Enemy)) {
                        other.hurt(serverLevel.damageSources().indirectMagic(player, player), 7.0F);
                        NodeZapPayload zap = new NodeZapPayload(
                            (float) target.getX(), (float) (target.getY() + 1.0), (float) target.getZ(),
                            (float) other.getX(), (float) (other.getY() + 1.0), (float) other.getZ()
                        );
                        ModNetwork.sendToNear(serverLevel, null, target.getX(), target.getY(), target.getZ(), 24.0, zap);
                    }
                }
                case 3 -> { // Earth: heavy knockback + stun slow
                    target.knockback(1.2, player.getX() - target.getX(), player.getZ() - target.getZ());
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3));
                }
                case 4 -> // Order: armor-piercing magic strike
                    target.hurt(serverLevel.damageSources().indirectMagic(player, player), 6.0F);
                default -> // Entropy: Wither II
                    target.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 1));
            }
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int mode = Math.floorMod(ToolKeys.getOrientation(stack), MODES);
        tooltip.add(Component.translatable("tc.primordial_sword.mode." + mode).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.thaumcraft.ichor_tool.switch").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
