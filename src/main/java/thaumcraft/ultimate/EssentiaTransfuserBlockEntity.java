package thaumcraft.ultimate;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectContainer;
import thaumcraft.aspect.AspectList;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.registry.ModBlocks;

/**
 * Thaumcraft 6 Wireless Essentia Transfuser logic:
 * - Emptying Transfuser pulls up to 4 essentia every 12 ticks from any adjacent AspectContainer
 *   (Alchemical Furnace, Alembic, Warded Jar, Crystallarium) and sends it wirelessly up to 16 blocks
 *   to any Filling Transfuser (which inserts into its adjacent Jar / Crystallarium / AspectContainer),
 *   spawning glowing colored Essentia orbs flying through the air.
 */
public class EssentiaTransfuserBlockEntity extends TcBlockEntity {
    public static final int RANGE = 16;
    private int ticks;

    public EssentiaTransfuserBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ESSENTIA_TRANSFUSER.get(), pos, state);
    }

    private static @Nullable AspectContainer findAdjacentContainer(ServerLevel level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            BlockPos adj = pos.relative(dir);
            if (!level.isLoaded(adj)) {
                continue;
            }
            if (level.getBlockEntity(adj) instanceof AspectContainer container) {
                return container;
            }
        }
        return null;
    }

    private static @Nullable BlockPos findTargetFiller(ServerLevel level, BlockPos origin, Aspect aspect) {
        BlockPos fallback = null;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -6; dy <= 6; dy++) {
            for (int dx = -RANGE; dx <= RANGE; dx++) {
                for (int dz = -RANGE; dz <= RANGE; dz++) {
                    if (dx == 0 && dy == 0 && dz == 0) {
                        continue;
                    }
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (!level.isLoaded(cursor)) {
                        continue;
                    }
                    if (!level.getBlockState(cursor).is(ModBlocks.ESSENTIA_TRANSFUSER_FILL.get())) {
                        continue;
                    }
                    AspectContainer dest = findAdjacentContainer(level, cursor);
                    if (dest == null || !dest.doesContainerAccept(aspect)) {
                        continue;
                    }
                    if (dest.containerContains(aspect) > 0) {
                        return cursor.immutable();
                    }
                    if (fallback == null) {
                        fallback = cursor.immutable();
                    }
                }
            }
        }
        return fallback;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, EssentiaTransfuserBlockEntity transfuser) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        transfuser.ticks++;
        if (transfuser.ticks % 12 != 0 || serverLevel.hasNeighborSignal(pos)) {
            return;
        }
        AspectContainer source = findAdjacentContainer(serverLevel, pos);
        if (source == null) {
            return;
        }
        AspectList available = source.getAspects();
        if (available == null || available.size() == 0) {
            return;
        }
        for (Aspect aspect : List.copyOf(available.getAspects())) {
            int amount = available.getAmount(aspect);
            if (amount <= 0) {
                continue;
            }
            BlockPos fillerPos = findTargetFiller(serverLevel, pos, aspect);
            if (fillerPos == null) {
                continue;
            }
            AspectContainer dest = findAdjacentContainer(serverLevel, fillerPos);
            if (dest == null) {
                continue;
            }
            int toSend = Math.min(4, amount);
            int leftover = dest.addToContainer(aspect, toSend);
            int accepted = toSend - leftover;
            if (accepted > 0) {
                source.takeFromContainer(aspect, accepted);
                if (source instanceof TcBlockEntity tcSrc) {
                    tcSrc.sync();
                }
                if (dest instanceof TcBlockEntity tcDst) {
                    tcDst.sync();
                }
                EssentiaCrystallariumBlockEntity.emitCollectTrail(serverLevel, fillerPos, pos, aspect);
                return;
            }
        }
    }
}
