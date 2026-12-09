package thaumcraft.node;

import javax.annotation.Nullable;
import thaumcraft.aspect.AspectList;

public interface NodeView {
    String getId();

    AspectList getAspects();

    NodeType getNodeType();

    default @Nullable NodeType getSecondaryNodeType() {
        return null;
    }

    default boolean hasNodeType(NodeType type) {
        return getNodeType() == type || getSecondaryNodeType() == type;
    }

    @Nullable NodeModifier getNodeModifier();
}
