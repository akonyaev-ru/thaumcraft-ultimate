package thaumcraft.ultimate;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.registry.ModBlockEntities;

public class AscensionResonatorBlockEntity extends TcBlockEntity {
    public AscensionResonatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ASCENSION_RESONATOR.get(), pos, state);
    }
}
