package thaumcraft.ultimate;

import java.util.List;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import thaumcraft.block.InfusionStabiliser;
import thaumcraft.infusion.InfusionMatrixBlockEntity;

/**
 * Matrix Stabilizer: a single crystalline Arcane Stone pillar block placed anywhere within
 * 12 blocks horizontally and -5..+10 blocks vertically of an Infusion Matrix (including directly
 * underneath the central pedestal) that grants -25 symmetry bonus, ensuring rock-solid stability
 * without rooms full of skulls or tallow candles.
 */
public class MatrixStabilizerBlock extends Block implements InfusionStabiliser {
    public MatrixStabilizerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canStabiliseInfusion(Level level, BlockPos pos) {
        return true;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel serverLevel) {
            InfusionMatrixBlockEntity found = null;
            BlockPos foundPos = null;
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            outer:
            for (int dy = -5; dy <= 10; dy++) {
                for (int dx = -12; dx <= 12; dx++) {
                    for (int dz = -12; dz <= 12; dz++) {
                        cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                        if (serverLevel.hasChunkAt(cursor) && serverLevel.getBlockEntity(cursor) instanceof InfusionMatrixBlockEntity matrix) {
                            found = matrix;
                            foundPos = cursor.immutable();
                            break outer;
                        }
                    }
                }
            }
            if (found != null) {
                found.recalculateSurroundings();
                serverLevel.sendParticles(
                    ParticleTypes.END_ROD,
                    pos.getX() + 0.5,
                    pos.getY() + 1.1,
                    pos.getZ() + 0.5,
                    14,
                    0.25,
                    0.25,
                    0.25,
                    0.03
                );
                serverLevel.sendParticles(
                    ParticleTypes.ENCHANT,
                    foundPos.getX() + 0.5,
                    foundPos.getY() + 0.5,
                    foundPos.getZ() + 0.5,
                    18,
                    0.4,
                    0.4,
                    0.4,
                    0.08
                );
                serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8F, 1.35F);
                player.displayClientMessage(
                    Component.translatable("tc.matrix_stabilizer.linked", found.getSymmetry()).withStyle(ChatFormatting.AQUA),
                    true
                );
            } else {
                player.displayClientMessage(
                    Component.translatable("tc.matrix_stabilizer.no_matrix").withStyle(ChatFormatting.YELLOW),
                    true
                );
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.matrix_stabilizer.tooltip").withStyle(ChatFormatting.AQUA));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
