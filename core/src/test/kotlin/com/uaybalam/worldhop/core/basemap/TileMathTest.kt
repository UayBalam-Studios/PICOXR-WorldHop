package com.uaybalam.worldhop.core.basemap

import org.junit.Assert.assertEquals
import org.junit.Test

class TileMathTest {
    @Test
    fun assetPaths() {
        assertEquals("basemap/t0/west.jpg", TileMath.hemispherePath("west"))
        assertEquals("basemap/terrain/t0.png", TileMath.terrainWorldPath())
        assertEquals("basemap/sharp/earth.ktx", TileMath.sharpPath("sharp/earth.ktx"))
    }
}
