package com.example

import com.example.model.EegBandState
import com.example.service.PressureBandChecks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PressureBandChecksTest {
    @Test
    fun checksAllBandsInOnePassAndReturnsEveryCorrection() {
        val result = PressureBandChecks.checkEegBands(
            EegBandState(delta = -1f, theta = 0.5f, alpha = 1.4f, beta = Float.NaN, gamma = 0.8f)
        )

        assertEquals(EegBandState(delta = 0.05f, theta = 0.5f, alpha = 1f, beta = 0.05f, gamma = 0.8f), result.value)
        assertEquals(listOf("delta", "alpha", "beta"), result.corrections.map { it.band })
        assertTrue(result.corrections.any { it.band == "beta" && it.requested.isNaN() && it.corrected == 0.05f })
    }

    @Test
    fun enforcesMagPressureOnlyWhenContinuityInterlockIsEnabled() {
        val unchecked = PressureBandChecks.checkMagPressure(4f, enforceRange = false)
        val checked = PressureBandChecks.checkMagPressure(4f, enforceRange = true)

        assertEquals(4f, unchecked.value, 0f)
        assertTrue(unchecked.corrections.isEmpty())
        assertEquals(3f, checked.value, 0f)
        assertEquals("magPressure", checked.corrections.single().band)
        assertFalse(checked.corrections.isEmpty())
    }
}
