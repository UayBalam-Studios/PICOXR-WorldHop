package com.uaybalam.worldhop.core.math

/** Easing curves for fly-to and fades (FR-11, SP-10). [t] is clamped to 0…1. */
object Easing {
    fun easeInOutCubic(t: Double): Double {
        val x = t.coerceIn(0.0, 1.0)
        return if (x < 0.5) 4 * x * x * x else 1 - Math.pow(-2 * x + 2, 3.0) / 2
    }
}
