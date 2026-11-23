package com.uaybalam.globehop.core.companion

import com.uaybalam.globehop.core.config.CompanionConfig
import kotlin.random.Random
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

data class SoundFile(val file: String, val ms: Long)

data class SoundEntry(val loop: Boolean, val files: List<SoundFile>)

/** Chupi's sounds (C2's `audio/chupi/sounds.json`): each sound's files, their lengths and whether it loops. */
data class SoundBank(val sounds: Map<String, SoundEntry>) {
    operator fun get(id: String): SoundEntry? = sounds[id]

    companion object {
        val EMPTY = SoundBank(emptyMap())
    }
}

/** Reads `sounds.json` (tools/companion_audio/build_chirps.py writes it). Pure. */
object SoundBankCodec {
    sealed interface Result {
        data class Ok(val bank: SoundBank) : Result

        data class Bad(val reason: String) : Result
    }

    fun decode(text: String): Result {
        val root = runCatching { Json.parseToJsonElement(text).jsonObject }.getOrElse { return Result.Bad("json") }
        val version = root["version"]?.jsonPrimitive?.intOrNull
        if (version != CompanionConfig.SOUND_MANIFEST_VERSION) return Result.Bad("version")
        val sounds = root["sounds"] as? JsonObject ?: return Result.Bad("sounds")
        val out = LinkedHashMap<String, SoundEntry>()
        for ((id, value) in sounds) {
            val entry = value as? JsonObject ?: return Result.Bad("entry:$id")
            val loop = entry["loop"]?.jsonPrimitive?.booleanOrNull ?: return Result.Bad("loop:$id")
            val files = runCatching {
                entry["files"]!!.jsonArray.map {
                    val f = it.jsonObject
                    val name = f["file"]!!.jsonPrimitive.content
                    require(SAFE_NAME.matches(name))
                    SoundFile(name, f["ms"]!!.jsonPrimitive.longOrNull!!)
                }
            }.getOrElse { return Result.Bad("files:$id") }
            if (files.isEmpty()) return Result.Bad("files:$id")
            out[id] = SoundEntry(loop, files)
        }
        return Result.Ok(SoundBank(out))
    }

    /** A file name inside the sound folder: no paths. */
    private val SAFE_NAME = Regex("^[A-Za-z0-9_.-]+\\.wav$")
}

/** Picks one of a sound's files at random, never the one it picked last time for that sound. */
class SoundPicker(private val random: Random = Random.Default) {
    private val last = HashMap<String, String>()

    fun pick(bank: SoundBank, id: String): SoundFile? {
        val files = bank[id]?.files ?: return null
        val choices = if (files.size > 1) files.filter { it.file != last[id] } else files
        val chosen = choices[random.nextInt(choices.size)]
        last[id] = chosen.file
        return chosen
    }
}
