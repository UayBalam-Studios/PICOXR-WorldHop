package com.uaybalam.worldhop.core.terrain

import com.uaybalam.worldhop.core.config.ReliefConfig
import java.util.zip.ZipFile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** GlobeSurface's polar mip bias (2026-11-26): none below POLAR_BIAS_FROM_DEG, finer toward the poles, capped. */
class PolarBiasTest {
    private val from = ReliefConfig.POLAR_BIAS_FROM_DEG
    private val max = ReliefConfig.POLAR_BIAS_MAX

    @Test
    fun noBiasAwayFromThePoles() {
        for (lat in listOf(0.0, 45.0, -60.0, 80.0, 84.9, -84.9)) assertEquals(0.0, PolarBias.at(lat, from, max), 1e-6)
    }

    @Test
    fun itCancelsTheStretchUpToItsCap() {
        // log2(cos 88° / cos 85°) = −1.32: the 1.32 mips u's stretch adds between 85° and 88°.
        assertEquals(-1.320, PolarBias.at(88.0, from, max), 0.002)
        assertEquals(-1.320, PolarBias.at(-88.0, from, max), 0.002)
        assertEquals(-max, PolarBias.at(89.5, from, max), 1e-9)
        assertEquals(-max, PolarBias.at(90.0, from, max), 1e-9)
        var last = 0.0
        for (tenth in 850..900) {
            val bias = PolarBias.at(tenth / 10.0, from, max)
            assertTrue(bias <= last + 1e-12)
            last = bias
        }
    }

    @Test
    fun theOffsetStartsItAtFromDeg() {
        // The graph's default, 3.520271, is within 2e-5 mips of it; Kotlin sets the exact value.
        assertEquals(3.520260, PolarBias.offset(85.0), 1e-6)
        assertEquals(3.520271, PolarBias.offset(85.0), 1e-4)
        assertEquals(0.0, PolarBias.offset(0.0), 1e-12)
        assertEquals(0.0, PolarBias.at(85.0, from, max), 1e-6)
    }

    @Test
    fun theGraphAndTheBundleCarryIt() {
        val graph = checkNotNull(System.getProperty("materialGraph")) { "core/build.gradle.kts passes materialGraph" }
        val text = java.io.File(graph).readText()
        assertTrue(text.contains("float inputs:polar_bias_offset = 3.520271"))
        assertTrue(text.contains("float inputs:polar_bias_min = -${max}"))
        assertTrue(text.contains("float inputs:in2 = ${PolarBias.HALF_OVER_LN2}"))
        assertTrue(text.contains("float inputs:bias.connect = </Root/GlobeSurface/PolarBias.outputs:out>"))
        val bundle = checkNotNull(System.getProperty("materialBundle")) { "core/build.gradle.kts passes materialBundle" }
        ZipFile(bundle).use { zip ->
            val infos = zip.entries().toList().filter { it.name.endsWith("shader_origin_parm_info.data") }
            val surface = infos.map { zip.getInputStream(it).readBytes().decodeToString() }.single { "wave_phase0" in it }
            assertTrue(surface.contains("polar_bias_offset"))
            assertTrue(surface.contains("polar_bias_min"))
        }
    }
}
