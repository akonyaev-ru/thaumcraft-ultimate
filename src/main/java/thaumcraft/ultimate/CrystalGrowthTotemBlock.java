package thaumcraft.ultimate;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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
import thaumcraft.registry.ModBlockEntities;

public class CrystalGrowthTotemBlock extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);

    public CrystalGrowthTotemBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CrystalGrowthTotemBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide() || type != ModBlockEntities.CRYSTAL_GROWTH_TOTEM.get()) {
            return null;
        }
        return (lvl, pos, st, be) -> CrystalGrowthTotemBlockEntity.serverTick(lvl, pos, st, (CrystalGrowthTotemBlockEntity) be);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel && level.getBlockEntity(pos) instanceof CrystalGrowthTotemBlockEntity totem) {
            int mode = player.isShiftKeyDown() ? totem.cycleMode() : totem.getMode();
            if (player.isShiftKeyDown()) {
                serverLevel.playSound(null, pos, SoundEvents.AMETHYST_CLUSTER_HIT, SoundSource.BLOCKS, 0.75F, 1.35F);
            }
            player.displayClientMessage(
                Component.translatable("tc.crystal_growth_totem.mode", modeLabel(mode)).withStyle(ChatFormatting.GREEN),
                true
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    private static Component modeLabel(int mode) {
        return switch (mode) {
            case CrystalGrowthTotemBlockEntity.MODE_FLORA -> Component.translatable("tc.crystal_growth_totem.mode.flora");
            case CrystalGrowthTotemBlockEntity.MODE_SHARDS -> Component.translatable("tc.crystal_growth_totem.mode.shards");
            default -> Component.translatable("tc.crystal_growth_totem.mode.both");
        };
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.crystal_growth_totem.tooltip").withStyle(ChatFormatting.GREEN));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
