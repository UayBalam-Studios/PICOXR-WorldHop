package com.uaybalam.worldhop.core.globe

import com.uaybalam.worldhop.core.config.GlobeConfig
import com.uaybalam.worldhop.core.config.GlobeGeometry
import com.uaybalam.worldhop.core.config.LevelSpecs
import com.uaybalam.worldhop.core.math.GlobeMath
import com.uaybalam.worldhop.core.math.LatLon
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.acos
import kotlin.math.cos

class MarkerFadeTest {
    private val foci = listOf(LatLon(0.0, 0.0), LatLon(33.24, -117.68), LatLon(-33.9, 151.2), LatLon(69.0, 179.0), LatLon(-45.0, -60.0))

    @Test
    fun fullInsideTheInnerAngleAndGoneBeyondTheOuter() {
        for (level in 0..LevelSpecs.MAX_LEVEL) {
            assertEquals("L$level center", 1.0, MarkerFade.alpha(level, 1.0), 0.0)
            assertEquals("L$level inner", 1.0, MarkerFade.alpha(level, cos(Math.toRadians(MarkerFade.innerDeg(level) - 0.5))), 1e-12)
            assertEquals("L$level outer", 0.0, MarkerFade.alpha(level, cos(Math.toRadians(MarkerFade.outerDeg(level) + 0.5))), 1e-12)
            assertEquals("L$level back", 0.0, MarkerFade.alpha(level, -1.0), 0.0)
        }
    }

    @Test
    fun alphaFallsSteadilyAcrossTheBand() {
        for (level in 0..LevelSpecs.MAX_LEVEL) {
            var last = 1.0
            var deg = MarkerFade.innerDeg(level)
            while (deg <= MarkerFade.outerDeg(level)) {
                val alpha = MarkerFade.alpha(level, cos(Math.toRadians(deg)))
                assertTrue("L$level at $deg°: $alpha after $last", alpha <= last + 1e-12)
                last = alpha
                deg += 0.25
            }
        }
    }

    @Test
    fun pickableWhereHalfVisible() {
        for (level in 0..LevelSpecs.MAX_LEVEL) assertEquals("L$level", 0.5, MarkerFade.alpha(level, MarkerFade.pickCos(level)), 1e-12)
        // Region: full to 45.5°, gone at the rim (67.5°), so a pinch picks out to about 57.2°.
        assertEquals(57.18, Math.toDegrees(acos(MarkerFade.pickCos(1))), 0.01)
        // About 98% of the visible disc's radius at every level.
        for (level in 0..LevelSpecs.MAX_LEVEL) {
            assertEquals("L$level", 0.98, MarkerFade.discAt(level, Math.toDegrees(acos(MarkerFade.pickCos(level)))), 0.002)
        }
    }

    @Test
    fun everyLevelFadesAtTheSameSpotOnScreen() {
        // The human's red line (2026-11-17): markers full out to 90% of the visible disc's radius, then fading out by the
        // rim, "equivalent on all zoom sizes". Each level's sphere gets the angles that show there.
        for (level in 0..LevelSpecs.MAX_LEVEL) {
            assertEquals("L$level inner", GlobeConfig.FADE_INNER_DISC, MarkerFade.discAt(level, MarkerFade.innerDeg(level)), 1e-9)
            assertEquals("L$level outer", GlobeConfig.FADE_OUTER_DISC, MarkerFade.discAt(level, MarkerFade.outerDeg(level)), 1e-9)
            // Gone at the rim, where the line of sight grazes the sphere: acos(R / d).
            val r = LevelSpecs[level].surfaceRadiusM(GlobeGeometry())
            assertEquals("L$level rim", Math.toDegrees(acos(r / 1.75)), MarkerFade.outerDeg(level), 1e-6)
        }
        val expected = listOf(48.22 to 71.06, 45.46 to 67.51, 42.12 to 63.12, 38.15 to 57.78)
        for ((level, band) in expected.withIndex()) {
            assertEquals("L$level inner°", band.first, MarkerFade.innerDeg(level), 0.01)
            assertEquals("L$level outer°", band.second, MarkerFade.outerDeg(level), 0.01)
        }
    }

    @Test
    fun theOldAngleBandsDriftedOnScreen() {
        // The first build's angle bands, on screen: Region's 30° → 45° spanned 69% → 90% of its disc, Area's 20° → 30°
        // 53% → 73.3%, Close-up's 14° → 21° 42% → 60%, and the Globe level's 55° → 75° started at 95%.
        assertEquals(0.69, MarkerFade.discAt(1, 30.0), 0.01)
        assertEquals(0.90, MarkerFade.discAt(1, 45.0), 0.01)
        assertEquals(0.53, MarkerFade.discAt(2, 20.0), 0.01)
        assertEquals(0.733, MarkerFade.discAt(2, 30.0), 0.01)
        assertEquals(0.42, MarkerFade.discAt(3, 14.0), 0.01)
        assertEquals(0.60, MarkerFade.discAt(3, 21.0), 0.01)
        assertEquals(0.95, MarkerFade.discAt(0, 55.0), 0.01)
    }

    @Test
    fun anglesAndDiscFractionsRoundTrip() {
        for (level in 0..LevelSpecs.MAX_LEVEL) {
            var disc = 0.05
            while (disc < 1.0) {
                assertEquals("L$level at $disc", disc, MarkerFade.discAt(level, MarkerFade.angleForDisc(level, disc)), 1e-9)
                disc += 0.05
            }
            // The rim is where the line of sight grazes the sphere: acos(R / d).
            val r = LevelSpecs[level].surfaceRadiusM(GlobeGeometry())
            assertEquals("L$level rim", Math.toDegrees(acos(r / 1.75)), MarkerFade.angleForDisc(level, 1.0), 1e-6)
        }
    }

    @Test
    fun focusDirectionIsTheFocusInTheGlobeFrame() {
        for (focus in foci) {
            val expected = GlobeMath.unit(focus)
            val q = GlobeMath.orientation(focus)
            val dir = MarkerFade.focusDir(q)
            assertEquals("$focus x", expected.x, dir.x, 1e-12)
            assertEquals("$focus y", expected.y, dir.y, 1e-12)
            assertEquals("$focus z", expected.z, dir.z, 1e-12)

            val packed = DoubleArray(4)
            GlobeMath.orientationInto(focus.lat, focus.lon, packed)
            val out = DoubleArray(3)
            MarkerFade.focusDirInto(packed, out)
            assertEquals("$focus into x", expected.x, out[0], 1e-12)
            assertEquals("$focus into y", expected.y, out[1], 1e-12)
            assertEquals("$focus into z", expected.z, out[2], 1e-12)
        }
    }

    @Test
    fun smoothstepMatchesGlsl() {
        assertEquals(0.0, MarkerFade.smoothstep(0.2, 0.8, 0.1), 0.0)
        assertEquals(1.0, MarkerFade.smoothstep(0.2, 0.8, 0.9), 0.0)
        assertEquals(0.5, MarkerFade.smoothstep(0.2, 0.8, 0.5), 1e-12)
        assertEquals(0.15625, MarkerFade.smoothstep(0.0, 1.0, 0.25), 1e-12)
    }
}
