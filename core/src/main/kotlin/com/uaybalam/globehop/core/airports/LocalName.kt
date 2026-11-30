package com.uaybalam.globehop.core.airports

/**
 * An airport's names in Simplified Chinese (D59), from `airports.zh-Hans.tsv`: the city it's shown under, its own
 * name, and other cities it serves (Narita's 东京). The airport search reads them in either language; the UI shows
 * them only in Chinese.
 */
data class LocalName(val city: String, val name: String, val aliases: List<String> = emptyList()) {
    /** The city, or the name when the city is blank, as [Airport.displayCity] is. */
    val displayCity: String get() = city.ifBlank { name }
}

/**
 * Reads `airports.zh-Hans.tsv` (D59): one header line, then `iata`, `city`, `name` and `aliases` (separated by `|`) per
 * airport. A row is valid when its code matches `^[A-Z]{3}$` and hasn't been seen, and its name isn't blank; invalid
 * rows are skipped and counted. `tools/build_airports.py --zh-names` writes it.
 */
object AirportNamesCodec {
    val HEADER = listOf("iata", "city", "name", "aliases")

    const val ALIAS_SEPARATOR = '|'

    private val IATA = Regex("^[A-Z]{3}$")

    /** The valid rows by code, and how many rows were skipped. */
    class Decoded(val names: Map<String, LocalName>, val skipped: Int)

    /** Null when the header line is wrong. */
    fun decode(text: String): Decoded? {
        val lines = text.split('\n')
        if (lines.first().split('\t') != HEADER) return null
        val names = LinkedHashMap<String, LocalName>(lines.size * 2)
        var skipped = 0
        for (i in 1 until lines.size) {
            if (i == lines.lastIndex && lines[i].isEmpty()) break
            val c = lines[i].split('\t')
            val valid = c.size == HEADER.size && IATA.matches(c[0]) && c[2].isNotBlank() && c[0] !in names
            if (!valid) {
                skipped++
                continue
            }
            val aliases = c[3].split(ALIAS_SEPARATOR).map { it.trim() }.filter { it.isNotEmpty() }
            names[c[0]] = LocalName(city = c[1].trim(), name = c[2].trim(), aliases = aliases)
        }
        return Decoded(names, skipped)
    }

    /** [index] with each airport's Chinese names from [names]; airports without any keep none. */
    fun apply(index: AirportIndex, names: Map<String, LocalName>): AirportIndex =
        if (names.isEmpty()) index else AirportIndex(index.airports.map { it.copy(local = names[it.iata]) })
}
