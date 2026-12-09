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
        int count = 0;
        float angle = 0.0F;
        float average = 0.0F;
        for (AspectLayer layer : layers) {
            float layerAlpha = layer.blend() == TRANSLUCENT ? alpha * 1.5F : alpha;
            average += layer.amount();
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
                Colors.withAlpha(layer.color(), stripAlpha),
                LIGHT
            );
            count++;
        }
        average /= layers.size();
        float baseCoreScale = (0.1F + average / 150.0F) * params.size();
        if (params.secondaryType() == null || params.secondaryType() == params.type()) {
            renderCore(params, params.type(), params.x(), params.y(), params.z(), baseCoreScale, angle, frame, alpha, additive, translucent);
        } else {
            // Binary-star orbit in the camera billboard plane!
            float orbitAngle = (float) (time % 2400) / 2400.0F * TAU;
            float orbitRadius = Math.max(0.08F, baseCoreScale * 0.44F);
            float ox = (float) Math.cos(orbitAngle) * orbitRadius;
            float oy = (float) Math.sin(orbitAngle) * orbitRadius;

            float yaw = (float) Math.toRadians(params.camera().yaw());
            float pitch = (float) Math.toRadians(params.camera().pitch());
            float rightX = (float) Math.cos(yaw);
            float rightZ = (float) Math.sin(yaw);
            float upX = -rightZ * (float) Math.sin(pitch);
            float upY = (float) Math.cos(pitch);
            float upZ = rightX * (float) Math.sin(pitch);

            float dx = rightX * ox + upX * oy;
            float dy = upY * oy;
            float dz = rightZ * ox + upZ * oy;
            float hybridScale = baseCoreScale * 0.86F;

            renderCore(params, params.type(), params.x() + dx, params.y() + dy, params.z() + dz, hybridScale, angle, frame, alpha, additive, translucent);
            renderCore(params, params.secondaryType(), params.x() - dx, params.y() - dy, params.z() - dz, hybridScale, -angle, (frame + 16) % FRAMES, alpha, additive, translucent);
        }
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
