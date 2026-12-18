package com.uaybalam.worldhop.core.companion

import java.io.File
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** D50 C3: the sound bank C2 built, read as the app reads it. */
class SoundBankTest {
    private val manifest = File("../app/src/main/assets/audio/chupi/sounds.json")

    @Test
    fun theCommittedBankReadsAndHasEverySoundChupiUses() {
        val result = SoundBankCodec.decode(manifest.readText())
        assertTrue(result.toString(), result is SoundBankCodec.Result.Ok)
        val bank = (result as SoundBankCodec.Result.Ok).bank
        val used = listOf(
            CompanionDirector.SOUND_GREETING, CompanionDirector.SOUND_GOODBYE, CompanionDirector.SOUND_HAPPY,
            CompanionDirector.SOUND_EXCITED, CompanionDirector.SOUND_CURIOUS, CompanionDirector.SOUND_THINKING,
            CompanionDirector.SOUND_OOPS, CompanionDirector.SOUND_SURPRISE, CompanionDirector.SOUND_PLAYFUL,
            CompanionDirector.SOUND_SLEEPY, CompanionDirector.SOUND_LANDING, CompanionDirector.SOUND_TAKE_OFF,
            CompanionDirector.SOUND_WING_HOVER, CompanionDirector.SOUND_WING_DART,
        )
        for (id in used) assertTrue("missing $id", bank[id] != null)
        assertTrue(bank[CompanionDirector.SOUND_THINKING]!!.loop)
        assertTrue(bank[CompanionDirector.SOUND_WING_HOVER]!!.loop)
        assertTrue(!bank[CompanionDirector.SOUND_GREETING]!!.loop)
        for (id in used) for (f in bank[id]!!.files) assertTrue(File(manifest.parentFile, f.file).isFile)
    }

    @Test
    fun badManifestsAreRefused() {
        assertTrue(SoundBankCodec.decode("{") is SoundBankCodec.Result.Bad)
        assertTrue(SoundBankCodec.decode("""{"version":2,"sounds":{}}""") is SoundBankCodec.Result.Bad)
        assertTrue(SoundBankCodec.decode("""{"version":1,"sounds":{"a":{"loop":false,"files":[]}}}""") is SoundBankCodec.Result.Bad)
        assertTrue(SoundBankCodec.decode("""{"version":1,"sounds":{"a":{"loop":false,"files":[{"file":"../x.wav","ms":1}]}}}""") is SoundBankCodec.Result.Bad)
    }

    @Test
    fun thePickerNeverRepeatsTheLastFile() {
        val bank = SoundBank(mapOf("a" to SoundEntry(false, listOf(SoundFile("1.wav", 1), SoundFile("2.wav", 1), SoundFile("3.wav", 1)))))
        val picker = SoundPicker(Random(7))
        var last = picker.pick(bank, "a")!!
        repeat(50) {
            val next = picker.pick(bank, "a")!!
            assertNotEquals(last.file, next.file)
            last = next
        }
        val one = SoundBank(mapOf("b" to SoundEntry(true, listOf(SoundFile("only.wav", 1)))))
        assertEquals("only.wav", picker.pick(one, "b")!!.file)
        assertEquals("only.wav", picker.pick(one, "b")!!.file)
        assertEquals(null, picker.pick(bank, "missing"))
    }
}
