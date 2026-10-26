package com.uaybalam.globehop.data.store

import com.uaybalam.globehop.core.trip.Decoded
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** What a store found on disk (DATA-06). */
sealed interface StoreRead<out T> {
    data object Absent : StoreRead<Nothing>

    data class Ok<T>(val value: T) : StoreRead<T>

    /** [file] didn't parse; it was renamed [renamedTo] (null if the rename failed) and reads as empty. */
    data class Corrupt(val file: String, val renamedTo: String?, val reason: String) : StoreRead<Nothing>
}

/**
 * One JSON file in the app's files directory, with DATA-06's rules: a write goes to `<name>.tmp`, is synced to disk,
 * then atomically replaces the file; a file that doesn't parse is renamed `<name>.corrupt-<epochMs>` and reads as
 * empty. Blocking, so callers use Dispatchers.IO. It uses no Android APIs, so JVM tests cover it.
 */
class JsonFile(private val file: File) {
    fun <T> read(nowEpochMs: Long, decode: (String) -> Decoded<T>): StoreRead<T> {
        if (!file.exists()) return StoreRead.Absent
        val text =
            try {
                file.readText(Charsets.UTF_8)
            } catch (e: IOException) {
                return quarantine(REASON_IO, nowEpochMs)
            }
        return when (val decoded = decode(text)) {
            is Decoded.Ok -> StoreRead.Ok(decoded.value)
            is Decoded.Corrupt -> quarantine(decoded.reason, nowEpochMs)
        }
    }

    fun write(text: String) {
        val tmp = File(file.parentFile, file.name + TMP_SUFFIX)
        FileOutputStream(tmp).use { out ->
            out.write(text.toByteArray(Charsets.UTF_8))
            out.fd.sync()
        }
        // On Linux, an atomic move is rename(2), which replaces the old file in one step.
        Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
    }

    private fun quarantine(reason: String, nowEpochMs: Long): StoreRead.Corrupt {
        val target = File(file.parentFile, file.name + CORRUPT_INFIX + nowEpochMs)
        val renamed = file.renameTo(target)
        return StoreRead.Corrupt(file.name, target.name.takeIf { renamed }, reason)
    }

    private companion object {
        const val TMP_SUFFIX = ".tmp"
        const val CORRUPT_INFIX = ".corrupt-"
        const val REASON_IO = "io"
    }
}
