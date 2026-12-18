package com.uaybalam.worldhop.core.airports

import com.uaybalam.worldhop.core.math.GlobeMath

/**
 * The loaded airports (FR-01): sorted by IATA, a map by IATA, one list per tier, and each airport's globe-frame unit
 * vector n(φ, λ) (FR-09) as x, y, z floats in the same sorted order, for the dot meshes and picking.
 */
class AirportIndex(airports: List<Airport>) {
    val airports: List<Airport> = airports.sortedBy { it.iata }
    val byIata: Map<String, Airport> = this.airports.associateBy { it.iata }
    private val positions: Map<String, Int> = this.airports.withIndex().associate { (i, a) -> a.iata to i }
    private val tiers: Map<Tier, List<Airport>> = Tier.entries.associateWith { t -> this.airports.filter { it.tier == t } }

    /** x, y, z of airport i at 3i, 3i + 1, 3i + 2. */
    val units: FloatArray =
        FloatArray(this.airports.size * AXES).also { units ->
            this.airports.forEachIndexed { i, airport ->
                val n = GlobeMath.unit(airport.lat, airport.lon)
                units[AXES * i] = n.x.toFloat()
                units[AXES * i + 1] = n.y.toFloat()
                units[AXES * i + 2] = n.z.toFloat()
            }
        }

    val size: Int get() = airports.size

    operator fun get(iata: String): Airport? = byIata[iata]

    fun tier(tier: Tier): List<Airport> = tiers.getValue(tier)

    /** The airport's position in [airports] and [units], or −1. */
    fun indexOf(iata: String): Int = positions[iata] ?: -1

    private companion object {
        const val AXES = 3
    }
}
