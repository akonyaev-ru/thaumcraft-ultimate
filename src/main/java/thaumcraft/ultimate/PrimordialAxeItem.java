package thaumcraft.ultimate;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.item.gear.Repairable;
import thaumcraft.item.gear.TcMaterials;
import thaumcraft.item.tool.ToolKeys;
import thaumcraft.platform.Registration;

public class PrimordialAxeItem extends AxeItem implements Repairable {
    public PrimordialAxeItem(Properties properties) {
        super(Registration.tier(TcMaterials.ICHOR_TOOL), properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (!level.isClientSide() && entity.tickCount % 40 == 0 && stack.isDamaged()) {
            stack.setDamageValue(Math.max(0, stack.getDamageValue() - 1));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                int next = ToolKeys.getOrientation(stack) == 0 ? 1 : 0;
                ToolKeys.setOrientation(stack, next);
                level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5F, 1.2F + next * 0.2F);
                player.displayClientMessage(Component.translatable("tc.primordial_axe.mode." + next).withStyle(ChatFormatting.GOLD), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return super.use(level, player, hand);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (level instanceof ServerLevel serverLevel && miner instanceof Player player
            && ToolKeys.getOrientation(stack) == 0 && !player.isShiftKeyDown() && state.is(BlockTags.LOGS)) {
            Queue<BlockPos> queue = new ArrayDeque<>();
            Set<BlockPos> visited = new HashSet<>();
            queue.add(pos);
            visited.add(pos);
            int felled = 0;
            while (!queue.isEmpty() && felled < 64) {
                BlockPos cur = queue.poll();
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = 0; dy <= 1; dy++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            BlockPos n = cur.offset(dx, dy, dz);
                            if (visited.add(n) && serverLevel.getBlockState(n).is(BlockTags.LOGS)) {
                                serverLevel.destroyBlock(n, true, player);
                                queue.add(n);
                                felled++;
                                if (felled >= 64) {
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }
        return super.mineBlock(stack, level, state, pos, miner);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int mode = ToolKeys.getOrientation(stack) == 0 ? 0 : 1;
        tooltip.add(Component.translatable("tc.primordial_axe.mode." + mode).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.thaumcraft.ichor_tool.switch").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
