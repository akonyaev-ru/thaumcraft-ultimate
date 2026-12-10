package thaumcraft.ultimate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.compat.ValueInput;
import thaumcraft.compat.ValueOutput;
import thaumcraft.registry.ModBlockEntities;

public class AstralWaystoneBlockEntity extends TcBlockEntity {
    private int selectedIndex;
    private int ticks;

    public AstralWaystoneBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ASTRAL_WAYSTONE.get(), pos, state);
    }

    public int getSelectedIndex() {
        return selectedIndex;
    }

    public void setSelectedIndex(int idx) {
        this.selectedIndex = Math.max(0, idx);
        sync();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AstralWaystoneBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        be.ticks++;
        if (be.ticks % 35 == 0) {
            serverLevel.sendParticles(
                ParticleTypes.PORTAL,
                pos.getX() + 0.5,
                pos.getY() + 1.05,
                pos.getZ() + 0.5,
                3,
                0.24,
                0.25,
                0.24,
                0.04
            );
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        selectedIndex = input.getIntOr("selectedIndex", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("selectedIndex", selectedIndex);
    }
}
