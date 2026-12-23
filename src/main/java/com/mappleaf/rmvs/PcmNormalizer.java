package com.mappleaf.rmvs;

/** Stateful, allocation-free processor for decoded signed 16-bit PCM. */
public final class PcmNormalizer {
    private static final double TARGET_RMS = Math.pow(10.0, -20.0 / 20.0);
    private static final double SILENCE_RMS = Math.pow(10.0, -60.0 / 20.0);
    private static final double SOFT_THRESHOLD = Math.pow(10.0, -3.0 / 20.0);
    private static final double CEILING = Math.pow(10.0, -1.0 / 20.0);
    private static final int MAX_PCM_SAMPLE = (int) Math.floor(CEILING * 32768.0);
    private static final double RMS_TAU_SECONDS = 2.0;
    private static final double EPSILON = 1.0e-9;

    private double smoothedPower;
    private double smoothedGain = 1.0;
    private boolean hasPower;

    public void reset() {
        smoothedPower = 0.0;
        smoothedGain = 1.0;
        hasPower = false;
    }

    public double getSmoothedRms() {
        return hasPower ? Math.sqrt(smoothedPower) : 0.0;
    }

    public double getSmoothedGain() {
        return smoothedGain;
    }

    public void process(short[] samples, int offset, int length, double sampleRate, int channels,
                        double volume, boolean normalizationEnabled) {
        if (samples == null || length <= 0 || offset < 0 || offset > samples.length - length) {
            return;
        }

        if (!(sampleRate > 0.0) || channels <= 0) {
            sampleRate = 44_100.0;
            channels = 2;
        }
        double duration = Math.max(1.0e-6, length / (sampleRate * channels));

        double sumSquares = 0.0;
        for (int i = offset, end = offset + length; i < end; i++) {
            double normalized = samples[i] / 32768.0;
            sumSquares += normalized * normalized;
        }
        double blockPower = sumSquares / length;
        double blockRms = Math.sqrt(blockPower);

        if (blockRms >= SILENCE_RMS) {
            double alpha = 1.0 - Math.exp(-duration / RMS_TAU_SECONDS);
            if (!hasPower) {
                smoothedPower = blockPower;
                hasPower = true;
            } else {
                smoothedPower += alpha * (blockPower - smoothedPower);
            }
        }

        double desiredGain = 1.0;
        double gainTau = 0.25;
        if (normalizationEnabled && hasPower) {
            desiredGain = clamp(TARGET_RMS / Math.max(Math.sqrt(smoothedPower), EPSILON), 0.25, 2.0);
            if (desiredGain > smoothedGain) {
                gainTau = 4.0;
            }
        }
        double gainAlpha = 1.0 - Math.exp(-duration / gainTau);
        smoothedGain += gainAlpha * (desiredGain - smoothedGain);

        double appliedNormalizationGain = blockRms < SILENCE_RMS ? Math.min(1.0, smoothedGain) : smoothedGain;
        double totalGain = appliedNormalizationGain * clamp(volume, 0.0, 3.0);
        for (int i = offset, end = offset + length; i < end; i++) {
            double input = samples[i] / 32768.0;
            double magnitude = Math.abs(input * totalGain);
            double limited = magnitude;
            if (magnitude > SOFT_THRESHOLD) {
                limited = SOFT_THRESHOLD + (CEILING - SOFT_THRESHOLD)
                    * Math.tanh((magnitude - SOFT_THRESHOLD) / (CEILING - SOFT_THRESHOLD));
            }
            limited = Math.min(limited, CEILING);
            long rounded = Math.round(Math.copySign(limited, input) * 32768.0);
            samples[i] = (short) clamp(rounded, -MAX_PCM_SAMPLE, MAX_PCM_SAMPLE);
        }
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static long clamp(long value, long min, long max) {
        return Math.max(min, Math.min(max, value));
    }
}
