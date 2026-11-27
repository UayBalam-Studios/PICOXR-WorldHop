package com.uaybalam.globehop.core.companion.quota

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HeadsetIdTest {
    @Test
    fun hashesTheAndroidIdIntoTheGatesFormat() {
        val id = HeadsetId.of("a1b2c3d4e5f60718")!!
        assertEquals(64, id.length)
        assertTrue(HeadsetId.valid(id))
        assertFalse(id.contains("a1b2c3d4e5f60718"))
    }

    @Test
    fun theSameHeadsetAlwaysGetsTheSameId() {
        assertEquals(HeadsetId.of("A1B2C3D4E5F60718"), HeadsetId.of(" a1b2c3d4e5f60718 "))
        assertNotEquals(HeadsetId.of("a1b2c3d4e5f60718"), HeadsetId.of("a1b2c3d4e5f60719"))
    }

    @Test
    fun refusesNoIdAndTheSharedOne() {
        assertNull(HeadsetId.of(null))
        assertNull(HeadsetId.of("  "))
        assertNull(HeadsetId.of("9774d56d682e549c"))
    }

    @Test
    fun validChecksTheHeader() {
        assertFalse(HeadsetId.valid("abc"))
        assertFalse(HeadsetId.valid("G".repeat(64)))
        assertFalse(HeadsetId.valid("A".repeat(64)))
        assertTrue(HeadsetId.valid("0".repeat(64)))
    }

    @Test
    fun theGateUrlMustBeHttps() {
        assertEquals("https://chupi-gate.example.workers.dev", GateUrl.parse(" https://chupi-gate.example.workers.dev/ "))
        assertEquals("https://example.com/gate", GateUrl.parse("https://example.com/gate"))
        assertNull(GateUrl.parse(""))
        assertNull(GateUrl.parse("http://chupi-gate.example.workers.dev"))
        assertNull(GateUrl.parse("https://"))
        assertNull(GateUrl.parse("https://user@example.com"))
        assertNull(GateUrl.parse("https://example.com/?x=1"))
        assertNull(GateUrl.parse("https://example.com/#x"))
        assertNull(GateUrl.parse("not a url"))
    }
}
