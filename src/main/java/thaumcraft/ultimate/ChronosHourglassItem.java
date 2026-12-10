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
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Hourglass of Eternity (dropped by Chronos Archon):
 * - Passive in inventory or Curios belt slot: Haste III + Speed II.
 * - Right-Click on any machine, furnace, Crucible, node device, or crop:
 *   accelerates all block entities & crops within 5 blocks by +60 ticks instantly!
 */
public class ChronosHourglassItem extends Item {
    public ChronosHourglassItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @SuppressWarnings("unchecked")
    private static <T extends BlockEntity> void tickBlockEntity(ServerLevel level, BlockPos pos, BlockState state, T be, int count) {
        BlockEntityTicker<T> ticker = state.getTicker(level, (BlockEntityType<T>) be.getType());
        if (ticker == null) {
            return;
        }
        for (int i = 0; i < count; i++) {
            ticker.tick(level, pos, state, be);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        BlockPos center = context.getClickedPos();
        if (player != null && player.getCooldowns().isOnCooldown(this)) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel serverLevel) {
            int accelerated = 0;
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            for (int dy = -2; dy <= 2; dy++) {
                for (int dx = -4; dx <= 4; dx++) {
                    for (int dz = -4; dz <= 4; dz++) {
                        cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                        if (!serverLevel.isLoaded(cursor)) {
                            continue;
                        }
                        BlockState bs = serverLevel.getBlockState(cursor);
                        BlockEntity be = serverLevel.getBlockEntity(cursor);
                        if (be != null) {
                            tickBlockEntity(serverLevel, cursor.immutable(), bs, be, 60);
                            accelerated++;
                        } else if (bs.getBlock() instanceof BonemealableBlock growable && growable.isValidBonemealTarget(serverLevel, cursor, bs)) {
                            if (growable.isBonemealSuccess(serverLevel, serverLevel.random, cursor, bs)) {
                                growable.performBonemeal(serverLevel, serverLevel.random, cursor, bs);
                                accelerated++;
                            }
                        }
                    }
                }
            }
            serverLevel.sendParticles(ParticleTypes.END_ROD, center.getX() + 0.5, center.getY() + 1.0, center.getZ() + 0.5, 24, 1.5, 0.8, 1.5, 0.06);
            serverLevel.playSound(null, center, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.5F);
            if (player != null) {
                player.displayClientMessage(Component.translatable("tc.chronos_hourglass.boosted", accelerated).withStyle(ChatFormatting.AQUA), true);
                player.getCooldowns().addCooldown(this, 20);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tc.chronos_hourglass.tooltip").withStyle(ChatFormatting.AQUA));
        super.appendHoverText(stack, context, tooltip, flag);
    }
}
