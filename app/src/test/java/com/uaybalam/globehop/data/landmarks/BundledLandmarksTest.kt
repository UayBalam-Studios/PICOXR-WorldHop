package com.uaybalam.globehop.data.landmarks

import com.uaybalam.globehop.core.config.LandmarkConfig
import com.uaybalam.globehop.core.config.ShelfConfig
import com.uaybalam.globehop.core.landmarks.LandmarkCatalog
import com.uaybalam.globehop.core.landmarks.LandmarkCodec
import com.uaybalam.globehop.core.landmarks.LandmarkManifest
import com.uaybalam.globehop.core.landmarks.LandmarkShelf
import com.uaybalam.globehop.core.landmarks.ShelfCodec
import com.uaybalam.globehop.core.landmarks.ShelfManifest
import com.uaybalam.globehop.core.landmarks.ShelfRegion
import com.uaybalam.globehop.core.landmarks.thumbFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * The manifest the app ships (D37) follows the rules, and each of its models is a glTF 2 binary in the assets. The
 * shelf's file (D43) fits the manifest, and each of its airports is in the airport data.
 */
class BundledLandmarksTest {
    private val dir = File("src/main/assets/" + LandmarkConfig.ASSET_DIR)

    private fun manifest(): LandmarkCatalog {
        val manifest = LandmarkCodec.decode(File(dir, LandmarkConfig.MANIFEST_FILE).readText())
        assertTrue(manifest.toString(), manifest is LandmarkManifest.Ok)
        return (manifest as LandmarkManifest.Ok).catalog
    }

    @Test
    fun theShippedShelf() {
        val shelf = ShelfCodec.decode(File(dir, ShelfConfig.FILE).readText(), manifest())
        assertTrue(shelf.toString(), shelf is ShelfManifest.Ok)
        val catalog = (shelf as ShelfManifest.Ok).catalog
        assertEquals(22, catalog.cities.size)
        assertEquals(56, catalog.landmarkCount)
        assertEquals(56, catalog.facts.size)
        assertEquals(listOf("seattle", "tijuana", "los-angeles"), catalog.cities.take(3).map { it.id })
        assertEquals(listOf("LAX", "BUR", "LGB", "SNA", "ONT"), catalog.city("los-angeles")!!.airports.map { it.iata })
        assertEquals("Tokyo Tower", catalog.city("tokyo")!!.lead.name)
        assertEquals("Kuala Lumpur", catalog.cityOf("KUL")!!.name)
        assertEquals(
            listOf(ShelfRegion.AMERICAS, ShelfRegion.EUROPE, ShelfRegion.ASIA, ShelfRegion.MIDDLE_EAST),
            LandmarkShelf.regions(catalog),
        )
        assertEquals(listOf(7, 5, 9, 1), LandmarkShelf.regions(catalog).map { region -> catalog.cities.count { it.region == region } })
        for (landmark in catalog.cities.flatMap { it.landmarks }) {
            val picture = File(dir, thumbFor(landmark.model))
            assertTrue("${landmark.id} has no picture at ${picture.path}", picture.isFile)
            assertEquals("${picture.name} isn't a PNG", PNG_MAGIC, ByteBuffer.wrap(picture.readBytes(), 0, 4).int)
        }
        val airports = File("src/main/assets/data/airports.tsv").readLines().drop(1).map { it.substringBefore('\t') }.toSet()
        for (city in catalog.cities) {
            for (airport in city.airports) assertTrue("${airport.iata} (${city.id}) isn't in airports.tsv", airport.iata in airports)
        }
    }

    @Test
    fun theShippedManifest() {
        val catalog = manifest()
        assertEquals("space-needle", catalog.forDestination("SEA").first().id)
        assertEquals("tijuana-arch", catalog.forDestination("TIJ").first().id)
        for (landmark in catalog.destinations.values.flatten()) {
            val model = File(dir, landmark.model)
            assertTrue("${landmark.model} is missing", model.isFile)
            val header = ByteBuffer.wrap(model.readBytes(), 0, GLB_HEADER).order(ByteOrder.LITTLE_ENDIAN)
            assertEquals("${landmark.model} isn't a glb", GLB_MAGIC, header.int)
            assertEquals("${landmark.model} isn't glTF 2", GLTF_VERSION, header.int)
            assertEquals("${landmark.model}'s length", model.length().toInt(), header.int)
        }
    }

    private companion object {
        const val GLB_HEADER = 12
        const val GLB_MAGIC = 0x46546C67 // "glTF"
        const val GLTF_VERSION = 2
        const val PNG_MAGIC = 0x89504E47.toInt() // "\u0089PNG", big-endian
    }
}
