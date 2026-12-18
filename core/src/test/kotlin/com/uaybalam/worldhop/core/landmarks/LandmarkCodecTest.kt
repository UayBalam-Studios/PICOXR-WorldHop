package com.uaybalam.worldhop.core.landmarks

import com.uaybalam.worldhop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LandmarkCodecTest {
    private fun manifest(landmark: String = NEEDLE, iata: String = "SEA", version: Int = 1) =
        """{"version":$version,"destinations":{"$iata":[$landmark]}}"""

    private fun errors(text: String): List<String> = (LandmarkCodec.decode(text) as LandmarkManifest.Invalid).errors

    @Test
    fun theSpaceNeedle() {
        val catalog = (LandmarkCodec.decode(manifest()) as LandmarkManifest.Ok).catalog
        val needle = catalog.forDestination("SEA").single()
        assertEquals("space-needle", needle.id)
        assertEquals("Space Needle", needle.name)
        assertEquals("models/SpaceNeedle.glb", needle.model)
        assertEquals(2.0, needle.heightM, 0.0)
        assertEquals(0.010846, needle.scale, 0.0)
        assertEquals(Vec3(0.9, 0.0, -3.0), needle.position)
        assertEquals(1, catalog.landmarkCount)
        assertEquals(emptyList<Landmark>(), catalog.forDestination("LAX"))
        assertEquals(emptyList<Landmark>(), catalog.forDestination(null))
    }

    @Test
    fun destinationsKeepTheManifestsOrder() {
        val text = """{"version":1,"destinations":{"TIJ":[${NEEDLE.replace("space-needle", "arch")}],"SEA":[$NEEDLE]}}"""
        assertEquals(listOf("TIJ", "SEA"), (LandmarkCodec.decode(text) as LandmarkManifest.Ok).catalog.destinations.keys.toList())
    }

    @Test
    fun anEmptyManifestIsValid() {
        assertEquals(LandmarkCatalog.EMPTY, (LandmarkCodec.decode("""{"version":1,"destinations":{}}""") as LandmarkManifest.Ok).catalog)
    }

    @Test
    fun eachRuleHasItsError() {
        assertEquals(listOf("version: must be 1"), errors(manifest(version = 2)))
        assertEquals(listOf("destinations.sea: not an IATA code"), errors(manifest(iata = "sea")))
        assertEquals(listOf("destinations.SEA[0].id: not a lowercase slug"), errors(manifest(NEEDLE.replace("space-needle", "Space Needle"))))
        assertEquals(listOf("destinations.SEA[0].name: blank"), errors(manifest(NEEDLE.replace("\"Space Needle\"", "\" \""))))
        assertEquals(
            listOf("destinations.SEA[0].model: not models/<name>.glb"),
            errors(manifest(NEEDLE.replace("models/SpaceNeedle.glb", "../SpaceNeedle.glb"))),
        )
        assertEquals(listOf("destinations.SEA[0].heightM: not within 0.05..500.0"), errors(manifest(NEEDLE.replace("\"heightM\":2.0", "\"heightM\":0.01"))))
        assertEquals(listOf("destinations.SEA[0].scale: not above 0"), errors(manifest(NEEDLE.replace("0.010846", "0"))))
        assertEquals(listOf("destinations.SEA[0].position: not [x, y, z]"), errors(manifest(NEEDLE.replace("[0.9,0.0,-3.0]", "[0.9,0.0]"))))
        assertEquals(listOf("destinations.SEA[0].position: beyond 300.0 m"), errors(manifest(NEEDLE.replace("-3.0]", "-301.0]"))))
    }

    @Test
    fun missingNumbersAndRepeatedIdsAndTooManyLandmarks() {
        val noHeight = NEEDLE.replace("\"heightM\":2.0,", "")
        assertEquals(listOf("destinations.SEA[0].heightM: not within 0.05..500.0"), errors(manifest(noHeight)))
        val twice = """{"version":1,"destinations":{"SEA":[$NEEDLE,$NEEDLE]}}"""
        assertEquals(listOf("destinations.SEA[1].id: used twice"), errors(twice))
        val seven = (1..7).joinToString(",") { NEEDLE.replace("space-needle", "needle-$it") }
        assertEquals(listOf("destinations.SEA: more than 6 landmarks"), errors("""{"version":1,"destinations":{"SEA":[$seven]}}"""))
    }

    @Test
    fun notJsonIsCorrupt() {
        assertEquals(listOf("json"), errors("{not json"))
        assertEquals(listOf("json"), errors("""{"version":1,"destinations":{"SEA":[{"heightM":"tall"}]}}"""))
    }

    @Test
    fun yawTurnsAboutUp() {
        // +90° about +y turns "ahead" (−z) to the user's left (−x).
        val turned = Landmark("a", "A", "models/a.glb", 2.0, 1.0, Vec3(0.0, 0.0, 0.0), 90.0).rotation.rotate(Vec3(0.0, 0.0, -1.0))
        assertEquals(-1.0, turned.x, 1e-9)
        assertEquals(0.0, turned.z, 1e-9)
        assertTrue(Landmark("a", "A", "models/a.glb", 2.0, 1.0, Vec3(0.0, 0.0, 0.0), 0.0).rotation.w == 1.0)
    }

    private companion object {
        const val NEEDLE =
            """{"id":"space-needle","name":"Space Needle","model":"models/SpaceNeedle.glb","heightM":2.0,"scale":0.010846,""" +
                """"position":[0.9,0.0,-3.0],"yawDeg":0.0}"""
    }
}
