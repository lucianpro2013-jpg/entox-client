package dev.enyx.client.util;

/** A time-based 0..1 value that can change direction part way without jumping. */
public final class Animation {
    private final double duration;
    private double progress;
    private long last;
    private boolean started, forward = true;

    public Animation(int millis, boolean startOpen) {
        duration = millis * 1e6;
        progress = startOpen ? 1 : 0;
        forward = startOpen;
    }

    /** Advances to the given System.nanoTime() and returns the eased value. */
    public float update(long now, boolean towardsOpen) {
        double step = started ? Math.max(0, now - last) / duration : 0;
        started = true;
        last = now;
        forward = towardsOpen;
        progress = Math.max(0, Math.min(1, progress + (forward ? step : -step)));
        return value();
    }

    public float value() { return (float) (progress * progress * (3 - 2 * progress)); }
    public boolean closed() { return !forward && progress == 0; }
}
