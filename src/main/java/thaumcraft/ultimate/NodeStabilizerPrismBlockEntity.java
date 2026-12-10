package thaumcraft.ultimate;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.blockentity.TcBlockEntity;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.registry.ModBlockEntities;

/**
 * Node Stabilizer Prism: safely contains Hungry, Tainted, and Sinister Aura Nodes
 * within 2 blocks (blocking block destruction, taint spread, zombie spawns, and player harm
 * while STILL letting Hungry nodes eat dropped items to grow!) and slowly nurtures
 * the node's base aspect capacity up to 100 per aspect.
 */
public class NodeStabilizerPrismBlockEntity extends TcBlockEntity {
    private static final int MAX_BASE_PER_ASPECT = 100;
    private int ticks;

    public NodeStabilizerPrismBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NODE_STABILIZER_PRISM.get(), pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, NodeStabilizerPrismBlockEntity prism) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        prism.ticks++;
        if (prism.ticks % 40 == 0) {
            NodeBlockEntity node = AuraBeaconBlockEntity.findAttachedNode(serverLevel, pos);
            if (node == null) {
                return;
            }
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, node.getBlockPos().getX() + 0.5, node.getBlockPos().getY() + 0.5, node.getBlockPos().getZ() + 0.5, 2, 0.3, 0.3, 0.3, 0.01);
            // Every 30 seconds gently nurture base vis capacity up to 100 per aspect
            if (prism.ticks % 600 == 0) {
                AspectList base = node.getAspectsBase();
                List<Aspect> list = base.getAspects();
                if (!list.isEmpty()) {
                    Aspect chosen = list.get(serverLevel.random.nextInt(list.size()));
                    if (base.getAmount(chosen) < MAX_BASE_PER_ASPECT) {
                        base.add(chosen, 1);
                        node.addToContainer(chosen, 1);
                        node.sync();
                    }
                }
            }
        }
    }
}
