package thaumcraft.ultimate;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import thaumcraft.aspect.Aspect;
import thaumcraft.aspect.AspectList;
import thaumcraft.node.NodeModifier;
import thaumcraft.node.NodeType;

public final class NodeBreeding {
    public record Outcome(NodeType primary, @Nullable NodeType secondary, @Nullable NodeModifier modifier, AspectList aspects, @Nullable Aspect synthesized) {
    }

    private NodeBreeding() {
    }

    public static AspectList combineAspects(AspectList first, AspectList second, Random random) {
        AspectList combined = new AspectList();
        for (Aspect aspect : first.getAspects()) {
            int a = first.getAmount(aspect);
            int b = second.getAmount(aspect);
            int total = Math.min(200, Math.max(a, b) + (int) (Math.min(a, b) * 0.6F));
            if (total > 0) {
                combined.add(aspect, total);
            }
        }
        for (Aspect aspect : second.getAspects()) {
            if (combined.getAmount(aspect) == 0) {
                int b = second.getAmount(aspect);
                if (b > 0) {
                    combined.add(aspect, Math.min(200, b));
                }
            }
        }
        Aspect synthesized = findSynthesizableCompound(combined, random);
        if (synthesized != null) {
            combined.add(synthesized, 15 + random.nextInt(11));
        }
        return combined;
    }

    public static Outcome breed(
        NodeType t1,
        @Nullable NodeModifier m1,
        AspectList a1,
        NodeType t2,
        @Nullable NodeModifier m2,
        AspectList a2,
        Random random
    ) {
        NodeType primary = t1;
        NodeType secondary = t2;
        if (primary == NodeType.NORMAL && secondary != NodeType.NORMAL) {
            primary = secondary;
            secondary = null;
        } else if (secondary == NodeType.NORMAL || secondary == primary) {
            secondary = null;
        }

        NodeModifier modifier = null;
        if (m1 == NodeModifier.BRIGHT || m2 == NodeModifier.BRIGHT || random.nextInt(5) == 0) {
            modifier = NodeModifier.BRIGHT;
        } else if (m1 == NodeModifier.PALE && m2 == NodeModifier.PALE) {
            modifier = NodeModifier.PALE;
        }

        AspectList merged = new AspectList();
        for (Aspect aspect : a1.getAspects()) {
            int x = a1.getAmount(aspect);
            int y = a2.getAmount(aspect);
            int total = Math.min(200, Math.max(x, y) + (int) (Math.min(x, y) * 0.6F));
            if (total > 0) {
                merged.add(aspect, total);
            }
        }
        for (Aspect aspect : a2.getAspects()) {
            if (merged.getAmount(aspect) == 0) {
                int y = a2.getAmount(aspect);
                if (y > 0) {
                    merged.add(aspect, Math.min(200, y));
                }
            }
        }
        Aspect synthesized = findSynthesizableCompound(merged, random);
        if (synthesized != null) {
            merged.add(synthesized, 15 + random.nextInt(11));
        }
        return new Outcome(primary, secondary, modifier, merged, synthesized);
    }

    private static @Nullable Aspect findSynthesizableCompound(AspectList aspects, Random random) {
        List<Aspect> candidates = new ArrayList<>();
        for (Aspect candidate : Aspect.values()) {
            Aspect[] components = candidate.getComponents();
            if (components == null || components.length != 2 || aspects.getAmount(candidate) > 0) {
                continue;
            }
            if (aspects.getAmount(components[0]) > 0 && aspects.getAmount(components[1]) > 0) {
                candidates.add(candidate);
            }
        }
        return candidates.isEmpty() ? null : candidates.get(random.nextInt(candidates.size()));
    }
}
