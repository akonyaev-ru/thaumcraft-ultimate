package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.item.gear.Repairable;
import thaumcraft.item.gear.TcMaterials;
import thaumcraft.item.tool.ToolHarvest;
import thaumcraft.item.tool.ToolKeys;
import thaumcraft.platform.Registration;

public class AwakenedIchorPickaxeItem extends PickaxeItem implements Repairable {
    private static final int MODE_NORMAL = 0;
    private static final int MODE_AREA = 1;
    private static final int MODE_BORE = 2;

    public AwakenedIchorPickaxeItem(Properties properties) {
        super(Registration.tier(TcMaterials.ICHOR_TOOL), properties);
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
                level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5F, 1.2F + next * 0.15F);
                player.displayClientMessage(
                    Component.translatable("tooltip.thaumcraft.ichor_pick.mode." + next).withStyle(ChatFormatting.GOLD),
                    true
                );
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return super.use(level, player, hand);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity owner) {
        if (ToolHarvest.isHarvesting()) {
            return true;
        }
        if (level instanceof ServerLevel serverLevel && owner instanceof ServerPlayer player && state.is(BlockTags.MINEABLE_WITH_PICKAXE)) {
            int mode = ToolKeys.getOrientation(stack);
            if (mode == MODE_AREA) {
                ToolHarvest.breakArea(stack, serverLevel, player, pos, target -> target.is(BlockTags.MINEABLE_WITH_PICKAXE), 4);
            } else if (mode == MODE_BORE) {
                Direction dir = Direction.orderedByNearest(player)[0];
                for (int step = 1; step <= 5; step++) {
                    BlockPos targetPos = pos.relative(dir, step);
                    BlockState targetState = serverLevel.getBlockState(targetPos);
                    if (!targetState.isAir() && targetState.is(BlockTags.MINEABLE_WITH_PICKAXE) && targetState.getDestroySpeed(serverLevel, targetPos) >= 0.0F) {
                        player.gameMode.destroyBlock(targetPos);
                    }
                }
            }
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int mode = ToolKeys.getOrientation(stack);
        tooltip.add(Component.translatable("tooltip.thaumcraft.ichor_pick.mode." + mode).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.thaumcraft.ichor_tool.switch").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
