package com.uaybalam.globehop.core.math

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt

/** Distance units (D-22): miles where the locale country is US, GB, LR or MM, kilometers elsewhere. */
enum class DistanceUnit(val symbol: String) {
    KM("km"),
    MI("mi"),
    ;

    companion object {
        private val MILE_COUNTRIES = setOf("US", "GB", "LR", "MM")

        fun forCountry(countryCode: String?): DistanceUnit =
            if (countryCode.orEmpty().uppercase(Locale.ROOT) in MILE_COUNTRIES) MI else KM
    }
}

/** Great-circle distances on a spherical Earth, and how they're shown (FR-22). */
object Geo {
    const val KM_PER_MI = 1.609344

    /** Haversine distance with R = 6371.0088 km. */
    fun distanceKm(a: LatLon, b: LatLon): Double {
        val phi1 = Math.toRadians(a.lat)
        val phi2 = Math.toRadians(b.lat)
        val dPhi = phi2 - phi1
        val dLambda = Math.toRadians(b.lon - a.lon)
        val h = sin(dPhi / 2).squared() + cos(phi1) * cos(phi2) * sin(dLambda / 2).squared()
        return 2 * GlobeMath.EARTH_RADIUS_KM * asin(min(1.0, sqrt(h)))
    }

    /** The distance in [unit], rounded to an integer with the locale's grouping: "3,235". */
    fun formatNumber(km: Double, unit: DistanceUnit, locale: Locale): String {
        val value = if (unit == DistanceUnit.MI) km / KM_PER_MI else km
        return NumberFormat.getIntegerInstance(locale).format(value.roundToLong())
    }

    /** "3,235 km" or "2,010 mi". */
    fun format(km: Double, unit: DistanceUnit, locale: Locale): String = formatNumber(km, unit, locale) + " " + unit.symbol

    private fun Double.squared() = this * this
}
