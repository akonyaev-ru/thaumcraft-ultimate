package thaumcraft.ultimate;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.registry.ModBlockEntities;

public class HungryNodeDispenserBlock extends Block implements EntityBlock {
    public HungryNodeDispenserBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HungryNodeDispenserBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.HUNGRY_NODE_DISPENSER.get()) {
            return null;
        }
        return (lvl, pos, st, be) -> HungryNodeDispenserBlockEntity.serverTick(lvl, pos, st, (HungryNodeDispenserBlockEntity) be);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel && level.getBlockEntity(pos) instanceof HungryNodeDispenserBlockEntity dispenser) {
            NodeBlockEntity hungry = HungryNodeDispenserBlockEntity.findNearbyHungryNode(serverLevel, pos);
            List<Container> sources = HungryNodeDispenserBlockEntity.findSourceContainers(serverLevel, pos);
            if (hungry == null) {
                player.displayClientMessage(Component.translatable("tc.hungry_dispenser.no_node").withStyle(ChatFormatting.YELLOW), true);
            } else if (sources.isEmpty()) {
                player.displayClientMessage(Component.translatable("tc.hungry_dispenser.no_storage").withStyle(ChatFormatting.YELLOW), true);
            } else {
                serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.7F, 1.3F);
                player.displayClientMessage(
                    Component.translatable("tc.hungry_dispenser.status", sources.size(), dispenser.getFedCount()).withStyle(ChatFormatting.LIGHT_PURPLE),
                    true
                );
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.hungry_dispenser.tooltip").withStyle(ChatFormatting.LIGHT_PURPLE));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
