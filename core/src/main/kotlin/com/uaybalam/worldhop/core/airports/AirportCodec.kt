package com.uaybalam.worldhop.core.airports

import com.uaybalam.worldhop.core.config.AirportConfig

/**
 * Reads airports.tsv (DATA-01, FR-01): one header line, then one row of exactly 11 tab-separated columns per airport.
 * A row is valid when its IATA code matches `^[A-Z]{3}$` and hasn't been seen, its tier is 1..3, its kind is one of
 * L/M/S/W/H, and its latitude and longitude are in range. Invalid rows are skipped and counted.
 */
object AirportCodec {
    val HEADER =
        listOf("iata", "icao", "tier", "kind", "lat", "lon", "name", "city", "country_code", "country_name", "region")

    private val IATA = Regex("^[A-Z]{3}$")

    /** The valid rows in file order, and how many rows were skipped. */
    class Decoded(val airports: List<Airport>, val skipped: Int)

    /** Null when the header line is wrong. */
    fun decode(text: String): Decoded? {
        val lines = text.split('\n')
        if (lines.first().split('\t') != HEADER) return null
        val airports = ArrayList<Airport>(lines.size)
        val seen = HashSet<String>(lines.size * 2)
        var skipped = 0
        for (i in 1 until lines.size) {
            // The file ends with a newline, which leaves one empty string after the last row.
            if (i == lines.lastIndex && lines[i].isEmpty()) break
            val airport = parse(lines[i])
            if (airport == null || !seen.add(airport.iata)) {
                skipped++
            } else {
                airports += airport
            }
        }
        return Decoded(airports, skipped)
    }

    /** [decode] plus FR-01's failure rules: a wrong header, or fewer than [minValid] valid rows. */
    fun load(text: String, minValid: Int = AirportConfig.MIN_VALID_AIRPORTS): AirportsState {
        val decoded = decode(text) ?: return AirportsState.Failed(AirportsFailure.BAD_HEADER)
        if (decoded.airports.size < minValid) return AirportsState.Failed(AirportsFailure.TOO_FEW_ROWS)
        return AirportsState.Ready(AirportIndex(decoded.airports), decoded.skipped)
    }

    private fun parse(line: String): Airport? {
        val c = line.split('\t')
        if (c.size != HEADER.size || !IATA.matches(c[0])) return null
        val tier = c[2].toIntOrNull()?.let(Tier::fromNumber) ?: return null
        val kind = AirportKind.fromCode(c[3]) ?: return null
        val lat = c[4].toDoubleOrNull()?.takeIf { it in -90.0..90.0 } ?: return null
        val lon = c[5].toDoubleOrNull()?.takeIf { it in -180.0..180.0 } ?: return null
        return Airport(
            iata = c[0],
            icao = c[1],
            tier = tier,
            kind = kind,
            lat = lat,
            lon = lon,
            name = c[6],
            city = c[7],
            countryCode = c[8],
            countryName = c[9],
            region = c[10],
        )
    }
}
