package com.uaybalam.globehop.data.landmarks

import com.uaybalam.globehop.core.config.LandmarkConfig
import com.uaybalam.globehop.core.landmarks.LandmarkCodec
import com.uaybalam.globehop.core.landmarks.LandmarkManifest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** The manifest the app ships (D37) follows the rules, and each of its models is a glTF 2 binary in the assets. */
class BundledLandmarksTest {
    private val dir = File("src/main/assets/" + LandmarkConfig.ASSET_DIR)

    @Test
    fun theShippedManifest() {
        val manifest = LandmarkCodec.decode(File(dir, LandmarkConfig.MANIFEST_FILE).readText())
        assertTrue(manifest.toString(), manifest is LandmarkManifest.Ok)
        val catalog = (manifest as LandmarkManifest.Ok).catalog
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
    }
}
