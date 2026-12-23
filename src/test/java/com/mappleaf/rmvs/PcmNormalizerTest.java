package com.mappleaf.rmvs;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PcmNormalizerTest {
    private static final double SAMPLE_RATE = 44_100.0;
    private static final int CHANNELS = 2;

    @Test
    void silenceDoesNotCreateGainOrOutput() {
        PcmNormalizer normalizer = new PcmNormalizer();
        short[] samples = new short[4410];

        normalizer.process(samples, 0, samples.length, SAMPLE_RATE, CHANNELS, 1.0, true);

        assertEquals(0.0, normalizer.getSmoothedRms());
        assertEquals(1.0, normalizer.getSmoothedGain(), 1.0e-12);
        for (short sample : samples) {
            assertEquals(0, sample);
        }
    }

    @Test
    void silenceGateDoesNotApplyNormalizerBoostToVeryQuietSamples() {
        PcmNormalizer normalizer = new PcmNormalizer();
        short[] audibleBlock = filled(8820, (short) 1638);
        for (int i = 0; i < 100; i++) {
            audibleBlock = filled(8820, (short) 1638);
            normalizer.process(audibleBlock, 0, audibleBlock.length, SAMPLE_RATE, CHANNELS, 1.0, true);
        }
        assertTrue(normalizer.getSmoothedGain() > 1.8);

        short[] gatedBlock = filled(8820, (short) 8);
        normalizer.process(gatedBlock, 0, gatedBlock.length, SAMPLE_RATE, CHANNELS, 1.0, true);
        assertEquals(8, gatedBlock[0]);
    }

    @Test
    void configuredVolumeIsAnAdditionalLinearMultiplier() {
        PcmNormalizer normalizer = new PcmNormalizer();
        short[] samples = {8000, -8000};

        normalizer.process(samples, 0, samples.length, SAMPLE_RATE, CHANNELS, 0.25, false);

        assertEquals(2000, samples[0]);
        assertEquals(-2000, samples[1]);
        assertEquals(1.0, normalizer.getSmoothedGain(), 1.0e-12);
    }

    @Test
    void threeHundredPercentGainAmplifiesBeforeTheHardLimiter() {
        PcmNormalizer normalizer = new PcmNormalizer();
        short[] smallSignal = {3000, -3000};

        normalizer.process(smallSignal, 0, smallSignal.length, SAMPLE_RATE, CHANNELS, 3.0, false);

        assertTrue(smallSignal[0] > 3000);
        assertEquals(-smallSignal[0], smallSignal[1]);

        short[] hotSignal = {Short.MAX_VALUE, Short.MIN_VALUE};
        normalizer.process(hotSignal, 0, hotSignal.length, SAMPLE_RATE, CHANNELS, 3.0, false);
        int ceiling = (int) Math.floor(Math.pow(10.0, -1.0 / 20.0) * 32768.0);
        assertTrue(hotSignal[0] <= ceiling);
        assertTrue(hotSignal[1] >= -ceiling);
    }

    @Test
    void normalizationConvergesTowardTargetAndClampsGain() {
        PcmNormalizer quiet = new PcmNormalizer();
        for (int i = 0; i < 100; i++) {
            short[] quietBlock = filled(8820, (short) 1638);
            quiet.process(quietBlock, 0, quietBlock.length, SAMPLE_RATE, CHANNELS, 1.0, true);
        }
        assertTrue(quiet.getSmoothedRms() > 0.049 && quiet.getSmoothedRms() < 0.051);
        assertTrue(quiet.getSmoothedGain() > 1.8 && quiet.getSmoothedGain() <= 2.0);

        PcmNormalizer loud = new PcmNormalizer();
        for (int i = 0; i < 300; i++) {
            short[] loudBlock = filled(8820, (short) 29_000);
            loud.process(loudBlock, 0, loudBlock.length, SAMPLE_RATE, CHANNELS, 1.0, true);
        }
        assertTrue(loud.getSmoothedGain() >= 0.25 && loud.getSmoothedGain() < 0.27);
    }

    @Test
    void softKneeIsContinuousAndSymmetric() {
        PcmNormalizer normalizer = new PcmNormalizer();
        int thresholdSample = (int) Math.round(Math.pow(10.0, -3.0 / 20.0) * 32768.0);
        short[] samples = {(short) thresholdSample, (short) (thresholdSample + 1),
            (short) -thresholdSample, (short) -(thresholdSample + 1)};

        normalizer.process(samples, 0, samples.length, SAMPLE_RATE, CHANNELS, 1.0, false);

        assertTrue(Math.abs(samples[1] - samples[0]) <= 2);
        assertEquals(samples[0], -samples[2]);
        assertEquals(samples[1], -samples[3]);
    }

    @Test
    void outputNeverExceedsTheHardCeiling() {
        PcmNormalizer normalizer = new PcmNormalizer();
        short[] samples = {Short.MAX_VALUE, Short.MIN_VALUE};
        int ceiling = (int) Math.floor(Math.pow(10.0, -1.0 / 20.0) * 32768.0);

        normalizer.process(samples, 0, samples.length, SAMPLE_RATE, CHANNELS, 1.0, false);

        assertTrue(samples[0] <= ceiling);
        assertTrue(samples[1] >= -ceiling);
    }

    @Test
    void processingOnlyTouchesTheRequestedRange() {
        PcmNormalizer normalizer = new PcmNormalizer();
        short[] samples = {1234, -1234, 8000, -8000, 2345};

        normalizer.process(samples, 2, 2, SAMPLE_RATE, CHANNELS, 0.5, false);

        assertEquals(1234, samples[0]);
        assertEquals(-1234, samples[1]);
        assertEquals(4000, samples[2]);
        assertEquals(-4000, samples[3]);
        assertEquals(2345, samples[4]);
    }

    @Test
    void disablingNormalizationSmoothlyReturnsGainToUnity() {
        PcmNormalizer normalizer = new PcmNormalizer();
        for (int i = 0; i < 30; i++) {
            short[] quietBlock = filled(8820, (short) 3000);
            normalizer.process(quietBlock, 0, quietBlock.length, SAMPLE_RATE, CHANNELS, 1.0, true);
        }
        assertTrue(normalizer.getSmoothedGain() > 1.0);

        for (int i = 0; i < 80; i++) {
            short[] quietBlock = filled(8820, (short) 3000);
            normalizer.process(quietBlock, 0, quietBlock.length, SAMPLE_RATE, CHANNELS, 1.0, false);
        }
        assertEquals(1.0, normalizer.getSmoothedGain(), 0.01);
    }

    private static short[] filled(int length, short value) {
        short[] samples = new short[length];
        java.util.Arrays.fill(samples, value);
        return samples;
    }
}
