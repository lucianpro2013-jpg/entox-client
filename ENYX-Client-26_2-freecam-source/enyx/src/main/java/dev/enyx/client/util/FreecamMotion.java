package dev.enyx.client.util;

/** Freecam position and rotation, with no Minecraft types so it can be tested on its own. */
public final class FreecamMotion {
    /** How much of the gap to the target velocity is closed each tick when smoothing. */
    private static final double SMOOTHING = 0.35;

    private double x, y, z, oldX, oldY, oldZ, vx, vy, vz;
    private float yaw, pitch;

    public void reset(double px, double py, double pz, float startYaw, float startPitch) {
        x = oldX = px; y = oldY = py; z = oldZ = pz;
        vx = vy = vz = 0;
        yaw = startYaw; pitch = startPitch;
    }

    /** Mouse movement, scaled the same way vanilla turns an entity. */
    public void turn(double yawDelta, double pitchDelta) {
        yaw += (float) yawDelta * 0.15F;
        pitch = Math.max(-90, Math.min(90, pitch + (float) pitchDelta * 0.15F));
    }

    /**
     * One game tick. forward, left and up are -1, 0 or 1; speed is in blocks per tick.
     * Horizontal movement follows the yaw only, so looking down does not change height.
     */
    public void tick(int forward, int left, int up, double speed, boolean smooth) {
        double length = Math.hypot(forward, left);
        double k = length == 0 ? 0 : speed / length;
        double rad = Math.toRadians(yaw), sin = Math.sin(rad), cos = Math.cos(rad);
        double tx = (-sin * forward + cos * left) * k;
        double ty = up * speed;
        double tz = (cos * forward + sin * left) * k;
        double blend = smooth ? SMOOTHING : 1;
        vx = settle(vx + (tx - vx) * blend, tx);
        vy = settle(vy + (ty - vy) * blend, ty);
        vz = settle(vz + (tz - vz) * blend, tz);
        oldX = x; oldY = y; oldZ = z;
        x += vx; y += vy; z += vz;
    }

    private static double settle(double value, double target) {
        return Math.abs(target - value) < 0.001 ? target : value;
    }

    public double x(float partial) { return oldX + (x - oldX) * partial; }
    public double y(float partial) { return oldY + (y - oldY) * partial; }
    public double z(float partial) { return oldZ + (z - oldZ) * partial; }
    public float yaw() { return yaw; }
    public float pitch() { return pitch; }
}
