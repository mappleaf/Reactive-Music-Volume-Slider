package com.mappleaf.rmvs;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class VolumeMappingTest {
    @Test
    void mapsSliderEndpointsAndMidpointToGainValues() {
        assertEquals(0.0, VolumeMapping.toGain(0.0), 0.0);
        assertEquals(1.0, VolumeMapping.toGain(0.5), 0.0);
        assertEquals(3.0, VolumeMapping.toGain(1.0), 0.0);
    }

    @Test
    void mapsGainValuesBackToSliderPositions() {
        assertEquals(0.0, VolumeMapping.toPosition(0.0), 0.0);
        assertEquals(0.5, VolumeMapping.toPosition(1.0), 0.0);
        assertEquals(1.0, VolumeMapping.toPosition(3.0), 0.0);
    }

    @Test
    void mappingFunctionsAreInversesAcrossBothSegments() {
        for (double gain : new double[]{0.0, 0.3, 1.0, 1.5, 2.2, 3.0}) {
            assertEquals(gain, VolumeMapping.toGain(VolumeMapping.toPosition(gain)), 1.0e-12);
        }
    }
}
