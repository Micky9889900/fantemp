package com.frostcore.fantemp

import com.frostcore.fantemp.domain.TempStatus
import com.frostcore.fantemp.domain.classifyTemperature
import com.frostcore.fantemp.domain.computeHealthScore
import com.frostcore.fantemp.domain.formatBytes
import com.frostcore.fantemp.domain.formatFreqKhz
import com.frostcore.fantemp.domain.formatTemp
import com.frostcore.fantemp.domain.formatTempDelta
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeviceMonitorTest {
    @Test
    fun classifyTemperature_thresholds() {
        assertEquals(TempStatus.NORMAL, classifyTemperature(31.5f))
        assertEquals(TempStatus.WARM, classifyTemperature(38.0f))
        assertEquals(TempStatus.HOT, classifyTemperature(43.2f))
    }

    @Test
    fun formatTemp_celsiusAndFahrenheit() {
        assertEquals("32.0°C", formatTemp(32.0f, false))
        assertEquals("89.6°F", formatTemp(32.0f, true))
    }

    @Test
    fun formatTempDelta_hidesZero() {
        assertNull(formatTempDelta(0.02f, false))
        assertEquals("↓ 1.5°C", formatTempDelta(-1.5f, false))
        assertEquals("↑ 2.0°C", formatTempDelta(2.0f, false))
    }

    @Test
    fun healthScore_bounds() {
        assertEquals(100, computeHealthScore(31f, true, 50, 40))
        assertEquals(65, computeHealthScore(45f, true, 50, 40))
    }

    @Test
    fun formatting_bytesAndFreq() {
        assertEquals("4.0 GB", formatBytes(4L * 1024L * 1024L * 1024L))
        assertEquals("2.40 GHz", formatFreqKhz(2_400_000L))
        assertEquals("Restricted", formatFreqKhz(null))
    }
}
