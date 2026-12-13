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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import thaumcraft.registry.ModItems;

/**
 * Thaumcraft 6 Arcane Sextant (Арканный Секстант):
 * Aim at the open sky (Sun by day, Moon or Stars by night) with Paper in your inventory
 * to record Celestial Notes granting research XP and timed celestial blessings.
 */
public class CelestialSextantItem extends Item {
    public CelestialSextantItem(Properties properties) {
        super(properties);
    }

    private static boolean consumePaper(Player player) {
        if (player.getAbilities().instabuild) {
            return true;
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack inv = player.getInventory().getItem(i);
            if (inv.is(Items.PAPER)) {
                inv.shrink(1);
                return true;
            }
        }
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide()) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        ServerLevel serverLevel = (ServerLevel) level;
        if (!serverLevel.canSeeSky(player.blockPosition().above()) || player.getLookAngle().y < 0.35) {
            player.displayClientMessage(Component.translatable("tc.celestial_sextant.look_sky").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!consumePaper(player)) {
            player.displayClientMessage(Component.translatable("tc.celestial_sextant.need_paper").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }

        int noteType;
        if (serverLevel.isDay()) {
            noteType = 0; // Sun
        } else {
            noteType = player.isShiftKeyDown() ? 2 : (serverLevel.getRandom().nextBoolean() ? 1 : 2); // Moon or Stars
        }

        ItemStack note = new ItemStack(ModItems.CELESTIAL_NOTES.get(), 1);
        UltimateKeys.CELESTIAL_NOTE_TYPE.set(note, noteType);
        if (!player.getInventory().add(note)) {
            player.drop(note, false);
        }

        serverLevel.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getEyeY() + 0.5, player.getZ(), 16, 0.5, 0.5, 0.5, 0.04);
        serverLevel.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.9F, 1.25F);
        player.displayClientMessage(Component.translatable("tc.celestial_notes.recorded." + noteType).withStyle(ChatFormatting.GOLD), true);
        player.getCooldowns().addCooldown(this, 200); // 10s cooldown
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.thaumcraft.celestial_sextant.1").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.thaumcraft.celestial_sextant.2").withStyle(ChatFormatting.AQUA));
    }
}
