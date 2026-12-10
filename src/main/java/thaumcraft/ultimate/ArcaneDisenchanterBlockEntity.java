package thaumcraft.ultimate;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.aspect.Aspect;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.essentia.EssentiaHandler;
import thaumcraft.registry.ModBlockEntities;

/**
 * BlockEntity backing the Arcane Disenchanter pedestal so EssentiaHandler
 * can wirelessly draw Praecantatio (Aspect.MAGIC) from nearby Crystalline Vaults or Jars.
 */
public class ArcaneDisenchanterBlockEntity extends TcBlockEntity {
    public ArcaneDisenchanterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ARCANE_DISENCHANTER.get(), pos, state);
    }

    public boolean tryDrainPraecantatio(int amount) {
        if (level == null || level.isClientSide()) {
            return false;
        }
        int drained = 0;
        for (int i = 0; i < amount; i++) {
            if (EssentiaHandler.drainEssentia(this, Aspect.MAGIC, null, 24)) {
                drained++;
            } else {
                break;
            }
        }
        return drained >= amount;
    }
}
