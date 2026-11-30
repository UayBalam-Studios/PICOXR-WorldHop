package com.uaybalam.globehop.core.keys

import com.uaybalam.globehop.core.keys.ApiKeyText.Normalized
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Typed and pasted keys (D60): trimmed, then refused unless they're printable ASCII of a sensible length. Made-up keys. */
class ApiKeyTextTest {
    private val serp = "a".repeat(64)
    private val claude = "sk-ant-api03-" + "b".repeat(80)

    private fun ok(kind: ApiKind, raw: String): Normalized.Ok = ApiKeyText.normalize(kind, raw) as Normalized.Ok

    private fun refused(kind: ApiKind, raw: String): KeyRefusal = (ApiKeyText.normalize(kind, raw) as Normalized.Refused).reason

    @Test
    fun aPastedKeyLosesTheSpaceAndLineBreaksAroundIt() {
        assertEquals(serp, ok(ApiKind.SERPAPI, "  $serp\n").key)
        assertEquals(serp, ok(ApiKind.SERPAPI, "\t$serp\r\n").key)
        assertEquals(serp, ok(ApiKind.SERPAPI, " $serp ").key)
    }

    @Test
    fun oneLayerOfQuotesComesOff() {
        assertEquals(serp, ok(ApiKind.SERPAPI, "\"$serp\"").key)
        assertEquals(serp, ok(ApiKind.SERPAPI, "'$serp'").key)
        assertEquals(serp, ok(ApiKind.SERPAPI, " `$serp` ").key)
        assertEquals(serp, ok(ApiKind.SERPAPI, "\" $serp \"").key)
    }

    @Test
    fun anythingButPrintableAsciiInsideIsRefused() {
        val half = serp.take(32)
        for (inside in listOf("\r", "\n", " ", " ", "\t", "é", "😀", "​")) {
            assertEquals(inside, KeyRefusal.BAD_CHARS, refused(ApiKind.SERPAPI, half + inside + half))
        }
    }

    @Test
    fun theLengthLimits() {
        assertEquals(KeyRefusal.EMPTY, refused(ApiKind.SERPAPI, "   \n"))
        assertEquals(KeyRefusal.EMPTY, refused(ApiKind.SERPAPI, "\"\""))
        assertEquals(KeyRefusal.TOO_SHORT, refused(ApiKind.SERPAPI, "x".repeat(19)))
        assertEquals("x".repeat(20), ok(ApiKind.SERPAPI, "x".repeat(20)).key)
        assertEquals("x".repeat(200), ok(ApiKind.SERPAPI, "x".repeat(200)).key)
        assertEquals(KeyRefusal.TOO_LONG, refused(ApiKind.SERPAPI, "x".repeat(201)))
    }

    @Test
    fun anAnthropicKeyWithoutItsUsualStartIsOnlyAWarning() {
        assertTrue(ok(ApiKind.ANTHROPIC, claude).warnings.isEmpty())
        assertEquals(setOf(KeyWarning.NO_ANTHROPIC_PREFIX), ok(ApiKind.ANTHROPIC, serp).warnings)
        assertTrue(ok(ApiKind.SERPAPI, serp).warnings.isEmpty())
    }

    @Test
    fun theShownPartAndToStringHideTheKey() {
        assertEquals("bbbb", ApiKeyText.shown(claude))
        val text = ok(ApiKind.ANTHROPIC, claude).toString()
        assertFalse(text, "sk-ant" in text || "bbbb" in text)
    }
}
