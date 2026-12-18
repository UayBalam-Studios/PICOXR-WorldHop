package com.uaybalam.worldhop.core

import com.uaybalam.worldhop.core.airports.AirportCodec
import com.uaybalam.worldhop.core.airports.AirportIndex
import com.uaybalam.worldhop.core.airports.AirportsState
import com.uaybalam.worldhop.core.terrain.HeightField
import java.io.File
import javax.imageio.ImageIO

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

    /** The bundled terrain's world grid (D45, terrain/t0.png), read with ImageIO. */
    val terrainWorld: HeightField by lazy {
        val image = ImageIO.read(File(basemapDir, "terrain/t0.png"))
        val raster = image.raster
        val codes = ByteArray(image.width * image.height) { raster.getSample(it % image.width, it / image.width, 0).toByte() }
        HeightField.world(codes, image.width, image.height)
    }
}
