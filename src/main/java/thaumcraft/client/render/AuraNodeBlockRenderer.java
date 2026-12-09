package thaumcraft.client.render;

import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import thaumcraft.node.NodeBlockEntity;
import thaumcraft.node.NodeType;

public class AuraNodeBlockRenderer extends NodeRenderer<NodeBlockEntity> {
    public AuraNodeBlockRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    protected void fill(NodeBlockEntity node, State state, float partialTicks) {
        fillNodeData(state, node.getAspects(), node.getNodeType(), node.getSecondaryNodeType(), node.getNodeModifier());
        fillRevealed(state, node.getBlockPos());
        state.ring = node.hasNodeType(NodeType.STORM);
        state.drain = drainFor(node, partialTicks);
    }
}
