package com.mappleaf.rmvs;

/** Maps the slider's normalized position to the configured linear gain. */
public final class VolumeMapping {
    private VolumeMapping() {
    }

    public static double toGain(double position) {
        double p = clamp(position, 0.0, 1.0);
        return p <= 0.5 ? 2.0 * p : 1.0 + 4.0 * (p - 0.5);
    }

    public static double toPosition(double gain) {
        double g = clamp(gain, 0.0, 3.0);
        return g <= 1.0 ? g / 2.0 : 0.5 + (g - 1.0) / 4.0;
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
