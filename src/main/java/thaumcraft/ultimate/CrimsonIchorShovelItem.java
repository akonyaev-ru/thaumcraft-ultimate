package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.item.gear.Repairable;
import thaumcraft.item.gear.TcMaterials;
import thaumcraft.item.tool.ToolHarvest;
import thaumcraft.item.tool.ToolKeys;
import thaumcraft.platform.Registration;

/**
 * Crimson Ultimate Ichor Shovel (Fusion of Awakened Ichor Shovel + ProjectE Red Matter Shovel).
 * Unbreakable, speed 32, 3 modes via Shift + Right-Click:
 * 0 - Single
 * 1 - Area 5x5
 * 2 - Terraformer 7x7 (with item magnet)
 */
public class CrimsonIchorShovelItem extends ShovelItem implements Repairable {
    private static final int MODE_NORMAL = 0;
    private static final int MODE_AREA_5X5 = 1;
    private static final int MODE_LEVELER_7X7 = 2;

    public CrimsonIchorShovelItem(Properties properties) {
        super(Registration.tier(TcMaterials.CRIMSON_ICHOR_TOOL), properties);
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
                level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.55F, 1.15F + next * 0.18F);
                player.displayClientMessage(
                    Component.translatable("tooltip.thaumcraft.crimson_ichor_shovel.mode." + next).withStyle(ChatFormatting.RED),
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
        if (level instanceof ServerLevel serverLevel && owner instanceof ServerPlayer player && state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            int mode = ToolKeys.getOrientation(stack) % 3;
            if (mode == MODE_AREA_5X5) {
                CrimsonIchorPickaxeItem.breakPlane(serverLevel, player, pos, 2, target -> target.is(BlockTags.MINEABLE_WITH_SHOVEL));
            } else if (mode == MODE_LEVELER_7X7) {
                CrimsonIchorPickaxeItem.breakPlane(serverLevel, player, pos, 3, target -> target.is(BlockTags.MINEABLE_WITH_SHOVEL));
            }
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int mode = ToolKeys.getOrientation(stack) % 3;
        tooltip.add(Component.translatable("tooltip.thaumcraft.crimson_ichor_shovel.mode." + mode).withStyle(ChatFormatting.RED));
        tooltip.add(Component.translatable("tooltip.thaumcraft.ichor_tool.switch").withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
