package thaumcraft.ultimate;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.registry.EldritchContent;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.registry.ModItems;

public class SanctuaryObeliskBlock extends Block implements EntityBlock {
    public SanctuaryObeliskBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SanctuaryObeliskBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.SANCTUARY_OBELISK.get()) {
            return null;
        }
        return (lvl, pos, st, be) -> SanctuaryObeliskBlockEntity.serverTick(lvl, pos, st, (SanctuaryObeliskBlockEntity) be);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        TcBlockEntity.beforeRemove(state, level, pos, newState);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        int bonus = 0;
        if (stack.is(ModItems.BALANCED_SHARD.get())) {
            bonus = 16;
        } else if (stack.is(Items.NETHER_STAR) || stack.is(EldritchContent.PRIMORDIAL_PEARL.get())) {
            bonus = 32;
        }
        if (bonus > 0) {
            if (level instanceof ServerLevel serverLevel && level.getBlockEntity(pos) instanceof SanctuaryObeliskBlockEntity obelisk) {
                int gained = obelisk.expandMaxRadius(bonus);
                if (gained > 0) {
                    if (!player.getAbilities().instabuild) {
                        stack.shrink(1);
                    }
                    serverLevel.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.25, pos.getZ() + 0.5, 24, 0.5, 0.4, 0.5, 0.06);
                    serverLevel.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.85F, 1.35F);
                    player.displayClientMessage(
                        Component.translatable("tc.sanctuary_obelisk.expanded", obelisk.getRadius(), obelisk.getMaxRadius()).withStyle(ChatFormatting.GOLD),
                        true
                    );
                } else {
                    player.displayClientMessage(
                        Component.translatable("tc.sanctuary_obelisk.max_reached", SanctuaryObeliskBlockEntity.HARD_MAX_RADIUS).withStyle(ChatFormatting.YELLOW),
                        true
                    );
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide());
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel && level.getBlockEntity(pos) instanceof SanctuaryObeliskBlockEntity obelisk) {
            if (player.isShiftKeyDown()) {
                player.displayClientMessage(
                    Component.translatable("tc.sanctuary_obelisk.status", obelisk.getRadius(), obelisk.getMaxRadius()).withStyle(ChatFormatting.GREEN),
                    true
                );
            } else {
                int newRadius = obelisk.cycleRadius();
                serverLevel.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    pos.getX() + 0.5,
                    pos.getY() + 1.2,
                    pos.getZ() + 0.5,
                    18,
                    0.5,
                    0.3,
                    0.5,
                    0.04
                );
                serverLevel.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.75F, 1.3F);
                player.displayClientMessage(
                    Component.translatable("tc.sanctuary_obelisk.radius", newRadius, obelisk.getMaxRadius()).withStyle(ChatFormatting.AQUA),
                    true
                );
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.sanctuary_obelisk.tooltip").withStyle(ChatFormatting.GREEN));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
