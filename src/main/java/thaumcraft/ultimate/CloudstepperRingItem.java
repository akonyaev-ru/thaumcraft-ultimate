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
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Thaumcraft 6 Cloudstepper Ring (Кольцо Шага по Облакам):
 * - Passive (Curios or inventory): eliminates fall damage and grants swift cloud-aided jumps.
 * - Active (RMB in air, or crouch-tap in air via Tc6ArtifactsEvents): performs up to 3 mid-air
 *   cloud leaps with swirling cloud particles, resetting upon touching ground.
 */
public class CloudstepperRingItem extends Item {
    public CloudstepperRingItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            if (Tc6ArtifactsEvents.tryCloudLeap(serverLevel, player)) {
                return InteractionResultHolder.sidedSuccess(stack, false);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    public static void spawnCloudBurst(ServerLevel level, Player player) {
        Vec3 pos = player.position();
        for (int i = 0; i < 16; i++) {
            double ang = (Math.PI * 2.0 * i) / 16.0;
            level.sendParticles(
                ParticleTypes.CLOUD,
                pos.x + Math.cos(ang) * 0.45,
                pos.y + 0.1,
                pos.z + Math.sin(ang) * 0.45,
                1,
                Math.cos(ang) * 0.08,
                -0.02,
                Math.sin(ang) * 0.08,
                0.02
            );
        }
        level.playSound(null, player.blockPosition(), SoundEvents.BREEZE_JUMP, SoundSource.PLAYERS, 0.75F, 1.35F);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.thaumcraft.cloudstepper_ring.1").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.thaumcraft.cloudstepper_ring.2").withStyle(ChatFormatting.GRAY));
    }
}
