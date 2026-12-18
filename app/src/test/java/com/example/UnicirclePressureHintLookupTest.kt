package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.service.PressureHintLookupResult
import com.example.service.UnicirclePressureHintLookup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class UnicirclePressureHintLookupTest {

    @Test
    fun `known symbolic state returns its local hint`() {
        assertEquals(
            PressureHintLookupResult.Found(
                symbol = UnicirclePressureHintLookup.DEFAULT_SYMBOL,
                hint = UnicirclePressureHintLookup.DEFAULT_HINT
            ),
            UnicirclePressureHintLookup.lookup(" 1++ ")
        )
    }

    @Test
    fun `retro hunt symbol returns its local hint`() {
        assertEquals(
            PressureHintLookupResult.Found(
                symbol = UnicirclePressureHintLookup.RETRO_HUNT_SYMBOL,
                hint = UnicirclePressureHintLookup.RETRO_HUNT_HINT
            ),
            UnicirclePressureHintLookup.lookup("Retro 7 Hunt")
        )
    }

    @Test
    fun `unknown symbol has no fallback hint`() {
        assertEquals(
            PressureHintLookupResult.Unknown("9++"),
            UnicirclePressureHintLookup.lookup(" 9++ ")
        )
    }

    @Test
    fun `standalone html profiler exposes the same local lookup entry`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val html = context.assets.open("webgl_stress_tester_glsl_profiler_time_c9677a6f.html")
            .bufferedReader()
            .use { it.readText() }

        assertTrue(html.contains("['${UnicirclePressureHintLookup.DEFAULT_SYMBOL}', '${UnicirclePressureHintLookup.DEFAULT_HINT}']"))
        assertTrue(html.contains("['${UnicirclePressureHintLookup.RETRO_HUNT_SYMBOL}', '${UnicirclePressureHintLookup.RETRO_HUNT_HINT}']"))
        assertTrue(html.contains("NO HINT FOR"))
    }
}
