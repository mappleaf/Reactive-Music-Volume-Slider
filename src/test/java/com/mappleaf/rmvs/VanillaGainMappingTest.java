package com.mappleaf.rmvs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class VanillaGainMappingTest {
    private static final double GAIN = 0.8;
    private static final double QUIET = 0.9;
    private static final double DUCK = 0.7;
    private static final double INTERNAL_DB = -50.0 + 50.0 * GAIN * QUIET * DUCK;

    @Test
    void zeroVanillaVolumeMapsToSafeMinimum() {
        assertEquals(-80.0, VanillaGainMapping.toDecibels(0.0, GAIN, QUIET, DUCK), 0.0);
    }

    @Test
    void fullVanillaVolumePreservesReactiveMusicInternalGain() {
        assertEquals(INTERNAL_DB, VanillaGainMapping.toDecibels(1.0, GAIN, QUIET, DUCK), 1.0e-12);
    }

    @Test
    void halfVanillaVolumeUsesLinearDbConversion() {
        assertEquals(INTERNAL_DB + 20.0 * Math.log10(0.5),
            VanillaGainMapping.toDecibels(0.5, GAIN, QUIET, DUCK), 1.0e-12);
    }

    @Test
    void clampsOutputToSafeDecibelRange() {
        assertEquals(0.0, VanillaGainMapping.toDecibels(2.0, 1.0, 1.0, 1.0), 0.0);
        assertEquals(-80.0, VanillaGainMapping.toDecibels(0.01, 0.0, 0.0, 0.0), 0.0);
        assertEquals(-80.0, VanillaGainMapping.toDecibels(-1.0, GAIN, QUIET, DUCK), 0.0);
    }

    @Test
    void nonFiniteInputsFailSafeToMinimum() {
        assertEquals(-80.0, VanillaGainMapping.toDecibels(Double.NaN, GAIN, QUIET, DUCK), 0.0);
        assertEquals(-80.0, VanillaGainMapping.toDecibels(1.0, Double.POSITIVE_INFINITY, QUIET, DUCK), 0.0);
        assertEquals(-80.0, VanillaGainMapping.toDecibels(1.0, GAIN, Double.NaN, DUCK), 0.0);
        assertEquals(-80.0, VanillaGainMapping.toDecibels(1.0, GAIN, QUIET, Double.NEGATIVE_INFINITY), 0.0);
    }
}
