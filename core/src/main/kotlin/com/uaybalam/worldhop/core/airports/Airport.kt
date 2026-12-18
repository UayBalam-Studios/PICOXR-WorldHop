package com.uaybalam.worldhop.core.airports

import com.uaybalam.worldhop.core.l10n.CountryNames
import com.uaybalam.worldhop.core.l10n.UiLanguage
import com.uaybalam.worldhop.core.math.LatLon

/**
 * One row of airports.tsv (DATA-01). Names keep OurAirports' spelling, diacritics included (D-21). Since D59 an
 * airport may have its Chinese names ([local]), which the search reads in either language and the UI shows in Chinese.
 */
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
    val local: LocalName? = null,
) {
    /** The city, or the name when the city is blank (FR-01). */
    val displayCity: String get() = city.ifBlank { name }

    /** The city as the UI shows it in [language] (D59): the Chinese one in Chinese when there is one. */
    fun cityIn(language: UiLanguage): String = (if (language.cjk) local?.displayCity else null) ?: displayCity

    /** The airport's name as the UI shows it in [language]. */
    fun nameIn(language: UiLanguage): String = (if (language.cjk) local?.name else null) ?: name

    /** The country's name as the UI shows it in [language]. */
    fun countryIn(language: UiLanguage): String = (if (language.cjk) CountryNames.zh(countryCode) else null) ?: countryName

    val latLon: LatLon get() = LatLon(lat, lon)
}
