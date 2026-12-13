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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import thaumcraft.aspect.Aspect;
import thaumcraft.wand.WandItem;
import thaumcraft.wand.Wands;

/**
 * Thaumcraft 6 Celestial Notes (Небесные Заметки):
 * Study via RMB for +50 XP and a 3-minute celestial blessing:
 *  0 (Sun)   - Haste II + Fire Resistance
 *  1 (Moon)  - Night Vision + Regeneration I
 *  2 (Stars) - Speed II + Luck I + +25 Vis recharge to all inventory Wands
 */
public class CelestialNotesItem extends Item {
    public CelestialNotesItem(Properties properties) {
        super(properties);
    }

    public static int getNoteType(ItemStack stack) {
        return Math.floorMod(UltimateKeys.CELESTIAL_NOTE_TYPE.getOrDefault(stack, 0), 3);
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.thaumcraft.celestial_notes." + getNoteType(stack));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        ServerLevel serverLevel = (ServerLevel) level;
        int type = getNoteType(stack);
        int duration = 3600; // 3 minutes

        player.giveExperiencePoints(50);
        if (type == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, duration, 1, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, duration, 0, true, false));
        } else if (type == 1) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, duration, 0, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, duration, 0, true, false));
        } else {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, duration, 1, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.LUCK, duration, 0, true, false));
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack inv = player.getInventory().getItem(i);
                if (inv.getItem() instanceof WandItem) {
                    int max = Wands.getMaxVis(inv);
                    for (Aspect primal : Aspect.getPrimalAspects()) {
                        int cur = Wands.getVis(inv, primal);
                        if (cur < max) {
                            Wands.addRealVis(inv, primal, Math.min(2500, max - cur), true);
                        }
                    }
                }
            }
        }

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        serverLevel.sendParticles(ParticleTypes.ENCHANT, player.getX(), player.getEyeY(), player.getZ(), 24, 0.6, 0.6, 0.6, 0.08);
        serverLevel.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.65F, 1.35F);
        player.displayClientMessage(Component.translatable("tc.celestial_notes.studied." + type).withStyle(ChatFormatting.AQUA), true);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.thaumcraft.celestial_notes." + getNoteType(stack)).withStyle(ChatFormatting.GOLD));
    }
}
