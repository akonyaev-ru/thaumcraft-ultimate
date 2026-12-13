package thaumcraft.ultimate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.compat.ValueInput;
import thaumcraft.compat.ValueOutput;
import thaumcraft.platform.Transfer;
import thaumcraft.registry.ModBlockEntities;

/**
 * Thaumcraft 6 Arcane Pattern Crafter logic:
 * Patterns:
 *   0 = 3x3 (9 identical items -> e.g. nuggets to ingots, ingots to blocks)
 *   1 = 2x2 (4 identical items -> e.g. planks to crafting tables, glowstone dust to glowstone)
 *   2 = 1x1 (1 item -> e.g. logs to planks, blocks to ingots)
 *   3 = 1x3 row (3 identical items -> e.g. wheat to bread, paper, slabs)
 * Pulls from container above via Transfer, outputs to container below (or adjacent sides).
 * Apply redstone signal to pause.
 */
public class ArcanePatternCrafterBlockEntity extends TcBlockEntity {
    public static final int PATTERN_3X3 = 0;
    public static final int PATTERN_2X2 = 1;
    public static final int PATTERN_1X1 = 2;
    public static final int PATTERN_1X3 = 3;

    private int pattern;
    private int ticks;

    public ArcanePatternCrafterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ARCANE_PATTERN_CRAFTER.get(), pos, state);
    }

    public int getPattern() {
        return pattern;
    }

    public int cyclePattern() {
        pattern = (pattern + 1) % 4;
        setChanged();
        sync();
        return pattern;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        pattern = input.getIntOr("pattern", 0) % 4;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("pattern", pattern);
    }

    private static int requiredCount(int pattern) {
        return switch (pattern) {
            case PATTERN_3X3 -> 9;
            case PATTERN_2X2 -> 4;
            case PATTERN_1X3 -> 3;
            default -> 1;
        };
    }

    private static CraftingInput buildInput(int pattern, ItemStack sample) {
        ItemStack one = sample.copyWithCount(1);
        return switch (pattern) {
            case PATTERN_3X3 -> {
                List<ItemStack> grid = new ArrayList<>(9);
                for (int i = 0; i < 9; i++) {
                    grid.add(one.copy());
                }
                yield CraftingInput.of(3, 3, grid);
            }
            case PATTERN_2X2 -> CraftingInput.of(2, 2, List.of(one.copy(), one.copy(), one.copy(), one.copy()));
            case PATTERN_1X3 -> CraftingInput.of(3, 1, List.of(one.copy(), one.copy(), one.copy()));
            default -> CraftingInput.of(1, 1, List.of(one.copy()));
        };
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ArcanePatternCrafterBlockEntity crafter) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        crafter.ticks++;
        if (crafter.ticks % 20 != 0 || serverLevel.hasNeighborSignal(pos)) {
            return;
        }
        BlockPos above = pos.above();
        BlockPos below = pos.below();
        if (!Transfer.hasItems(serverLevel, above, Direction.DOWN) || !Transfer.hasItems(serverLevel, below, Direction.UP)) {
            return;
        }
        int needed = requiredCount(crafter.pattern);
        List<ItemStack> contents = Transfer.contents(serverLevel, above, Direction.DOWN);
        for (ItemStack candidate : contents) {
            if (candidate.isEmpty()) {
                continue;
            }
            int total = Transfer.count(serverLevel, above, Direction.DOWN, s -> ItemStack.isSameItemSameComponents(s, candidate));
            if (total < needed) {
                continue;
            }
            CraftingInput input = buildInput(crafter.pattern, candidate);
            Optional<RecipeHolder<CraftingRecipe>> match = serverLevel.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, serverLevel);
            if (match.isEmpty()) {
                continue;
            }
            ItemStack result = match.get().value().assemble(input, serverLevel.registryAccess());
            if (result.isEmpty()) {
                continue;
            }
            // Check output space first
            ItemStack simLeft = Transfer.insert(serverLevel, below, Direction.UP, result.copy(), true);
            if (!simLeft.isEmpty()) {
                continue;
            }
            // Extract exact required count
            int toExtract = needed;
            while (toExtract > 0) {
                ItemStack pulled = Transfer.extract(serverLevel, above, Direction.DOWN, s -> ItemStack.isSameItemSameComponents(s, candidate), toExtract, false);
                if (pulled.isEmpty()) {
                    break;
                }
                toExtract -= pulled.getCount();
            }
            if (toExtract == 0) {
                Transfer.insert(serverLevel, below, Direction.UP, result, false);
                serverLevel.sendParticles(ParticleTypes.CRIT, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.25, 0.25, 0.25, 0.02);
                return;
            }
        }
    }
}
