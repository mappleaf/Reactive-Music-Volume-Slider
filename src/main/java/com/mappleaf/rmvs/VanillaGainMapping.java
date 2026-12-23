package com.mappleaf.rmvs;

/** Maps the vanilla Music × Master linear level and Reactive Music's internal controls to line gain. */
public final class VanillaGainMapping {
    private static final double MIN_DB = -80.0;
    private static final double MAX_DB = 0.0;

    private VanillaGainMapping() {
    }

    public static double toDecibels(double vanillaLinear, double gainPercentage,
                                    double quietPercentage, double musicDiscDuckPercentage) {
        if (!Double.isFinite(vanillaLinear)
            || !Double.isFinite(gainPercentage)
            || !Double.isFinite(quietPercentage)
            || !Double.isFinite(musicDiscDuckPercentage)) {
            return MIN_DB;
        }

        double x = clamp(vanillaLinear, 0.0, 1.0);
        if (x <= 0.0) {
            return MIN_DB;
        }

        double internalDb = -50.0 + 50.0 * gainPercentage * quietPercentage * musicDiscDuckPercentage;
        if (!Double.isFinite(internalDb)) {
            return MIN_DB;
        }

        double result = internalDb + 20.0 * Math.log10(x);
        if (!Double.isFinite(result)) {
            return MIN_DB;
        }
        return clamp(result, MIN_DB, MAX_DB);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
