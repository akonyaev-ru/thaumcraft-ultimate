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
import thaumcraft.registry.ModBlocks;

/**
 * Automagy Crystalline Eye: Shift+RMB binds to an Inventarium Core;
 * RMB anywhere within 128 blocks opens remote access to your entire storage network.
 */
public class CrystallineEyeItem extends Item {
    private static final double MAX_RANGE_SQ = 128.0 * 128.0;

    public CrystallineEyeItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        if (player != null && player.isShiftKeyDown() && level.getBlockState(pos).is(ModBlocks.INVENTARIUM_CORE.get())) {
            if (!level.isClientSide()) {
                UltimateKeys.INVENTARIUM_TARGET.set(context.getItemInHand(), GlobalPos.of(level.dimension(), pos.immutable()));
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.35F);
                player.displayClientMessage(
                    Component.translatable("tc.crystalline_eye.bound", pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.AQUA),
                    true
                );
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            GlobalPos target = UltimateKeys.INVENTARIUM_TARGET.get(stack);
            if (target == null) {
                player.displayClientMessage(Component.translatable("tc.crystalline_eye.unbound").withStyle(ChatFormatting.YELLOW), true);
                return InteractionResultHolder.consume(stack);
            }
            if (!target.dimension().equals(serverLevel.dimension())) {
                player.displayClientMessage(Component.translatable("tc.crystalline_eye.wrong_dim").withStyle(ChatFormatting.RED), true);
                return InteractionResultHolder.consume(stack);
            }
            BlockPos pos = target.pos();
            if (pos.distToCenterSqr(player.position()) > MAX_RANGE_SQ || !serverLevel.isLoaded(pos)) {
                player.displayClientMessage(Component.translatable("tc.crystalline_eye.out_of_range").withStyle(ChatFormatting.RED), true);
                return InteractionResultHolder.consume(stack);
            }
            if (!serverLevel.getBlockState(pos).is(ModBlocks.INVENTARIUM_CORE.get())) {
                player.displayClientMessage(Component.translatable("tc.crystalline_eye.missing").withStyle(ChatFormatting.RED), true);
                return InteractionResultHolder.consume(stack);
            }
            InventariumCoreBlockEntity.openNetwork(serverLevel, pos, serverPlayer);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        GlobalPos target = UltimateKeys.INVENTARIUM_TARGET.get(stack);
        if (target != null) {
            BlockPos p = target.pos();
            tooltip.add(Component.translatable("tc.crystalline_eye.bound", p.getX(), p.getY(), p.getZ()).withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("tc.crystalline_eye.unbound").withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable("tc.crystalline_eye.tooltip").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
