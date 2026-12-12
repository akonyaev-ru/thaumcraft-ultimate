package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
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

/**
 * Crimson Ultimate Ichor Sword (Fusion of Awakened Ichor Sword + ProjectE Red Matter Sword).
 * Unbreakable, 3 modes via Shift + Right-Click:
 * 0 - Vampiric Strike (+6 magic damage, ignite 6s, heal +3.5 HP).
 * 1 - Crimson Cleave (AoE 5.5 blocks, 18 dmg + lightning + knockback + heal +2 HP).
 * 2 - Judgment of Ichor (Right-Click wave: 22 dmg to enemies in 8 blocks + Slowness II & Weakness II, 3s cd).
 */
public class CrimsonIchorSwordItem extends SwordItem implements Repairable {
    private static final int MODE_VAMPIRIC = 0;
    private static final int MODE_CLEAVE = 1;
    private static final int MODE_JUDGMENT = 2;

    public CrimsonIchorSwordItem(Properties properties) {
        super(Registration.tier(TcMaterials.CRIMSON_ICHOR_TOOL), properties);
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
                int next = (ToolKeys.getOrientation(stack) + 1) % 3;
                ToolKeys.setOrientation(stack, next);
                level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.55F, 1.15F + next * 0.18F);
                player.displayClientMessage(
                    Component.translatable("tooltip.thaumcraft.crimson_ichor_sword.mode." + next).withStyle(ChatFormatting.RED),
                    true
                );
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        int mode = ToolKeys.getOrientation(stack) % 3;
        if (mode == MODE_JUDGMENT && !player.getCooldowns().isOnCooldown(this)) {
            if (level instanceof ServerLevel serverLevel) {
                AABB area = player.getBoundingBox().inflate(8.0);
                List<LivingEntity> enemies = serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e != player && e instanceof Enemy);
                if (!enemies.isEmpty()) {
                    for (LivingEntity enemy : enemies) {
                        enemy.hurt(serverLevel.damageSources().magic(), 22.0F);
                        enemy.igniteForSeconds(5.0F);
                        enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
                        enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1));
                        NodeZapPayload zap = new NodeZapPayload(
                            (float) player.getX(), (float) (player.getY() + 1.2), (float) player.getZ(),
                            (float) enemy.getX(), (float) (enemy.getY() + enemy.getBbHeight() * 0.5), (float) enemy.getZ()
                        );
                        ModNetwork.sendToNear(serverLevel, null, player.getX(), player.getY(), player.getZ(), 32.0, zap);
                    }
                    player.heal(Math.min(6.0F, enemies.size() * 1.5F));
                    serverLevel.sendParticles(ParticleTypes.CRIMSON_SPORE, player.getX(), player.getY() + 1.0, player.getZ(), 36, 2.5, 1.0, 2.5, 0.08);
                    level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.45F, 1.4F);
                    player.getCooldowns().addCooldown(this, 60);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return super.use(level, player, hand);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.level() instanceof ServerLevel serverLevel && attacker instanceof Player player) {
            int mode = ToolKeys.getOrientation(stack) % 3;
            if (mode == MODE_VAMPIRIC) {
                target.igniteForSeconds(6.0F);
                target.invulnerableTime = 0;
                target.hurt(serverLevel.damageSources().magic(), 6.0F);
                player.heal(3.5F);
                serverLevel.sendParticles(ParticleTypes.CRIMSON_SPORE, target.getX(), target.getY() + 1.0, target.getZ(), 10, 0.35, 0.4, 0.35, 0.04);
            } else if (mode == MODE_CLEAVE) {
                player.heal(2.0F);
                AABB area = target.getBoundingBox().inflate(5.5);
                for (LivingEntity other : serverLevel.getEntitiesOfClass(LivingEntity.class, area, e -> e != target && e != player && e instanceof Enemy)) {
                    other.hurt(serverLevel.damageSources().playerAttack(player), 18.0F);
                    other.knockback(0.8, player.getX() - other.getX(), player.getZ() - other.getZ());
                    NodeZapPayload zap = new NodeZapPayload(
                        (float) target.getX(), (float) (target.getY() + 1.0), (float) target.getZ(),
                        (float) other.getX(), (float) (other.getY() + 1.0), (float) other.getZ()
                    );
                    ModNetwork.sendToNear(serverLevel, null, target.getX(), target.getY(), target.getZ(), 28.0, zap);
                }
            } else {
                target.igniteForSeconds(4.0F);
                player.heal(2.0F);
            }
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int mode = ToolKeys.getOrientation(stack) % 3;
        tooltip.add(Component.translatable("tooltip.thaumcraft.crimson_ichor_sword.mode." + mode).withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable("tooltip.thaumcraft.ichor_tool.switch").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
