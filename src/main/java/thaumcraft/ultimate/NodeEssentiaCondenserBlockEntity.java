package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.aspect.Aspect;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.essentia.JarBlockEntity;
import thaumcraft.item.AspectTooltips;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.registry.ModBlockEntities;
import thaumcraft.registry.ModItems;

/**
 * Node Essentia Condenser: gently distills infinite Essentia from a nearby live Aura Node
 * (without draining or harming the node!) into Warded/Void Jars within 4 blocks,
 * or into Crystallized Essence placed in adjacent chests/Inventarium.
 * Hybrid nodes condense 2x faster!
 */
public class NodeEssentiaCondenserBlockEntity extends TcBlockEntity {
    private int ticks;
    private int aspectIndex;

    public NodeEssentiaCondenserBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NODE_ESSENTIA_CONDENSER.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, NodeEssentiaCondenserBlockEntity condenser) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        condenser.ticks++;
        NodeBlockEntity node = AuraBeaconBlockEntity.findAttachedNode(serverLevel, pos);
        if (node == null) {
            return;
        }
        boolean hybrid = node.getSecondaryNodeType() != null;
        int totalVis = MegaNodeEvents.totalVis(node);
        int megaTier = MegaNodeEvents.tierFor(totalVis);
        int interval = hybrid ? 50 : 100; // 2.5s for hybrid, 5s for normal
        if (megaTier >= 4) {
            interval = 20;
        } else if (megaTier >= 3) {
            interval = 30;
        } else if (megaTier >= 2) {
            interval = 40;
        }
        if (condenser.ticks % interval != 0) {
            return;
        }
        List<Aspect> aspects = node.getAspectsBase().getAspects();
        if (aspects.isEmpty()) {
            aspects = node.getAspects().getAspects();
        }
        if (aspects.isEmpty()) {
            return;
        }
        // At Tier 2+ (>= 3,000 Vis), alternate node aspects with ANY compound aspect (Praecantatio, Auram, Alienis, etc.)!
        Aspect chosen;
        int idx = condenser.aspectIndex++;
        if (megaTier >= 2 && (idx & 1) == 1) {
            List<Aspect> compounds = Aspect.getCompoundAspects();
            chosen = compounds.isEmpty()
                ? aspects.get(Math.floorMod(idx, aspects.size()))
                : compounds.get(Math.floorMod(idx / 2, compounds.size()));
        } else {
            chosen = aspects.get(Math.floorMod(idx, aspects.size()));
        }
        int amount = hybrid ? 2 : 1;
        if (megaTier >= 4) {
            amount = Math.max(amount, 12);
        } else if (megaTier >= 3) {
            amount = Math.max(amount, 6);
        } else if (megaTier >= 2) {
            amount = Math.max(amount, 3);
        }

        // Pass 0: Stream directly into any nearby Crystalline Essentia Vault (within 16 blocks)
        EssentiaCrystallariumBlockEntity vault = EssentiaCrystallariumBlockEntity.findNearestVault(
            serverLevel,
            pos,
            EssentiaCrystallariumBlockEntity.WIRELESS_COLLECT_RANGE
        );
        if (vault != null && vault.addToContainer(chosen, amount) < amount) {
            EssentiaCrystallariumBlockEntity.emitCollectTrail(serverLevel, vault.getBlockPos(), pos, chosen);
            emitCondenseFx(serverLevel, pos, vault.getBlockPos());
            return;
        }

        // Pass 1: Look for matching or filtered JarBlockEntity within 4 blocks
        JarBlockEntity emptyJar = null;
        BlockPos emptyJarPos = null;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (!serverLevel.isLoaded(cursor)) {
                        continue;
                    }
                    BlockEntity be = serverLevel.getBlockEntity(cursor);
                    if (be instanceof JarBlockEntity jar && jar.getAmount() < jar.getMaxAmount()) {
                        Aspect filter = jar.getAspectFilter();
                        Aspect current = jar.getAspect();
                        if (filter == chosen || (filter == null && current == chosen)) {
                            jar.addToContainer(chosen, amount);
                            emitCondenseFx(serverLevel, pos, cursor);
                            return;
                        }
                        if (emptyJar == null && filter == null && jar.getAmount() == 0) {
                            emptyJar = jar;
                            emptyJarPos = cursor.immutable();
                        }
                    }
                }
            }
        }
        if (emptyJar != null) {
            emptyJar.addToContainer(chosen, amount);
            emitCondenseFx(serverLevel, pos, emptyJarPos);
            return;
        }

        // Pass 2: Fallback — crystallize essence and deposit into adjacent chest / Inventarium
        ItemStack crystal = new ItemStack(ModItems.CRYSTALLIZED_ESSENCE.get(), amount);
        AspectTooltips.setSingle(crystal, chosen, 1);
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (!serverLevel.isLoaded(cursor)) {
                        continue;
                    }
                    BlockEntity be = serverLevel.getBlockEntity(cursor);
                    if (be instanceof InventariumCoreBlockEntity) {
                        ItemStack rem = InventariumCoreBlockEntity.depositStack(serverLevel, cursor, crystal);
                        if (rem.getCount() < crystal.getCount()) {
                            emitCondenseFx(serverLevel, pos, cursor);
                            return;
                        }
                    } else if (be instanceof Container container) {
                        ItemStack rem = InventariumCoreBlockEntity.depositIntoContainers(List.of(container), crystal);
                        if (rem.getCount() < crystal.getCount()) {
                            emitCondenseFx(serverLevel, pos, cursor);
                            return;
                        }
                    }
                }
            }
        }
    }

    private static void emitCondenseFx(ServerLevel level, BlockPos from, BlockPos to) {
        level.sendParticles(ParticleTypes.WITCH, from.getX() + 0.5, from.getY() + 1.1, from.getZ() + 0.5, 5, 0.2, 0.2, 0.2, 0.03);
        level.sendParticles(ParticleTypes.ENCHANT, to.getX() + 0.5, to.getY() + 0.8, to.getZ() + 0.5, 6, 0.2, 0.2, 0.2, 0.04);
    }
}
