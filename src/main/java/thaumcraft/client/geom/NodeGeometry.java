package thaumcraft.client.geom;

import java.util.List;

public final class NodeGeometry {
    public static final int FRAMES = 32;
    public static final int ADDITIVE = 1;
    public static final int TRANSLUCENT = 771;
    private static final int LIGHT = 0xF000F0;
    private static final float TAU = (float) (Math.PI * 2);

    private NodeGeometry() {
    }

    public enum CoreType {
        NORMAL,
        UNSTABLE,
        DARK,
        TAINTED,
        HUNGRY,
        PURE,
        STORM,
        TEMPORAL,
        ELDRITCH,
        ALCHEMICAL,
        VERDANT,
        RESONANT
    }

    public enum Modifier {
        NONE,
        BRIGHT,
        PALE,
        FADING
    }

    public record AspectLayer(int color, int amount, int blend) {
    }

    public record Params(
        FacingQuads.Camera camera,
        float x,
        float y,
        float z,
        int blockX,
        boolean full,
        float distance,
        float viewDistance,
        float size,
        List<AspectLayer> layers,
        CoreType type,
        CoreType secondaryType,
        Modifier modifier,
        int viewerTicks,
        long nanoTime
    ) {
        public Params(
            FacingQuads.Camera camera,
            float x,
            float y,
            float z,
            int blockX,
            boolean full,
            float distance,
            float viewDistance,
            float size,
            List<AspectLayer> layers,
            CoreType type,
            Modifier modifier,
            int viewerTicks,
            long nanoTime
        ) {
            this(camera, x, y, z, blockX, full, distance, viewDistance, size, layers, type, null, modifier, viewerTicks, nanoTime);
        }
    }

    public static void render(Params params, QuadSink additive, QuadSink translucent) {
        if (params.full() && !params.layers().isEmpty()) {
            renderFull(params, additive, translucent);
        } else {
            renderFaint(params, additive);
        }
    }

    private static QuadSink sinkFor(int blend, QuadSink additive, QuadSink translucent) {
        return blend == TRANSLUCENT ? translucent : additive;
    }

    private static void renderFull(Params params, QuadSink additive, QuadSink translucent) {
        long nanoTime = params.nanoTime();
        List<AspectLayer> layers = params.layers();
        float alpha = (params.viewDistance() - params.distance()) / params.viewDistance();
        switch (params.modifier()) {
            case BRIGHT -> alpha *= 1.5F;
            case PALE -> alpha *= 0.66F;
            case FADING -> alpha *= (float) Math.sin(params.viewerTicks() / 3.0F) * 0.25F + 0.33F;
            default -> {
            }
        }
        long time = nanoTime / 5000000L;
        float baseScale = 0.25F;
        int frame = (int) ((nanoTime / 40000000L + params.blockX()) % FRAMES);
        boolean dual = isDual(params);
        float average = 0.0F;
        for (AspectLayer layer : layers) {
            average += layer.amount();
        }
        average /= layers.size();
        float baseCoreScale = (0.1F + average / 150.0F) * params.size();

        int count = 0;
        float angle = 0.0F;
        for (AspectLayer layer : layers) {
            float layerAlpha = layer.blend() == TRANSLUCENT ? alpha * 1.5F : alpha;
            float scale = (float) Math.sin(params.viewerTicks() / (14.0F - count)) * baseScale + baseScale * 2.0F;
            scale = 0.2F + scale * (layer.amount() / 50.0F);
            scale *= params.size();
            angle = (float) (time % (5000 + 500 * count)) / (5000.0F + 500 * count) * TAU;
            float stripAlpha = layerAlpha / Math.max(1.0F, layers.size() / 2.0F);
            FacingQuads.strip(
                sinkFor(layer.blend(), additive, translucent),
                params.camera(),
                params.x(),
                params.y(),
                params.z(),
                angle,
                scale,
                FRAMES,
                0,
                frame,
                Colors.withAlpha(layer.color(), dual ? stripAlpha * 0.72F : stripAlpha),
                LIGHT
            );
            count++;
        }

        if (!dual) {
            renderCore(params, params.type(), params.x(), params.y(), params.z(), baseCoreScale, angle, frame, alpha, additive, translucent);
        } else {
            // Unified bi-color outer aura halo merged into a single body
            float haloScale = Math.max(0.32F * params.size(), baseCoreScale * 1.55F);
            float haloAlpha = Math.min(1.0F, alpha * 0.78F);
            FacingQuads.fusedStrip(
                additive, params.camera(), params.x(), params.y(), params.z(),
                FUSION_TILT, haloScale, FRAMES, 0, frame,
                linkColor(params.type()), haloAlpha, true, 0.55F, LIGHT
            );
            FacingQuads.fusedStrip(
                additive, params.camera(), params.x(), params.y(), params.z(),
                FUSION_TILT, haloScale, FRAMES, 0, (frame + 14) % FRAMES,
                linkColor(params.secondaryType()), haloAlpha, false, 0.55F, LIGHT
            );

            // Single fused core at the exact same center: left half = primary type, right half = secondary type
            float fusedScale = baseCoreScale * 1.12F;
            renderFusedCoreHalf(params, params.type(), fusedScale, frame, alpha, true, additive, translucent);
            renderFusedCoreHalf(params, params.secondaryType(), fusedScale, (frame + 16) % FRAMES, alpha, false, additive, translucent);
        }
    }

