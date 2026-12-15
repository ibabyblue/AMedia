package com.ibabyblue.amedia.preload

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class AMediaStreamingBufferConfigurationTest {
    @Test fun defaultStartAndResumeThresholdsMatchMedia3() {
        val buffer = AMediaStreamingBufferConfiguration(3_000, 8_000)
        assertEquals(1_000, buffer.playbackBufferMillis)
        assertEquals(2_000, buffer.rebufferMillis)
    }

    @Test fun acceptsEqualBoundsAndZeroThresholds() {
        AMediaStreamingBufferConfiguration(2_000, 2_000)
        AMediaStreamingBufferConfiguration(0, 0, 0, 0)
    }

    @Test fun invalidThresholdsFailBeforeCreatingPlayerOrAcquiringCache() {
        listOf(
            { AMediaStreamingBufferConfiguration(1_000, 8_000) },
            { AMediaStreamingBufferConfiguration(3_000, 2_999) },
            { AMediaStreamingBufferConfiguration(3_000, 8_000, -1, 0) },
            { AMediaStreamingBufferConfiguration(3_000, 8_000, 0, -1) },
            { AMediaStreamingBufferConfiguration(3_000, 8_000, 3_001, 0) },
            { AMediaStreamingBufferConfiguration(3_000, 8_000, 0, 3_001) },
        ).forEach { create -> assertThrows(IllegalArgumentException::class.java) { create() } }
    }
}
