package thaumcraft.client.geom;

import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class FacingQuads {
    private FacingQuads() {
    }

    public record Camera(float yaw, float pitch, float x, float y, float z) {
    }

    public static void strip(QuadSink sink, Camera camera, float px, float py, float pz, float angle, float scale, int frames, int strip, int frame, int argb, int light) {
        float u0 = (float) frame / frames;
        float u1 = (float) (frame + 1) / frames;
        float v0 = (float) strip / frames;
        float v1 = (strip + 1.0F) / frames;
        emit(sink, camera, px, py, pz, angle, scale, new float[] {u1, v1, u1, v0, u0, v0, u0, v1}, argb, light);
    }

    /**
     * Emits an 8x8 billboard grid with multi-frequency swirling vertex-alpha turbulence
     * so two node types interleave organically without any straight dividing seam.
     */
    public static void chaoticFusedStrip(
        QuadSink sink,
        Camera camera,
        float px,
        float py,
        float pz,
        float scale,
        int frames,
        int strip,
        int frame,
        int rgb,
        float alpha,
        float phase,
        float seed,
        float contrast,
        boolean useSecond,
        int light
    ) {
        final int grid = 8;
        float u0 = (float) frame / frames;
        float u1 = (float) (frame + 1) / frames;
        float v0 = (float) strip / frames;
        float v1 = (strip + 1.0F) / frames;

        float yaw = (float) Math.toRadians(camera.yaw());
        float pitch = (float) Math.toRadians(camera.pitch());
        float rightX = (float) Math.cos(yaw);
        float rightZ = (float) Math.sin(yaw);
        float upX = -rightZ * (float) Math.sin(pitch);
        float upY = (float) Math.cos(pitch);
        float upZ = rightX * (float) Math.sin(pitch);

        int stride = grid + 1;
        float[] weights = new float[stride * stride];
        for (int gy = 0; gy <= grid; gy++) {
            float ny = (gy / (float) grid) * 2.0F - 1.0F;
            for (int gx = 0; gx <= grid; gx++) {
                float nx = (gx / (float) grid) * 2.0F - 1.0F;
                float r = (float) Math.sqrt(nx * nx + ny * ny);
                float theta = (float) Math.atan2(ny, nx);
                float field =
                    0.46F * (float) Math.sin(theta * 2.0F + r * 3.4F + phase + seed)
                    + 0.36F * (float) Math.cos(theta * 3.0F - r * 2.8F - phase + seed * 1.73F)
                    + 0.28F * (float) Math.sin(nx * 4.4F - ny * 3.6F + phase + seed * 2.41F)
                    + 0.22F * (float) Math.cos(nx * 3.2F + ny * 5.0F - phase * 2.0F + seed * 0.87F);
                float w2 = smoothstep(-contrast, contrast, field);
                weights[gy * stride + gx] = useSecond ? w2 : (1.0F - w2);
            }
        }

        for (int gy = 0; gy < grid; gy++) {
            float t0 = gy / (float) grid;
            float t1 = (gy + 1) / (float) grid;
            // gy=0 is bottom (vBot=v1, sy=-scale), gy=grid is top (vTop=v0, sy=+scale)
            float sy0 = (t0 * 2.0F - 1.0F) * scale;
            float sy1 = (t1 * 2.0F - 1.0F) * scale;
            float vt0 = v1 + (v0 - v1) * t0;
            float vt1 = v1 + (v0 - v1) * t1;

            for (int gx = 0; gx < grid; gx++) {
                float w00 = weights[gy * stride + gx];
                float w01 = weights[(gy + 1) * stride + gx];
                float w11 = weights[(gy + 1) * stride + gx + 1];
                float w10 = weights[gy * stride + gx + 1];
                if (w00 <= 0.004F && w01 <= 0.004F && w11 <= 0.004F && w10 <= 0.004F) {
                    continue;
                }
                float s0 = gx / (float) grid;
                float s1 = (gx + 1) / (float) grid;
                float sx0 = (s0 * 2.0F - 1.0F) * scale;
                float sx1 = (s1 * 2.0F - 1.0F) * scale;
                float us0 = u1 + (u0 - u1) * s0;
                float us1 = u1 + (u0 - u1) * s1;

                // Winding matches FacingQuads.emit: bottom-left, top-left, top-right, bottom-right
                sink.vertex(px + rightX * sx0 + upX * sy0, py + upY * sy0, pz + rightZ * sx0 + upZ * sy0, us0, vt0, Colors.withAlpha(rgb, alpha * w00), light);
                sink.vertex(px + rightX * sx0 + upX * sy1, py + upY * sy1, pz + rightZ * sx0 + upZ * sy1, us0, vt1, Colors.withAlpha(rgb, alpha * w01), light);
                sink.vertex(px + rightX * sx1 + upX * sy1, py + upY * sy1, pz + rightZ * sx1 + upZ * sy1, us1, vt1, Colors.withAlpha(rgb, alpha * w11), light);
                sink.vertex(px + rightX * sx1 + upX * sy0, py + upY * sy0, pz + rightZ * sx1 + upZ * sy0, us1, vt0, Colors.withAlpha(rgb, alpha * w10), light);
            }
        }
    }

    private static float smoothstep(float edge0, float edge1, float x) {
        float t = Math.max(0.0F, Math.min(1.0F, (x - edge0) / (edge1 - edge0)));
        return t * t * (3.0F - 2.0F * t);
    }

    public static void frame(QuadSink sink, Camera camera, float px, float py, float pz, float angle, float scale, int frames, int frame, int argb, int light) {
        float u0 = (float) frame / frames;
        float u1 = (float) (frame + 1) / frames;
        emit(sink, camera, px, py, pz, angle, scale, new float[] {u0, 1.0F, u1, 1.0F, u1, 0.0F, u0, 0.0F}, argb, light);
    }

    public static void particle(QuadSink sink, Camera camera, float px, float py, float pz, float scale, float u0, float v0, float u1, float v1, int argb, int light) {
        emit(sink, camera, px, py, pz, 0.0F, scale, new float[] {u1, v1, u1, v0, u0, v0, u0, v1}, argb, light);
    }

    private static void emit(QuadSink sink, Camera camera, float px, float py, float pz, float angle, float scale, float[] uv, int argb, int light) {
        float yaw = (float) Math.toRadians(camera.yaw());
        float pitch = (float) Math.toRadians(camera.pitch());
        float rotationX = (float) Math.cos(yaw);
        float rotationZ = (float) Math.sin(yaw);
        float rotationYZ = -rotationZ * (float) Math.sin(pitch);
        float rotationXY = rotationX * (float) Math.sin(pitch);
        float rotationXZ = (float) Math.cos(pitch);
        Vector3f[] corners = {
            new Vector3f(-rotationX * scale - rotationYZ * scale, -rotationXZ * scale, -rotationZ * scale - rotationXY * scale),
            new Vector3f(-rotationX * scale + rotationYZ * scale, rotationXZ * scale, -rotationZ * scale + rotationXY * scale),
            new Vector3f(rotationX * scale + rotationYZ * scale, rotationXZ * scale, rotationZ * scale + rotationXY * scale),
            new Vector3f(rotationX * scale - rotationYZ * scale, -rotationXZ * scale, rotationZ * scale - rotationXY * scale)
        };
        if (angle != 0.0F) {
            Vector3f axis = new Vector3f(camera.x() - px, camera.y() - py, camera.z() - pz);
            if (axis.lengthSquared() > 1.0E-8F) {
                axis.normalize();
                Quaternionf rotation = new Quaternionf().rotateAxis(angle, axis);
                for (Vector3f corner : corners) {
                    rotation.transform(corner);
                }
            }
        }
        for (int index = 0; index < 4; index++) {
            sink.vertex(px + corners[index].x, py + corners[index].y, pz + corners[index].z, uv[index * 2], uv[index * 2 + 1], argb, light);
        }
    }
}