    private static final float FUSION_TILT = 0.28F;

    public static boolean isDual(Params params) {
        return params.secondaryType() != null && params.secondaryType() != params.type();
    }

    /**
     * Renders a subtle shimmering energy seam along the diagonal fusion line inside the unified hybrid node.
     */
    public static void renderLink(Params params, QuadSink sink) {
        if (!params.full() || params.layers().isEmpty() || !isDual(params)) {
            return;
        }
        float alpha = (params.viewDistance() - params.distance()) / params.viewDistance();
        switch (params.modifier()) {
            case BRIGHT -> alpha *= 1.35F;
            case PALE -> alpha *= 0.66F;
            case FADING -> alpha *= (float) Math.sin(params.viewerTicks() / 3.0F) * 0.25F + 0.33F;
            default -> {
            }
        }
        alpha = Math.max(0.0F, Math.min(1.0F, alpha));
        if (alpha <= 0.01F) {
            return;
        }
        float average = 0.0F;
        for (AspectLayer layer : params.layers()) {
            average += layer.amount();
        }
        average /= params.layers().size();
        float baseCoreScale = (0.1F + average / 150.0F) * params.size();
        float halfLen = Math.max(0.11F * params.size(), baseCoreScale * 0.72F);

        float yaw = (float) Math.toRadians(params.camera().yaw());
        float pitch = (float) Math.toRadians(params.camera().pitch());
        float rX = (float) Math.cos(yaw);
        float rZ = (float) Math.sin(yaw);
        float uX = -rZ * (float) Math.sin(pitch);
        float uY = (float) Math.cos(pitch);
        float uZ = rX * (float) Math.sin(pitch);

        // Seam direction runs perpendicular to the merge axis (rotated by FUSION_TILT)
        float cosT = (float) Math.cos(FUSION_TILT);
        float sinT = (float) Math.sin(FUSION_TILT);
        float seamX = -sinT * rX + cosT * uX;
        float seamY = cosT * uY;
        float seamZ = -sinT * rZ + cosT * uZ;
        float perpX = cosT * rX + sinT * uX;
        float perpY = sinT * uY;
        float perpZ = cosT * rZ + sinT * uZ;

        int c1 = linkColor(params.type());
        int c2 = linkColor(params.secondaryType());
        int midColor = lerpRgb(lerpRgb(c1, c2, 0.5F), 0xFFFFFF, 0.35F);
        float tSec = (params.nanoTime() % 60_000_000_000L) / 1_000_000_000.0F;
        float pulse = 0.65F + 0.25F * (float) Math.sin(tSec * 4.0F);

        int segments = 10;
        float halfWidth = Math.max(0.025F * params.size(), baseCoreScale * 0.16F);
        float waveAmp = halfWidth * 0.55F;
        float prevX = 0.0F;
        float prevY = 0.0F;
        float prevZ = 0.0F;
        float prevU = 0.0F;
        float prevW = 0.0F;
        int prevArgb = 0;
        for (int i = 0; i <= segments; i++) {
            float t = (float) i / segments;
            float span = (t * 2.0F - 1.0F) * halfLen;
            float env = (float) Math.sin(t * Math.PI);
            float wave = (float) Math.sin(t * TAU * 1.5F + tSec * 3.5F) * waveAmp * env;
            float px = params.x() + seamX * span + perpX * wave;
            float py = params.y() + seamY * span + perpY * wave;
            float pz = params.z() + seamZ * span + perpZ * wave;
            float u = t * 1.2F - tSec * 0.9F;
            float w = halfWidth * (0.35F + 0.65F * env);
            int argb = Colors.withAlpha(midColor, alpha * 0.55F * pulse * env);
            if (i > 0) {
                sink.vertex(prevX - perpX * prevW, prevY - perpY * prevW, prevZ - perpZ * prevW, prevU, 1.0F, prevArgb, LIGHT);
                sink.vertex(prevX + perpX * prevW, prevY + perpY * prevW, prevZ + perpZ * prevW, prevU, 0.0F, prevArgb, LIGHT);
                sink.vertex(px + perpX * w, py + perpY * w, pz + perpZ * w, u, 0.0F, argb, LIGHT);
                sink.vertex(px - perpX * w, py - perpY * w, pz - perpZ * w, u, 1.0F, argb, LIGHT);
            }
            prevX = px;
            prevY = py;
            prevZ = pz;
            prevU = u;
            prevW = w;
            prevArgb = argb;
        }
    }

