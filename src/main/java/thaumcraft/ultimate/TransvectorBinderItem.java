package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class TransvectorBinderItem extends Item {
    public TransvectorBinderItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        BlockPos clicked = context.getClickedPos();
        ItemStack stack = context.getItemInHand();

        if (level.getBlockEntity(clicked) instanceof TransvectorDislocatorBlockEntity) {
            if (!level.isClientSide()) {
                UltimateKeys.BINDER_SOURCE.set(stack, clicked.immutable());
                level.playSound(null, clicked, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.6F, 1.3F);
                player.displayClientMessage(
                    Component.translatable("tc.binder.selected", clicked.getX(), clicked.getY(), clicked.getZ()).withStyle(ChatFormatting.AQUA),
                    true
                );
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        BlockPos source = UltimateKeys.BINDER_SOURCE.get(stack);
        if (source == null) {
            if (!level.isClientSide()) {
                player.displayClientMessage(Component.translatable("tc.binder.select_first").withStyle(ChatFormatting.YELLOW), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        if (!level.isClientSide()) {
            // Normal click binds the clicked block; Shift+click binds the adjacent air space (ideal for Aura Nodes!)
            BlockPos target = player.isShiftKeyDown() ? clicked.relative(context.getClickedFace()) : clicked;
            if (!(level.getBlockEntity(source) instanceof TransvectorDislocatorBlockEntity dislocator)) {
                UltimateKeys.BINDER_SOURCE.remove(stack);
                player.displayClientMessage(Component.translatable("tc.binder.missing").withStyle(ChatFormatting.RED), true);
                return InteractionResult.CONSUME;
            }
            if (dislocator.setLinkedTarget(target)) {
                level.playSound(null, target, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.2F);
                player.displayClientMessage(
                    Component.translatable("tc.binder.linked", target.getX(), target.getY(), target.getZ()).withStyle(ChatFormatting.GOLD),
                    true
                );
            } else {
                player.displayClientMessage(
                    Component.translatable("tc.binder.too_far", TransvectorDislocatorBlockEntity.MAX_RANGE).withStyle(ChatFormatting.RED),
                    true
                );
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        BlockPos source = UltimateKeys.BINDER_SOURCE.get(stack);
        if (source != null) {
            tooltip.add(Component.translatable("tc.binder.tooltip_selected", source.getX(), source.getY(), source.getZ()).withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("tc.binder.tooltip_hint").withStyle(ChatFormatting.GRAY));
        }
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
