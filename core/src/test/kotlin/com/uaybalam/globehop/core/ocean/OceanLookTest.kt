package com.uaybalam.globehop.core.ocean

import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.GlobeGeometry
import com.uaybalam.globehop.core.config.OceanConfig
import com.uaybalam.globehop.core.math.Vec3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class OceanLookTest {
    private val look = OceanConfig.TODAY

    @Test
    fun theMasks() {
        // Open water, land and the coast's blend over a texel (the graph's smoothstep(126.5, 128.5)).
        assertEquals(1.0, OceanLook.wet(100.0), 0.0)
        assertEquals(0.0, OceanLook.wet(140.0), 0.0)
        assertEquals(0.84375, OceanLook.wet(127.0), 1e-9)
        assertEquals(0.15625, OceanLook.wet(128.0), 1e-9)
        // Sea ice, bright in the imagery, isn't dark water.
        assertEquals(1.0, OceanLook.dark(0.005), 0.0)
        assertEquals(0.0, OceanLook.dark(0.4), 0.0)
    }

    @Test
    fun eachTrainFitsWholeWavesRoundTheGlobe() {
        // So its phase is the same either side of ±180°, where atan2 jumps.
        assertEquals(2 * PI * GlobeGeometry().r0M, look.circumferenceM, 1e-12)
        assertEquals(8, look.trains.size)
        for (t in look.trains) {
            assertEquals(t.toString(), Math.rint(t.cycles), t.cycles, 0.0)
            assertTrue(t.toString(), abs(t.cycles) >= 1)
        }
    }

    @Test
    fun theTradeWindsBlowWestAndTheWesterliesEast() {
        val (west, east) = look.trains.partition { !it.eastward }
        assertEquals(4, west.size)
        assertTrue(west.all { it.cycles < 0 })
        assertTrue(east.all { it.cycles > 0 })
        // The westerlies take over between about 23° and 35°.
        assertEquals(0.0, OceanLook.westerly(10.0), 0.0)
        assertEquals(1.0, OceanLook.westerly(-50.0), 0.0)
        assertTrue(OceanLook.westerly(29.0) in 0.2..0.8)
    }

    @Test
    fun theTrainsAreTheLabsAtThreeAndAHalfCentimetres() {
        // The lab's numbers on the device's Globe-level sphere: the first train 3.5 cm, each shorter by 16%.
        val first = look.trains[0]
        assertEquals(0.035, first.wavelengthM, 1e-12)
        val circumference = look.circumferenceM
        assertEquals(Math.floor(circumference * cos(PI - 0.55) / 0.035 + 0.5), first.cycles, 0.0)
        assertEquals(0.5 * circumference * sin(PI - 0.55) / 0.035, first.rows, 1e-9)
        // Its slope weights point along its direction, the amplitude's length.
        assertEquals(1.0, hypot(first.east, first.north), 0.01)
        assertEquals(sqrt2pi(0.035) * 0.25 * OceanConfig.SPEED_SCALE, first.omega, 1e-9)
        assertEquals(0.0, first.phase0, 0.0)
        assertEquals(OceanConfig.PHASE_STEP, look.trains[1].phase0, 1e-12)
    }

    private fun sqrt2pi(lambda: Double) = kotlin.math.sqrt(2 * PI / lambda)

    @Test
    fun theInputsAreTheLooksAndTheTrains() {
        val inputs = look.inputs().associateBy { it.name }
        assertEquals(10 + 3 * 8, inputs.size)
        assertEquals(look.glintStrength, (inputs.getValue(OceanLook.GLINT_STRENGTH) as OceanInput.Scalar).value, 0.0)
        assertEquals(89.0, (inputs.getValue(OceanLook.GLINT_POWER) as OceanInput.Scalar).value, 1e-9)
        assertEquals(2 * PI * look.trains[3].cycles, (inputs.getValue(OceanLook.waveU(3)) as OceanInput.Scalar).value, 1e-9)
        assertEquals(Vec3(look.trains[5].east, look.trains[5].north, 0.0), (inputs.getValue(OceanLook.waveG(5)) as OceanInput.Triple).value)
        // The normal tilts 3 × height at the steepest summed crest.
        assertEquals(3 * 0.12, look.waveSlope * look.amplitudeSum, 1e-12)
    }

    @Test
    fun theIdleSpinTwinklesCalmly() {
        // The shortest train passes the view-fixed glint under 3 Hz at the 4°/s spin, at the Globe level.
        val shortest = look.trains.minOf { it.wavelengthM }
        assertTrue(OceanLook.twinkleHz(shortest, GlobeGeometry().r0M, GlobeConfig.SPIN_DEG_PER_S) < OceanConfig.MAX_TWINKLE_HZ)
        // Fast turns fade the trains; the spin keeps them.
        assertEquals(1.0, OceanLook.waveGain(GlobeConfig.SPIN_DEG_PER_S), 0.0)
        assertEquals(0.0, OceanLook.waveGain(OceanConfig.GAIN_ZERO_DEG_S), 0.0)
    }

    @Test
    fun aParamChangesOneValue() {
        assertEquals(0.05, look.with(OceanLook.WAVE_SIZE, listOf(0.05))!!.waveSizeM, 0.0)
        assertEquals(Vec3(1.0, 0.9, 0.8), look.with(OceanLook.GLINT_COLOR, listOf(1.0, 0.9, 0.8))!!.glintColor)
        assertNull(look.with("relief", listOf(1.0)))
        assertNull(look.with(OceanLook.GLINT_SIZE, listOf(2.0)))
        assertNull(look.with(OceanLook.WAVE_SIZE, listOf(0.0)))
        assertNotNull(look.with(OceanLook.WAVE_SPEED, listOf(0.0)))
    }
}
