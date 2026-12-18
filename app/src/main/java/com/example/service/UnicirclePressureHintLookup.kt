package com.example.service

sealed interface PressureHintLookupResult {
    data class Found(val symbol: String, val hint: String) : PressureHintLookupResult
    data class Unknown(val symbol: String) : PressureHintLookupResult
}

object UnicirclePressureHintLookup {
    const val DEFAULT_SYMBOL = "1++"
    const val DEFAULT_HINT =
        "Symbolic pressure label only; no numeric threshold or automatic pressure change."

    const val RETRO_HUNT_SYMBOL = "Retro 7 Hunt"
    const val RETRO_HUNT_HINT = "A7:;retro axiom"

    private val hints = mapOf(
        DEFAULT_SYMBOL to DEFAULT_HINT,
        RETRO_HUNT_SYMBOL to RETRO_HUNT_HINT
    )

    fun lookup(input: String): PressureHintLookupResult {
        val symbol = input.trim()
        val hint = hints[symbol]
        return if (hint == null) {
            PressureHintLookupResult.Unknown(symbol)
        } else {
            PressureHintLookupResult.Found(symbol, hint)
        }
    }
}
