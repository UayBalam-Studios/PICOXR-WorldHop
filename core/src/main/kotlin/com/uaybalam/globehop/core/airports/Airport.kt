package com.uaybalam.globehop.core.airports

import com.uaybalam.globehop.core.math.LatLon

/** One row of airports.tsv (DATA-01). Names keep OurAirports' spelling, diacritics included (D-21). */
data class Airport(
    val iata: String,
    val icao: String,
    val tier: Tier,
    val kind: AirportKind,
    val lat: Double,
    val lon: Double,
    val name: String,
    val city: String,
    val countryCode: String,
    val countryName: String,
    val region: String,
) {
    /** The city, or the name when the city is blank (FR-01). */
    val displayCity: String get() = city.ifBlank { name }

    val latLon: LatLon get() = LatLon(lat, lon)
}
