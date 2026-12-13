package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import thaumcraft.registry.ModBlocks;

/**
 * Thaumic Augmentation Rift Mover (Переносчик Разломов):
 * RMB on (or facing) a Flux Rift captures it safely inside the artifact.
 * RMB on any block releases the captured Flux Rift cleanly at your chosen sanctuary/siphon chamber.
 */
public class RiftMoverItem extends Item {
    public RiftMoverItem(Properties properties) {
        super(properties);
    }

    public static boolean hasCapturedRift(ItemStack stack) {
        return UltimateKeys.RIFT_CAPTURED.getOrDefault(stack, 0) != 0;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return hasCapturedRift(stack) || super.isFoil(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        BlockPos clicked = context.getClickedPos();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        ServerLevel serverLevel = (ServerLevel) level;

        if (!hasCapturedRift(stack)) {
            if (serverLevel.getBlockState(clicked).is(ModBlocks.FLUX_RIFT.get())) {
                capture(serverLevel, clicked, stack, player);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }

        BlockPos placePos = clicked.relative(context.getClickedFace());
        if (!serverLevel.getBlockState(placePos).canBeReplaced()) {
            placePos = placePos.above();
        }
        if (serverLevel.getBlockState(placePos).canBeReplaced()) {
            serverLevel.setBlock(placePos, ModBlocks.FLUX_RIFT.get().defaultBlockState(), 3);
            UltimateKeys.RIFT_CAPTURED.set(stack, 0);
            serverLevel.sendParticles(ParticleTypes.REVERSE_PORTAL, placePos.getX() + 0.5, placePos.getY() + 0.5, placePos.getZ() + 0.5, 24, 0.4, 0.5, 0.4, 0.06);
            serverLevel.playSound(null, placePos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.9F, 0.65F);
            player.displayClientMessage(Component.translatable("tc.rift_mover.released").withStyle(ChatFormatting.LIGHT_PURPLE), true);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide() || hasCapturedRift(stack)) {
            return InteractionResultHolder.pass(stack);
        }
        ServerLevel serverLevel = (ServerLevel) level;
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        for (int i = 1; i <= 8; i++) {
            BlockPos probe = BlockPos.containing(eye.add(look.scale(i)));
            if (serverLevel.getBlockState(probe).is(ModBlocks.FLUX_RIFT.get())) {
                capture(serverLevel, probe, stack, player);
                return InteractionResultHolder.success(stack);
            }
        }
        player.displayClientMessage(Component.translatable("tc.rift_mover.no_rift").withStyle(ChatFormatting.GRAY), true);
        return InteractionResultHolder.pass(stack);
    }

    private static void capture(ServerLevel level, BlockPos riftPos, ItemStack stack, Player player) {
        level.setBlock(riftPos, Blocks.AIR.defaultBlockState(), 3);
        UltimateKeys.RIFT_CAPTURED.set(stack, 1);
        level.sendParticles(ParticleTypes.PORTAL, riftPos.getX() + 0.5, riftPos.getY() + 0.5, riftPos.getZ() + 0.5, 28, 0.4, 0.5, 0.4, 0.08);
        level.playSound(null, riftPos, SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.9F, 1.2F);
        player.displayClientMessage(Component.translatable("tc.rift_mover.captured").withStyle(ChatFormatting.AQUA), true);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(hasCapturedRift(stack) ? "tooltip.thaumcraft.rift_mover.full" : "tooltip.thaumcraft.rift_mover.empty")
            .withStyle(hasCapturedRift(stack) ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.thaumcraft.rift_mover.desc").withStyle(ChatFormatting.AQUA));
    }
}
