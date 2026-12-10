package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import thaumcraft.item.tool.ToolKeys;
import thaumcraft.registry.ModBlocks;

/**
 * Automagy Hungry Hand Mirror: Shift+RMB binds to an Inventarium Core or any chest/barrel;
 * while active in inventory or Curios belt slot, pulls nearby dropped items (6-block radius)
 * and teleports them directly into the bound storage!
 */
public class HungryHandMirrorItem extends Item {
    public HungryHandMirrorItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static boolean isActive(ItemStack stack) {
        return ToolKeys.getOrientation(stack) == 0;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos pos = context.getClickedPos();
        if (player != null && player.isShiftKeyDown()) {
            boolean valid = level.getBlockState(pos).is(ModBlocks.INVENTARIUM_CORE.get())
                || level.getBlockEntity(pos) instanceof Container;
            if (valid) {
                if (!level.isClientSide()) {
                    UltimateKeys.INVENTARIUM_TARGET.set(context.getItemInHand(), GlobalPos.of(level.dimension(), pos.immutable()));
                    level.playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.7F, 1.35F);
                    player.displayClientMessage(
                        Component.translatable("tc.hungry_mirror.bound", pos.getX(), pos.getY(), pos.getZ()).withStyle(ChatFormatting.LIGHT_PURPLE),
                        true
                    );
                }
                return InteractionResult.sidedSuccess(level.isClientSide());
            }
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            int next = isActive(stack) ? 1 : 0;
            ToolKeys.setOrientation(stack, next);
            level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5F, next == 0 ? 1.3F : 0.85F);
            player.displayClientMessage(
                Component.translatable(next == 0 ? "tc.hungry_mirror.on" : "tc.hungry_mirror.off").withStyle(ChatFormatting.GOLD),
                true
            );
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        GlobalPos target = UltimateKeys.INVENTARIUM_TARGET.get(stack);
        if (target != null) {
            BlockPos p = target.pos();
            tooltip.add(Component.translatable("tc.hungry_mirror.bound", p.getX(), p.getY(), p.getZ()).withStyle(ChatFormatting.LIGHT_PURPLE));
        } else {
            tooltip.add(Component.translatable("tc.hungry_mirror.unbound").withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable(isActive(stack) ? "tc.hungry_mirror.on" : "tc.hungry_mirror.off").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tc.hungry_mirror.tooltip").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
