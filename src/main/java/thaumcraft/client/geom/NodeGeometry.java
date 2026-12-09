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

        float dx = 0.0F;
        float dz = 0.0F;
        if (dual) {
            float halfSep = dualHalfSeparation(params, baseCoreScale);
            float yaw = (float) Math.toRadians(params.camera().yaw());
            dx = (float) Math.cos(yaw) * halfSep;
            dz = (float) Math.sin(yaw) * halfSep;
        }

        int count = 0;
        float angle = 0.0F;
        for (AspectLayer layer : layers) {
            float layerAlpha = layer.blend() == TRANSLUCENT ? alpha * 1.5F : alpha;
            float scale = (float) Math.sin(params.viewerTicks() / (14.0F - count)) * baseScale + baseScale * 2.0F;
            scale = 0.2F + scale * (layer.amount() / 50.0F);
            scale *= params.size();
            angle = (float) (time % (5000 + 500 * count)) / (5000.0F + 500 * count) * TAU;
            float stripAlpha = layerAlpha / Math.max(1.0F, layers.size() / 2.0F);
            if (!dual) {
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
                    Colors.withAlpha(layer.color(), stripAlpha),
                    LIGHT
                );
            } else {
                float pairScale = scale * 0.78F;
                float pairAlpha = stripAlpha * 0.88F;
                QuadSink sink = sinkFor(layer.blend(), additive, translucent);
                FacingQuads.strip(
                    sink,
                    params.camera(),
                    params.x() - dx,
                    params.y(),
                    params.z() - dz,
                    angle,
                    pairScale,
                    FRAMES,
                    0,
                    frame,
                    Colors.withAlpha(layer.color(), pairAlpha),
                    LIGHT
                );
                FacingQuads.strip(
                    sink,
                    params.camera(),
                    params.x() + dx,
                    params.y(),
                    params.z() + dz,
                    -angle,
                    pairScale,
                    FRAMES,
                    0,
                    (frame + 12) % FRAMES,
                    Colors.withAlpha(layer.color(), pairAlpha),
                    LIGHT
                );
            }
            count++;
        }

        if (!dual) {
            renderCore(params, params.type(), params.x(), params.y(), params.z(), baseCoreScale, angle, frame, alpha, additive, translucent);
        } else {
            // Static side-by-side twin cores with no orbital rotation
            float hybridScale = baseCoreScale * 0.88F;
            renderCore(params, params.type(), params.x() - dx, params.y(), params.z() - dz, hybridScale, angle, frame, alpha, additive, translucent);
            renderCore(params, params.secondaryType(), params.x() + dx, params.y(), params.z() + dz, hybridScale, -angle, (frame + 16) % FRAMES, alpha, additive, translucent);
        }
    }

    public static boolean isDual(Params params) {
        return params.secondaryType() != null && params.secondaryType() != params.type();
    }

    private static float dualHalfSeparation(Params params, float baseCoreScale) {
        return Math.max(0.20F * params.size(), baseCoreScale * 0.92F);
    }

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
        float halfSep = dualHalfSeparation(params, baseCoreScale);

        float yaw = (float) Math.toRadians(params.camera().yaw());
        float pitch = (float) Math.toRadians(params.camera().pitch());
        float rightX = (float) Math.cos(yaw);
        float rightZ = (float) Math.sin(yaw);
        float upX = -rightZ * (float) Math.sin(pitch);
        float upY = (float) Math.cos(pitch);
        float upZ = rightX * (float) Math.sin(pitch);

        int c1 = linkColor(params.type());
        int c2 = linkColor(params.secondaryType());
        float tSec = (params.nanoTime() % 60_000_000_000L) / 1_000_000_000.0F;

        // Primary flowing wispy energy bridge (left -> right)
        emitLinkStrand(
            sink, params.x(), params.y(), params.z(),
            rightX, rightZ, upX, upY, upZ,
            halfSep, 0.085F * params.size(), 0.022F * params.size(),
            tSec * 1.15F, 0.0F, c1, c2, alpha * 0.92F
        );
        // Secondary thinner counter-flowing strand (right -> left)
        emitLinkStrand(
            sink, params.x(), params.y(), params.z(),
            rightX, rightZ, upX, upY, upZ,
            halfSep, 0.052F * params.size(), -0.018F * params.size(),
            -tSec * 1.55F, 2.1F, c2, c1, alpha * 0.72F
        );
    }

    private static void emitLinkStrand(
        QuadSink sink,
        float cx,
        float cy,
        float cz,
        float rightX,
        float rightZ,
        float upX,
        float upY,
        float upZ,
        float halfSep,
        float halfWidth,
        float waveAmp,
        float scroll,
        float phaseOffset,
        int startColor,
        int endColor,
        float maxAlpha
    ) {
        int segments = 12;
        float prevX = 0.0F;
        float prevY = 0.0F;
        float prevZ = 0.0F;
        float prevU = 0.0F;
        float prevW = 0.0F;
        int prevArgb = 0;
        for (int i = 0; i <= segments; i++) {
            float t = (float) i / segments;
            float span = (t * 2.0F - 1.0F) * halfSep;
            float env = (float) Math.sin(t * Math.PI);
            float wave = (float) Math.sin(t * TAU * 1.25F + scroll * 2.2F + phaseOffset) * waveAmp * env;
            float px = cx + rightX * span + upX * wave;
            float py = cy + upY * wave;
            float pz = cz + rightZ * span + upZ * wave;
            float u = t * 1.35F - scroll;
            float w = halfWidth * (0.45F + 0.55F * env);
            int rgb = lerpRgb(startColor, endColor, t);
            float segAlpha = maxAlpha * (float) Math.pow(Math.max(0.0F, env), 0.75);
            int argb = Colors.withAlpha(rgb, segAlpha);
            if (i > 0) {
                sink.vertex(prevX - upX * prevW, prevY - upY * prevW, prevZ - upZ * prevW, prevU, 1.0F, prevArgb, LIGHT);
                sink.vertex(prevX + upX * prevW, prevY + upY * prevW, prevZ + upZ * prevW, prevU, 0.0F, prevArgb, LIGHT);
                sink.vertex(px + upX * w, py + upY * w, pz + upZ * w, u, 0.0F, argb, LIGHT);
                sink.vertex(px - upX * w, py - upY * w, pz - upZ * w, u, 1.0F, argb, LIGHT);
            }
            prevX = px;
            prevY = py;
            prevZ = pz;
            prevU = u;
            prevW = w;
            prevArgb = argb;
        }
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
