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
     * Emits one half of a seamlessly fused billboard sprite using vertex-alpha feathering
     * across [-feather, +feather] along the billboard horizontal axis rotated by {@code tilt}.
     */
    public static void fusedStrip(
        QuadSink sink,
        Camera camera,
        float px,
        float py,
        float pz,
        float tilt,
        float scale,
        int frames,
        int strip,
        int frame,
        int rgb,
        float alpha,
        boolean leftSide,
        float feather,
        int light
    ) {
        float u0 = (float) frame / frames;
        float u1 = (float) (frame + 1) / frames;
        float v0 = (float) strip / frames;
        float v1 = (strip + 1.0F) / frames;

        float yaw = (float) Math.toRadians(camera.yaw());
        float pitch = (float) Math.toRadians(camera.pitch());
        Vector3f right = new Vector3f((float) Math.cos(yaw), 0.0F, (float) Math.sin(yaw));
        Vector3f up = new Vector3f(
            -right.z * (float) Math.sin(pitch),
            (float) Math.cos(pitch),
            right.x * (float) Math.sin(pitch)
        );
        if (tilt != 0.0F) {
            Vector3f axis = new Vector3f(camera.x() - px, camera.y() - py, camera.z() - pz);
            if (axis.lengthSquared() > 1.0E-8F) {
                axis.normalize();
                Quaternionf rotation = new Quaternionf().rotateAxis(tilt, axis);
                rotation.transform(right);
                rotation.transform(up);
            }
        }
        float f = Math.max(0.05F, Math.min(0.95F, feather));
        if (leftSide) {
            // Solid left slice [-1, -f] + feathered merge slice [-f, +f]
            emitSlice(sink, px, py, pz, right, up, scale, -1.0F, -f, u1, u0, v0, v1, rgb, alpha, alpha, light);
            emitSlice(sink, px, py, pz, right, up, scale, -f, f, u1, u0, v0, v1, rgb, alpha, 0.0F, light);
        } else {
            // Feathered merge slice [-f, +f] + solid right slice [+f, +1]
            emitSlice(sink, px, py, pz, right, up, scale, -f, f, u1, u0, v0, v1, rgb, 0.0F, alpha, light);
            emitSlice(sink, px, py, pz, right, up, scale, f, 1.0F, u1, u0, v0, v1, rgb, alpha, alpha, light);
        }
    }

    private static void emitSlice(
        QuadSink sink,
        float px,
        float py,
        float pz,
        Vector3f right,
        Vector3f up,
        float scale,
        float sA,
        float sB,
        float uLeft,
        float uRight,
        float vTop,
        float vBot,
        int rgb,
        float alphaA,
        float alphaB,
        int light
    ) {
        float uA = uLeft + (uRight - uLeft) * ((sA + 1.0F) * 0.5F);
        float uB = uLeft + (uRight - uLeft) * ((sB + 1.0F) * 0.5F);
        int argbA = Colors.withAlpha(rgb, alphaA);
        int argbB = Colors.withAlpha(rgb, alphaB);

        float rxA = right.x * (sA * scale);
        float ryA = right.y * (sA * scale);
        float rzA = right.z * (sA * scale);
        float rxB = right.x * (sB * scale);
        float ryB = right.y * (sB * scale);
        float rzB = right.z * (sB * scale);
        float ux = up.x * scale;
        float uy = up.y * scale;
        float uz = up.z * scale;

        // Bottom-A, Top-A, Top-B, Bottom-B (matches FacingQuads.emit winding)
        sink.vertex(px + rxA - ux, py + ryA - uy, pz + rzA - uz, uA, vBot, argbA, light);
        sink.vertex(px + rxA + ux, py + ryA + uy, pz + rzA + uz, uA, vTop, argbA, light);
        sink.vertex(px + rxB + ux, py + ryB + uy, pz + rzB + uz, uB, vTop, argbB, light);
        sink.vertex(px + rxB - ux, py + ryB - uy, pz + rzB - uz, uB, vBot, argbB, light);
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
