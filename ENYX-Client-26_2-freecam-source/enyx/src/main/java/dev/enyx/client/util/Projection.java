package dev.enyx.client.util;

/** World-to-screen maths with no Minecraft types, so it can be tested on its own. */
public final class Projection {
    /** Returns {screenX, screenY, depth}. A depth of 0 or less means behind the camera. */
    public static double[] project(double dx, double dy, double dz, double yawDeg, double pitchDeg,
                                   double fovDeg, double width, double height) {
        double yaw = Math.toRadians(yawDeg), pitch = Math.toRadians(pitchDeg);
        double sy = Math.sin(yaw), cy = Math.cos(yaw), sp = Math.sin(pitch), cp = Math.cos(pitch);
        double depth = dx * (-sy * cp) + dy * (-sp) + dz * (cy * cp);
        double right = dx * (-cy) + dz * (-sy);
        double up = dx * (-sy * sp) + dy * cp + dz * (cy * sp);
        double focal = height / 2 / Math.tan(Math.toRadians(fovDeg) / 2);
        // Behind the camera: push the point far off screen in the correct direction.
        double k = depth > 0.05 ? focal / depth : 10000 / Math.max(1e-6, Math.hypot(right, up));
        return new double[] { width / 2 + right * k, height / 2 - up * k, depth };
    }
}
