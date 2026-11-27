package com.uaybalam.globehop.core.companion.quota

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class QuotaCodecTest {
    private fun contract(name: String): String {
        val dir = System.getProperty("gateContract") ?: error("gateContract isn't set (core/build.gradle.kts)")
        return File(dir, name).readText()
    }

    @Test
    fun readsTheGatesAnswerForANewHeadset() {
        val a = QuotaCodec.decode(contract("quota_fresh.json"))!!
        assertTrue(a.open)
        assertEquals(3, a.limit)
        assertEquals(86_400_000L, a.windowMs)
        assertEquals(0, a.used)
        assertEquals(3, a.left)
        assertNull(a.nextFreeAtMs)
        assertNull(a.waitMs)
        assertFalse(a.paused)
    }

    @Test
    fun readsEveryContractAnswer() {
        val two = QuotaCodec.decode(contract("quota_two_left.json"))!!
        assertEquals(2, two.left)
        assertEquals(22 * 3_600_000L, two.waitMs)
        val usedUp = QuotaCodec.decode(contract("quota_used_up.json"))!!
        assertEquals(0, usedUp.left)
        assertEquals((5 * 60 + 13) * 60_000L, usedUp.waitMs)
        assertTrue(QuotaCodec.decode(contract("quota_paused.json"))!!.paused)
    }

    @Test
    fun readsTheGatesRefusals() {
        assertEquals(GateError.NOT_OPEN, GateError.of(contract("error_not_open.json")))
        assertEquals(GateError.USED_UP, GateError.of(contract("error_used_up.json")))
        assertEquals(GateError.PAUSED, GateError.of(contract("error_paused.json")))
        assertEquals(GateError.BAD_HEADSET, GateError.of(contract("error_bad_headset.json")))
        assertNull(GateError.of("""{"error":"something_new"}"""))
        assertNull(GateError.of("<html>502</html>"))
    }

    @Test
    fun refusesAnAnswerThatBreaksARule() {
        val good = contract("quota_used_up.json").trim()
        assertNotNull(QuotaCodec.decode(good))
        val broken =
            listOf(
                good.replace("\"version\":1", "\"version\":2"),
                good.replace("\"left\":0", "\"left\":1"), // left must be max(0, limit - used)
                good.replace("\"limit\":3", "\"limit\":0"),
                good.replace("\"limit\":3", "\"limit\":\"3\""),
                good.replace("\"window_ms\":86400000", "\"window_ms\":1000"),
                good.replace("\"next_free_at\":1795718780000", "\"next_free_at\":null"), // used > 0 needs a next
                good.replace("\"next_free_at\":1795718780000", "\"next_free_at\":1795600000000"), // before now
                good.replace("\"next_free_at\":1795718780000", "\"next_free_at\":1795900000000"), // past a window
                good.replace("\"open\":true", "\"open\":\"true\""),
                good.replace(",\"paused\":false", ""),
                good.replace("\"now\":1795700000000", "\"now\":0"),
                "[]",
                "not json",
            )
        for (text in broken) assertNull(text, QuotaCodec.decode(text))
        val fresh = contract("quota_fresh.json").trim()
        assertNull(QuotaCodec.decode(fresh.replace("\"next_free_at\":null", "\"next_free_at\":1795710000000")))
    }

    @Test
    fun aLimitLoweredBelowWhatsCountedReadsAsUsedUp() {
        val text = """{"version":1,"open":true,"limit":2,"window_ms":86400000,"used":3,"left":0,"now":1000,"next_free_at":5000,"paused":false}"""
        assertEquals(0, QuotaCodec.decode(text)!!.left)
    }

    @Test
    fun ignoresFieldsAddedLater() {
        val text = contract("quota_fresh.json").trim().replace("}", ",\"note\":\"x\"}")
        assertNotNull(QuotaCodec.decode(text))
    }
}
