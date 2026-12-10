package thaumcraft.ultimate;

import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Automagy Ember Heart: passive Fire Resistance in inventory or Curios necklace slot;
 * Right-Click on any furnace instantly flash-smelts its entire input stack via magical heat!
 */
public class EmberHeartItem extends Item {
    public EmberHeartItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof AbstractFurnaceBlockEntity furnace) {
            if (level instanceof ServerLevel serverLevel) {
                ItemStack input = furnace.getItem(0);
                if (input.isEmpty()) {
                    return InteractionResult.CONSUME;
                }
                SingleRecipeInput recIn = new SingleRecipeInput(input);
                Optional<RecipeHolder<SmeltingRecipe>> opt = serverLevel.getRecipeManager().getRecipeFor(RecipeType.SMELTING, recIn, serverLevel);
                if (opt.isEmpty()) {
                    return InteractionResult.CONSUME;
                }
                ItemStack unitResult = opt.get().value().assemble(recIn, serverLevel.registryAccess());
                if (unitResult.isEmpty()) {
                    return InteractionResult.CONSUME;
                }
                ItemStack output = furnace.getItem(2);
                int maxToSmelt = input.getCount();
                if (!output.isEmpty()) {
                    if (!ItemStack.isSameItemSameComponents(output, unitResult)) {
                        return InteractionResult.CONSUME;
                    }
                    int space = output.getMaxStackSize() - output.getCount();
                    maxToSmelt = Math.min(maxToSmelt, space / Math.max(1, unitResult.getCount()));
                } else {
                    maxToSmelt = Math.min(maxToSmelt, unitResult.getMaxStackSize() / Math.max(1, unitResult.getCount()));
                }
                if (maxToSmelt <= 0) {
                    return InteractionResult.CONSUME;
                }
                input.shrink(maxToSmelt);
                furnace.setItem(0, input);
                int added = maxToSmelt * unitResult.getCount();
                if (output.isEmpty()) {
                    ItemStack outStack = unitResult.copy();
                    outStack.setCount(added);
                    furnace.setItem(2, outStack);
                } else {
                    output.grow(added);
                    furnace.setItem(2, output);
                }
                furnace.setChanged();
                serverLevel.sendParticles(ParticleTypes.FLAME, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 18, 0.35, 0.35, 0.35, 0.04);
                serverLevel.playSound(null, pos, SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, 0.6F, 1.25F);
                if (player != null) {
                    player.displayClientMessage(Component.translatable("tc.ember_heart.smelted", added).withStyle(ChatFormatting.GOLD), true);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.useOn(context);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.ember_heart.tooltip").withStyle(ChatFormatting.GOLD));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
