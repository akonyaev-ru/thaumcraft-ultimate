package thaumcraft.ultimate;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.registry.ModBlockEntities;

/**
 * Astral Waystone (Астральные Врата):
 * World-wide cross-dimension magical portal totem.
 * - Automatically registers in the persistent Astral Waystone network when placed (uses Anvil custom name if present).
 * - RMB with a renamed Name Tag renames the Waystone in place.
 * - Shift+RMB cycles the destination Waystone across all dimensions.
 * - RMB teleports directly to the selected Waystone.
 */
public class AstralWaystoneBlock extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);

    public AstralWaystoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AstralWaystoneBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.ASTRAL_WAYSTONE.get()) {
            return null;
        }
        return (lvl, pos, st, be) -> AstralWaystoneBlockEntity.serverTick(lvl, pos, st, (AstralWaystoneBlockEntity) be);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
        super.setPlacedBy(level, pos, state, by, stack);
        if (level instanceof ServerLevel serverLevel) {
            String custom = stack.has(DataComponents.CUSTOM_NAME) ? stack.get(DataComponents.CUSTOM_NAME).getString() : null;
            AstralWaystoneData.Entry entry = AstralWaystoneData.get(serverLevel.getServer())
                .register(GlobalPos.of(serverLevel.dimension(), pos.immutable()), custom);
            if (by instanceof Player player) {
                serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.9F, 1.3F);
                player.displayClientMessage(
                    Component.translatable("tc.astral_waystone.registered", entry.name()).withStyle(ChatFormatting.AQUA),
                    true
                );
            }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel serverLevel) {
            AstralWaystoneData.get(serverLevel.getServer()).remove(GlobalPos.of(serverLevel.dimension(), pos.immutable()));
        }
        TcBlockEntity.beforeRemove(state, level, pos, newState);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected ItemInteractionResult useItemOn(
        ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit
    ) {
        if (stack.is(Items.NAME_TAG) && stack.has(DataComponents.CUSTOM_NAME)) {
            if (level instanceof ServerLevel serverLevel) {
                String newName = stack.get(DataComponents.CUSTOM_NAME).getString();
                AstralWaystoneData.Entry updated = AstralWaystoneData.get(serverLevel.getServer())
                    .register(GlobalPos.of(serverLevel.dimension(), pos.immutable()), newName);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.9F, 1.4F);
                player.displayClientMessage(
                    Component.translatable("tc.astral_waystone.renamed", updated.name()).withStyle(ChatFormatting.GOLD),
                    true
                );
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel serverLevel) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        GlobalPos self = GlobalPos.of(serverLevel.dimension(), pos.immutable());
        AstralWaystoneData data = AstralWaystoneData.get(serverLevel.getServer());
        // Ensure registered (e.g. if placed via /setblock)
        if (data.find(self) == null) {
            data.register(self, null);
        }
        List<AstralWaystoneData.Entry> others = data.others(self);
        if (others.isEmpty()) {
            player.displayClientMessage(Component.translatable("tc.astral_waystone.no_others").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResult.SUCCESS;
        }

        AstralWaystoneBlockEntity be = serverLevel.getBlockEntity(pos) instanceof AstralWaystoneBlockEntity w ? w : null;
        int idx = be != null ? Math.floorMod(be.getSelectedIndex(), others.size()) : 0;

        if (player.isShiftKeyDown()) {
            int nextIdx = (idx + 1) % others.size();
            if (be != null) {
                be.setSelectedIndex(nextIdx);
            }
            AstralWaystoneData.Entry dest = others.get(nextIdx);
            BlockPos dp = dest.pos().pos();
            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.BLOCKS, 0.75F, 1.35F);
            player.displayClientMessage(
                Component.translatable(
                    "tc.astral_waystone.target_selected",
                    dest.name(),
                    AstralWaystoneData.formatDimension(dest.pos().dimension()),
                    dp.getX(), dp.getY(), dp.getZ()
                ).withStyle(ChatFormatting.LIGHT_PURPLE),
                true
            );
            return InteractionResult.SUCCESS;
        }

        AstralWaystoneData.Entry dest = others.get(idx);
        AstralWaystoneData.teleportTo(serverPlayer, dest);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.astral_waystone.tooltip").withStyle(ChatFormatting.AQUA));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
