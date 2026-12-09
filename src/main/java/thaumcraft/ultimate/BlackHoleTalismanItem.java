package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class BlackHoleTalismanItem extends Item {
    public BlackHoleTalismanItem(Properties properties) {
        super(properties);
    }

    private static Block resolveBlock(String id) {
        if (id == null || id.isEmpty()) {
            return Blocks.AIR;
        }
        ResourceLocation loc = ResourceLocation.tryParse(id);
        return loc == null ? Blocks.AIR : BuiltInRegistries.BLOCK.get(loc);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity owner, int slotId, boolean isSelected) {
        if (level.isClientSide() || !(owner instanceof Player player) || player.tickCount % 5 != 0) {
            return;
        }
        UltimateKeys.BlackHoleData data = UltimateKeys.BLACK_HOLE.getOrDefault(stack, UltimateKeys.BlackHoleData.EMPTY);
        if (!data.active() || data.blockId().isEmpty()) {
            return;
        }
        Block target = resolveBlock(data.blockId());
        if (target == Blocks.AIR) {
            return;
        }
        Item targetItem = target.asItem();
        int absorbed = 0;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack invStack = player.getInventory().getItem(i);
            if (!invStack.isEmpty() && invStack.is(targetItem) && invStack.getComponentsPatch().isEmpty()) {
                int space = Integer.MAX_VALUE - data.count() - absorbed;
                int take = Math.min(invStack.getCount(), space);
                if (take > 0) {
                    invStack.shrink(take);
                    absorbed += take;
                }
            }
        }
        if (absorbed > 0) {
            UltimateKeys.BLACK_HOLE.set(stack, new UltimateKeys.BlackHoleData(data.blockId(), data.count() + absorbed, true));
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        if (player == null) {
            return InteractionResult.PASS;
        }
        UltimateKeys.BlackHoleData data = UltimateKeys.BLACK_HOLE.getOrDefault(stack, UltimateKeys.BlackHoleData.EMPTY);
        if (player.isShiftKeyDown()) {
            BlockState clicked = level.getBlockState(context.getClickedPos());
            Block block = clicked.getBlock();
            if (block == Blocks.AIR || block.asItem() == net.minecraft.world.item.Items.AIR || clicked.getDestroySpeed(level, context.getClickedPos()) < 0.0F) {
                return InteractionResult.PASS;
            }
            if (data.count() > 0 && !data.blockId().equals(BuiltInRegistries.BLOCK.getKey(block).toString())) {
                if (!level.isClientSide()) {
                    player.displayClientMessage(Component.translatable("tc.black_hole.not_empty").withStyle(ChatFormatting.RED), true);
                }
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide()) {
                String id = BuiltInRegistries.BLOCK.getKey(block).toString();
                UltimateKeys.BLACK_HOLE.set(stack, new UltimateKeys.BlackHoleData(id, data.count(), true));
                level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.5F, 1.4F);
                player.displayClientMessage(Component.translatable("tc.black_hole.bound", block.getName()).withStyle(ChatFormatting.DARK_PURPLE), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        if (data.count() <= 0 || data.blockId().isEmpty()) {
            return InteractionResult.PASS;
        }
        Block stored = resolveBlock(data.blockId());
        if (stored == Blocks.AIR || !(stored.asItem() instanceof BlockItem blockItem)) {
            return InteractionResult.PASS;
        }
        BlockPos placePos = context.getClickedPos().relative(context.getClickedFace());
        BlockHitResult hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside());
        BlockPlaceContext placeCtx = new BlockPlaceContext(level, player, context.getHand(), new ItemStack(blockItem), hit);
        if (!placeCtx.canPlace()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            BlockState toPlace = blockItem.getBlock().getStateForPlacement(placeCtx);
            if (toPlace != null && level.setBlock(placePos, toPlace, Block.UPDATE_ALL)) {
                if (!player.getAbilities().instabuild) {
                    UltimateKeys.BLACK_HOLE.set(stack, new UltimateKeys.BlackHoleData(data.blockId(), data.count() - 1, data.active()));
                }
                level.playSound(null, placePos, toPlace.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 0.8F, 1.0F);
                return InteractionResult.CONSUME;
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        UltimateKeys.BlackHoleData data = UltimateKeys.BLACK_HOLE.getOrDefault(stack, UltimateKeys.BlackHoleData.EMPTY);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                boolean next = !data.active();
                UltimateKeys.BLACK_HOLE.set(stack, new UltimateKeys.BlackHoleData(data.blockId(), data.count(), next));
                level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5F, next ? 1.3F : 0.7F);
                player.displayClientMessage(Component.translatable(next ? "tc.black_hole.on" : "tc.black_hole.off").withStyle(ChatFormatting.GOLD), true);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        if (!level.isClientSide() && data.count() > 0 && !data.blockId().isEmpty()) {
            Block stored = resolveBlock(data.blockId());
            if (stored != Blocks.AIR && stored.asItem() != net.minecraft.world.item.Items.AIR) {
                int give = Math.min(64, data.count());
                ItemStack out = new ItemStack(stored.asItem(), give);
                if (!player.getInventory().add(out)) {
                    player.drop(out, false);
                }
                UltimateKeys.BLACK_HOLE.set(stack, new UltimateKeys.BlackHoleData(data.blockId(), data.count() - give, data.active()));
                return InteractionResultHolder.consume(stack);
            }
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return UltimateKeys.BLACK_HOLE.getOrDefault(stack, UltimateKeys.BlackHoleData.EMPTY).active();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        UltimateKeys.BlackHoleData data = UltimateKeys.BLACK_HOLE.getOrDefault(stack, UltimateKeys.BlackHoleData.EMPTY);
        Block block = resolveBlock(data.blockId());
        if (block != Blocks.AIR) {
            tooltip.add(Component.translatable("tooltip.thaumcraft.black_hole.stored", block.getName(), data.count()).withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("tooltip.thaumcraft.black_hole.empty").withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable(data.active() ? "tc.black_hole.on" : "tc.black_hole.off").withStyle(data.active() ? ChatFormatting.GREEN : ChatFormatting.RED));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
