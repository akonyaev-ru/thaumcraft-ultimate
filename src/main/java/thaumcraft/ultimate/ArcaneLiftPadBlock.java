package thaumcraft.ultimate;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import thaumcraft.registry.ModBlocks;

/**
 * Arcane Lift Pad (Плита Левитации — Магический Лифт):
 * Place vertically aligned pads on different floors (up to 48 blocks apart, through any ceiling/floor).
 * - Jump (Space) on a pad to instantly glide up to the next pad above.
 * - Sneak (Shift) on a pad to instantly glide down to the next pad below.
 */
public class ArcaneLiftPadBlock extends Block {
    public static final int MAX_VERTICAL_RANGE = 48;
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 4.0, 15.0);

    public ArcaneLiftPadBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    public static @Nullable BlockPos findFloorPad(ServerLevel level, BlockPos from, int stepDir) {
        for (int dy = 2; dy <= MAX_VERTICAL_RANGE; dy++) {
            BlockPos candidate = from.offset(0, dy * stepDir, 0);
            if (candidate.getY() < level.getMinBuildHeight() || candidate.getY() > level.getMaxBuildHeight() - 2) {
                break;
            }
            if (level.getBlockState(candidate).is(ModBlocks.ARCANE_LIFT_PAD.get())
                && level.getBlockState(candidate.above()).getCollisionShape(level, candidate.above()).isEmpty()
                && level.getBlockState(candidate.above(2)).getCollisionShape(level, candidate.above(2)).isEmpty()) {
                return candidate;
            }
        }
        return null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel) {
            BlockPos up = findFloorPad(serverLevel, pos, 1);
            BlockPos down = findFloorPad(serverLevel, pos, -1);
            String upStr = up != null ? ("+" + (up.getY() - pos.getY()) + "b") : "—";
            String downStr = down != null ? ("-" + (pos.getY() - down.getY()) + "b") : "—";
            player.displayClientMessage(
                Component.translatable("tc.arcane_lift_pad.status", upStr, downStr).withStyle(ChatFormatting.AQUA),
                true
            );
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.arcane_lift_pad.tooltip").withStyle(ChatFormatting.AQUA));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
