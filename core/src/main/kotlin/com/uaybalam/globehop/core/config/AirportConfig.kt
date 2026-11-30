package com.uaybalam.globehop.core.config

/** Airport data (FR-01, DATA-01, D-04). Refreshing the snapshot updates these and the tests (§6.3). */
object AirportConfig {
    const val TSV_ASSET = "data/airports.tsv"
    const val META_ASSET = "data/airports_meta.json"

    /** Airports' names in Simplified Chinese (D59), from Wikidata through tools/build_airports.py --zh-names. */
    const val ZH_NAMES_ASSET = "data/airports.zh-Hans.tsv"

    /** Fewer valid rows than this fails the load (F6). */
    const val MIN_VALID_AIRPORTS = 1000

    /** The bundled OurAirports snapshot. */
    const val SNAPSHOT_COMMIT = "b529623d2a0b09a9be78d37fc7a7a5e1e16e3451"
    const val SNAPSHOT_DATE = "2026-10-22"
}
