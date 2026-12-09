package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.phys.Vec3;
import thaumcraft.platform.Teleport;
import thaumcraft.registry.ModBlocks;

public class SkyPearlItem extends Item {
    public SkyPearlItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (player != null && level.getBlockState(pos).is(ModBlocks.CELESTIAL_GATEWAY.get())) {
            if (!level.isClientSide()) {
                GlobalPos target = GlobalPos.of(level.dimension(), pos);
                UltimateKeys.SKY_PEARL_TARGET.set(context.getItemInHand(), target);
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.2F);
                player.displayClientMessage(
                    Component.translatable("tc.sky_pearl.bound", pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.AQUA),
                    true
                );
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer && teleportToBound(serverPlayer, stack)) {
            player.getCooldowns().addCooldown(this, 40);
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    public static boolean teleportToBound(ServerPlayer player, ItemStack pearl) {
        GlobalPos target = UltimateKeys.SKY_PEARL_TARGET.get(pearl);
        if (target == null) {
            player.displayClientMessage(Component.translatable("tc.sky_pearl.unbound").withStyle(ChatFormatting.YELLOW), true);
            return false;
        }
        ServerLevel destLevel = player.server.getLevel(target.dimension());
        if (destLevel == null) {
            return false;
        }
        BlockPos pos = target.pos();
        if (!destLevel.getBlockState(pos).is(ModBlocks.CELESTIAL_GATEWAY.get())) {
            player.displayClientMessage(Component.translatable("tc.sky_pearl.missing").withStyle(ChatFormatting.RED), true);
            return false;
        }
        Vec3 dest = new Vec3(pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5);
        if (destLevel == player.serverLevel()) {
            player.teleportTo(dest.x, dest.y, dest.z);
        } else {
            Teleport.to(player, destLevel, dest, player.getYRot(), player.getXRot());
        }
        destLevel.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
        return true;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return UltimateKeys.SKY_PEARL_TARGET.has(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        GlobalPos target = UltimateKeys.SKY_PEARL_TARGET.get(stack);
        if (target != null) {
            BlockPos p = target.pos();
            tooltip.add(Component.translatable("tooltip.thaumcraft.sky_pearl.bound", p.getX(), p.getY(), p.getZ()).withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("tooltip.thaumcraft.sky_pearl.unbound").withStyle(ChatFormatting.GRAY));
        }
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
