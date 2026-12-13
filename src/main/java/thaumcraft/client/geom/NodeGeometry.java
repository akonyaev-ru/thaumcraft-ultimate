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

    private static float visualAmount(float raw) {
        if (raw <= 100.0F) {
            return raw;
        }
        return Math.min(210.0F, 100.0F + (float) (Math.log1p((raw - 100.0F) / 60.0F) * 45.0F));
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
            average += visualAmount(layer.amount());
        }
        average /= layers.size();
        float baseCoreScale = (0.1F + average / 150.0F) * params.size();

        int count = 0;
        float angle = 0.0F;
        for (AspectLayer layer : layers) {
            float layerAlpha = layer.blend() == TRANSLUCENT ? alpha * 1.5F : alpha;
            float scale = (float) Math.sin(params.viewerTicks() / (14.0F - count)) * baseScale + baseScale * 2.0F;
            scale = 0.2F + scale * (visualAmount(layer.amount()) / 50.0F);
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
            // Chaotic organic swirling fusion of both aura halos and both cores into one unified body
            float phase = (float) ((nanoTime % 4_000_000_000L) / 4_000_000_000.0) * TAU;
            float seed = (Math.abs(params.blockX() * 31 + params.type().ordinal() * 7 + params.secondaryType().ordinal() * 13) % 97) * 0.17F + 1.37F;

            float haloScale = Math.max(0.34F * params.size(), baseCoreScale * 1.62F);
            float haloAlpha = Math.min(1.0F, alpha * 0.84F);
            FacingQuads.chaoticFusedStrip(
                additive, params.camera(), params.x(), params.y(), params.z(),
                haloScale, FRAMES, 0, frame,
                linkColor(params.type()), haloAlpha, phase, seed + 0.5F, 0.55F, false, LIGHT
            );
            FacingQuads.chaoticFusedStrip(
                additive, params.camera(), params.x(), params.y(), params.z(),
                haloScale, FRAMES, 0, (frame + 14) % FRAMES,
                linkColor(params.secondaryType()), haloAlpha, phase, seed + 0.5F, 0.55F, true, LIGHT
            );

            float fusedScale = baseCoreScale * 1.15F;
            renderChaoticCorePart(params, params.type(), fusedScale, frame, alpha, phase, seed, false, additive, translucent);
            renderChaoticCorePart(params, params.secondaryType(), fusedScale, (frame + 16) % FRAMES, alpha, phase, seed, true, additive, translucent);
        }
    }

    public static boolean isDual(Params params) {
        return params.secondaryType() != null && params.secondaryType() != params.type();
    }

    private static void renderChaoticCorePart(
        Params params,
        CoreType coreType,
        float scale,
        int frame,
        float alpha,
        float phase,
        float seed,
        boolean useSecond,
        QuadSink additive,
        QuadSink translucent
    ) {
        int strip = coreStrip(coreType);
        int blend = coreBlend(coreType);
        float scaled = scale * coreScaleMul(coreType);
        FacingQuads.chaoticFusedStrip(
            sinkFor(blend, additive, translucent),
            params.camera(),
            params.x(),
            params.y(),
            params.z(),
            scaled,
            FRAMES,
            strip,
            frame,
            0xFFFFFF,
            alpha,
            phase,
            seed,
            0.38F,
            useSecond,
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