    private static void renderFusedCoreHalf(
        Params params,
        CoreType coreType,
        float scale,
        int frame,
        float alpha,
        boolean leftSide,
        QuadSink additive,
        QuadSink translucent
    ) {
        int strip = coreStrip(coreType);
        int blend = coreBlend(coreType);
        float scaled = scale * coreScaleMul(coreType);
        FacingQuads.fusedStrip(
            sinkFor(blend, additive, translucent),
            params.camera(),
            params.x(),
            params.y(),
            params.z(),
            FUSION_TILT,
            scaled,
            FRAMES,
            strip,
            frame,
            0xFFFFFF,
            alpha,
            leftSide,
            0.30F,
            LIGHT
        );
    }

    private static int coreStrip(CoreType coreType) {
        return switch (coreType) {
            case UNSTABLE -> 6;
            case DARK -> 2;
            case TAINTED -> 5;
            case PURE -> 4;
            case HUNGRY -> 3;
            case STORM -> 7;
            case TEMPORAL -> 8;
            case ELDRITCH -> 9;
            case ALCHEMICAL -> 10;
            case VERDANT -> 11;
            case RESONANT -> 12;
            default -> 1;
        };
    }

    private static int coreBlend(CoreType coreType) {
        return switch (coreType) {
            case DARK, TAINTED, STORM, TEMPORAL, ELDRITCH, ALCHEMICAL, VERDANT, RESONANT -> TRANSLUCENT;
            default -> ADDITIVE;
        };
    }

    private static float coreScaleMul(CoreType coreType) {
        return switch (coreType) {
            case HUNGRY -> 0.85F;
            case STORM, TEMPORAL, ELDRITCH, ALCHEMICAL, VERDANT, RESONANT -> 1.12F;
            default -> 1.0F;
        };
    }

    private static int lerpRgb(int c1, int c2, float t) {
        int r1 = (c1 >> 16) & 0xFF;
        int g1 = (c1 >> 8) & 0xFF;
        int b1 = c1 & 0xFF;
        int r2 = (c2 >> 16) & 0xFF;
        int g2 = (c2 >> 8) & 0xFF;
        int b2 = c2 & 0xFF;
        int r = Math.round(r1 + (r2 - r1) * t);
        int g = Math.round(g1 + (g2 - g1) * t);
        int b = Math.round(b1 + (b2 - b1) * t);
        return (r << 16) | (g << 8) | b;
    }

    private static int linkColor(CoreType type) {
        return switch (type) {
            case STORM -> 0x4CE8FF;
            case TEMPORAL -> 0xFFD84D;
            case ELDRITCH -> 0xA855F7;
            case ALCHEMICAL -> 0x52E56B;
            case VERDANT -> 0x7CFC54;
            case RESONANT -> 0xFF8CEB;
            case HUNGRY -> 0xFF7B3B;
            case PURE -> 0xA6F7FF;
            case DARK -> 0x7B52B8;
            case TAINTED -> 0xC44DFF;
            case UNSTABLE -> 0xFFD266;
            default -> 0xE8F4FF;
        };
    }

    private static void renderCore(
        Params params,
        CoreType coreType,
        float px,
        float py,
        float pz,
        float scale,
        float angle,
        int frame,
        float alpha,
        QuadSink additive,
        QuadSink translucent
    ) {
        int strip = 1;
        int blend = ADDITIVE;
        int coreColor = 0xFFFFFF;
        switch (coreType) {
            case UNSTABLE -> {
                strip = 6;
                angle = 0.0F;
            }
            case DARK -> {
                blend = TRANSLUCENT;
                strip = 2;
            }
            case TAINTED -> {
                blend = TRANSLUCENT;
                strip = 5;
            }
            case PURE -> strip = 4;
            case HUNGRY -> {
                scale *= 0.75F;
                strip = 3;
            }
            case STORM -> {
                blend = TRANSLUCENT;
                strip = 7;
                angle = 0.0F;
                scale *= 1.15F;
            }
            case TEMPORAL -> {
                blend = TRANSLUCENT;
                strip = 8;
                angle = 0.0F;
                scale *= 1.15F;
            }
            case ELDRITCH -> {
                blend = TRANSLUCENT;
                strip = 9;
                angle = 0.0F;
                scale *= 1.15F;
            }
            case ALCHEMICAL -> {
                blend = TRANSLUCENT;
                strip = 10;
                angle = 0.0F;
                scale *= 1.15F;
            }
            case VERDANT -> {
                blend = TRANSLUCENT;
                strip = 11;
                angle = 0.0F;
                scale *= 1.15F;
            }
            case RESONANT -> {
                blend = TRANSLUCENT;
                strip = 12;
                angle = 0.0F;
                scale *= 1.15F;
            }
            default -> {
            }
        }
        FacingQuads.strip(
            sinkFor(blend, additive, translucent),
            params.camera(),
            px,
            py,
            pz,
            angle,
            scale,
            FRAMES,
            strip,
            frame,
            Colors.withAlpha(coreColor, alpha),
            LIGHT
        );
    }

    private static void renderFaint(Params params, QuadSink additive) {
        int frame = (int) ((params.nanoTime() / 40000000L + params.blockX()) % FRAMES);
        FacingQuads.strip(additive, params.camera(), params.x(), params.y(), params.z(), 0.0F, 0.5F, FRAMES, 1, frame, Colors.withAlpha(0xFFFFFF, 0.1F), LIGHT);
    }
}
