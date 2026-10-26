package com.uaybalam.globehop.core

import com.uaybalam.globehop.core.airports.AirportCodec
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.airports.AirportsState
import java.io.File

/** The bundled assets, through the system properties that core/build.gradle.kts sets for tests. */
object TestData {
    val tsv: String by lazy {
        val dir = checkNotNull(System.getProperty("dataDir")) { "the dataDir system property isn't set" }
        File(dir, "airports.tsv").readText()
    }

    val index: AirportIndex by lazy { (AirportCodec.load(tsv) as AirportsState.Ready).index }

    fun airport(iata: String) = checkNotNull(index[iata]) { "$iata isn't in the bundled data" }

    /** The bundled basemap's directory (Phase 5), through the `basemapDir` system property. */
    val basemapDir: File by lazy { File(checkNotNull(System.getProperty("basemapDir")) { "the basemapDir system property isn't set" }) }
}
