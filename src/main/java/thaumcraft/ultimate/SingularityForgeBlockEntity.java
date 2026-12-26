package thaumcraft.ultimate;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.compat.ValueInput;
import thaumcraft.compat.ValueOutput;
import thaumcraft.network.NodeZapPayload;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.platform.ModNetwork;
import thaumcraft.platform.Transfer;
import thaumcraft.registry.EldritchContent;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.registry.ModItems;

/**
 * Singularity Forge BlockEntity:
 * Condenses raw Vis pressure from a Mega-Node (within 8 blocks) into rare materials
 * without destroying the node.
 */
public class SingularityForgeBlockEntity extends TcBlockEntity {
    public static final int NODE_RANGE = 8;
    public static final int MIN_VIS = 2_500;
    public static final int ENDGAME_VIS = 5_000;
    public static final int PEARL_VIS = 10_000;

    // Modes: 0=Auto (highest unlocked), 1=Ores (2500+), 2=Endgame (5000+), 3=Primordial Pearl (10000+)
    private int ticks;
    private int mode;
    private int progress;
    private int totalSynthesized;

    public SingularityForgeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SINGULARITY_FORGE.get(), pos, state);
    }

    public int getMode() {
        return mode;
    }

    public int cycleMode() {
        mode = (mode + 1) % 4;
        progress = 0;
        setChanged();
        return mode;
    }

    public int getTotalSynthesized() {
        return totalSynthesized;
    }

    public int resolveEffectiveTier(int vis) {
        if (vis < MIN_VIS) {
            return 0;
        }
        int maxTier = vis >= PEARL_VIS ? 3 : (vis >= ENDGAME_VIS ? 2 : 1);
        if (mode == 0) {
            return maxTier;
        }
        return Math.min(mode, maxTier);
    }

    private static int maxProgressForTier(int tier) {
        return switch (tier) {
            case 3 -> 6000; // 5 min base (1.25 min under Tier-4 4x beacon!)
            case 2 -> 1800; // 90 sec base
            default -> 900; // 45 sec base
        };
    }

    public int getProgressPercent(int vis) {
        int tier = resolveEffectiveTier(vis);
        if (tier <= 0) {
            return 0;
        }
        return Math.min(100, (progress * 100) / maxProgressForTier(tier));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        mode = Math.floorMod(input.getIntOr("mode", 0), 4);
        progress = input.getIntOr("progress", 0);
        totalSynthesized = input.getIntOr("totalSynthesized", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("mode", mode);
        output.putInt("progress", progress);
        output.putInt("totalSynthesized", totalSynthesized);
    }

    public static @Nullable NodeBlockEntity findStrongestNode(ServerLevel level, BlockPos origin) {
        NodeBlockEntity best = null;
        int bestVis = -1;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -6; dy <= 6; dy++) {
            for (int dx = -NODE_RANGE; dx <= NODE_RANGE; dx++) {
                for (int dz = -NODE_RANGE; dz <= NODE_RANGE; dz++) {
                    cursor.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                    if (level.isLoaded(cursor) && level.getBlockEntity(cursor) instanceof NodeBlockEntity node) {
                        int vis = MegaNodeEvents.totalVis(node);
                        if (vis > bestVis) {
                            bestVis = vis;
                            best = node;
                        }
                    }
                }
            }
        }
        return best;
    }

    private static ItemStack rollReward(ServerLevel level, int tier) {
        if (tier >= 3) {
            return new ItemStack(EldritchContent.PRIMORDIAL_PEARL.get(), 1);
        }
        if (tier == 2) {
            return switch (level.getRandom().nextInt(6)) {
                case 0 -> new ItemStack(ModItems.VOID_METAL_INGOT.get(), 2);
                case 1 -> new ItemStack(ModItems.VOID_SEED.get(), 3);
                case 2 -> new ItemStack(ModItems.ICHOR.get(), 1);
                case 3 -> new ItemStack(Items.NETHER_STAR, 1);
                case 4 -> new ItemStack(Items.HEART_OF_THE_SEA, 1);
                default -> new ItemStack(ModItems.BALANCED_SHARD.get(), 4);
            };
        }
        return switch (level.getRandom().nextInt(8)) {
            case 0 -> new ItemStack(Items.DIAMOND, 2);
            case 1 -> new ItemStack(Items.EMERALD, 3);
            case 2 -> new ItemStack(Items.ANCIENT_DEBRIS, 1);
            case 3 -> new ItemStack(Items.GOLD_INGOT, 4);
            case 4 -> new ItemStack(ModItems.QUICKSILVER.get(), 4);
            case 5 -> new ItemStack(ModItems.AMBER.get(), 4);
            case 6 -> new ItemStack(ModItems.BALANCED_SHARD.get(), 2);
            default -> new ItemStack(Items.LAPIS_LAZULI, 8);
        };
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SingularityForgeBlockEntity forge) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        forge.ticks++;
        if (forge.ticks % 20 != 0 || serverLevel.hasNeighborSignal(pos)) {
            return;
        }
        NodeBlockEntity node = findStrongestNode(serverLevel, pos);
        if (node == null) {
            return;
        }
        int vis = MegaNodeEvents.totalVis(node);
        int tier = forge.resolveEffectiveTier(vis);
        if (tier <= 0) {
            return;
        }

        double speedMult = AuraBeaconBlockEntity.getMachineSpeedMultiplier(serverLevel, pos);
        forge.progress += Math.max(20, (int) Math.round(20.0 * speedMult));

        if (forge.ticks % 40 == 0) {
            BlockPos np = node.getBlockPos();
            ModNetwork.sendToNear(
                serverLevel, null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 40.0,
                new NodeZapPayload(np.getX() + 0.5F, np.getY() + 0.5F, np.getZ() + 0.5F,
                    pos.getX() + 0.5F, pos.getY() + 0.7F, pos.getZ() + 0.5F)
            );
            serverLevel.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 4, 0.25, 0.25, 0.25, 0.03);
        }

        int target = maxProgressForTier(tier);
        if (forge.progress >= target) {
            forge.progress = 0;
            forge.totalSynthesized++;
            ItemStack reward = rollReward(serverLevel, tier);
            for (Direction dir : Direction.values()) {
                if (reward.isEmpty()) {
                    break;
                }
                BlockPos adj = pos.relative(dir);
                if (Transfer.hasItems(serverLevel, adj, dir.getOpposite())) {
                    reward = Transfer.insert(serverLevel, adj, dir.getOpposite(), reward, false);
                }
            }
            if (!reward.isEmpty()) {
                ItemEntity drop = new ItemEntity(serverLevel, pos.getX() + 0.5, pos.getY() + 1.15, pos.getZ() + 0.5, reward);
                drop.setDeltaMovement(0.0, 0.18, 0.0);
                serverLevel.addFreshEntity(drop);
            }
            serverLevel.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 16, 0.35, 0.35, 0.35, 0.08);
            serverLevel.playSound(null, pos, tier >= 3 ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE : SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.85F, tier >= 3 ? 1.0F : 1.25F);
        }
        forge.setChanged();
    }
}
