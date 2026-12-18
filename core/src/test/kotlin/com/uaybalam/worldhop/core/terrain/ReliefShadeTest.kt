package com.uaybalam.worldhop.core.terrain

import com.uaybalam.worldhop.core.config.ReliefConfig
import org.junit.Assert.assertEquals
import org.junit.Test

class ReliefShadeTest {
    private val shade = ReliefShade()

    @Test
    fun eachLevelAndSource() {
        // The sharp relief per level (D48); t0's one strength at every level, as the base globe had it.
        for (level in 0..3) {
            assertEquals(ReliefConfig.SHADE_SHARP[level], shade.at(level, sharp = true), 0.0)
            assertEquals(ReliefConfig.SHADE_WORLD, shade.at(level, sharp = false), 0.0)
        }
        // Region, Area and Close-up keep their detail patches' strengths: the same t1 resolution.
        assertEquals(62.5, shade.at(1, sharp = true), 0.0)
        assertEquals(50.0, shade.at(3, sharp = true), 0.0)
    }

    @Test
    fun itEasesAlongTheGrowth() {
        assertEquals(shade.at(0, true), shade.during(0, 3, 0.0, sharp = true), 0.0)
        assertEquals(shade.at(3, true), shade.during(0, 3, 1.0, sharp = true), 0.0)
        assertEquals((shade.at(0, true) + shade.at(3, true)) / 2, shade.during(0, 3, 0.5, sharp = true), 1e-12)
        // Out of range clamps; an instant change is progress 1.
        assertEquals(shade.at(3, true), shade.during(0, 3, 2.0, sharp = true), 0.0)
        assertEquals(shade.at(0, true), shade.during(0, 3, -1.0, sharp = true), 0.0)
        // t0's strength doesn't change with the level.
        assertEquals(ReliefConfig.SHADE_WORLD, shade.during(0, 3, 0.5, sharp = false), 0.0)
    }

    @Test
    fun debugTuningChangesOneLevel() {
        val tuned = ReliefShade()
        tuned.perLevel[0] = 90.0
        assertEquals(90.0, tuned.at(0, true), 0.0)
        assertEquals(ReliefConfig.SHADE_SHARP[0], ReliefShade().at(0, true), 0.0)
    }
}
