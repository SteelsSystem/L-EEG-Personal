package com.example.service

import com.example.model.EegBandState

data class PressureBandCorrection(val band: String, val requested: Float, val corrected: Float)

data class PressureCheckResult<T>(val value: T, val corrections: List<PressureBandCorrection>)

object PressureBandChecks {
    private const val MIN_BAND = 0.05f
    private const val MAX_BAND = 1.0f
    private const val MAX_MAG_PRESSURE = 3.0f

    fun checkEegBands(bands: EegBandState): PressureCheckResult<EegBandState> {
        val values = listOf(
            "delta" to bands.delta,
            "theta" to bands.theta,
            "alpha" to bands.alpha,
            "beta" to bands.beta,
            "gamma" to bands.gamma,
        )
        val checked = values.map { (name, value) -> check(name, value, MIN_BAND, MAX_BAND) }
        return PressureCheckResult(
            EegBandState(
                delta = checked[0].first,
                theta = checked[1].first,
                alpha = checked[2].first,
                beta = checked[3].first,
                gamma = checked[4].first,
            ),
            checked.mapNotNull { it.second },
        )
    }

    fun checkMagPressure(value: Float, enforceRange: Boolean): PressureCheckResult<Float> {
        if (!enforceRange) return PressureCheckResult(value, emptyList())
        val (corrected, correction) = check("magPressure", value, 0.0f, MAX_MAG_PRESSURE)
        return PressureCheckResult(corrected, listOfNotNull(correction))
    }

    private fun check(
        name: String,
        value: Float,
        minimum: Float,
        maximum: Float,
    ): Pair<Float, PressureBandCorrection?> {
        val corrected = if (value.isFinite()) value.coerceIn(minimum, maximum) else minimum
        val correction = if (corrected != value) PressureBandCorrection(name, value, corrected) else null
        return corrected to correction
    }
}
