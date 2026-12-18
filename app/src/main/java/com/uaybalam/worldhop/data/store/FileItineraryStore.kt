package com.uaybalam.worldhop.data.store

import com.uaybalam.worldhop.core.config.ItineraryConfig
import com.uaybalam.worldhop.core.itinerary.Itinerary
import com.uaybalam.worldhop.core.itinerary.ItineraryCodec
import java.io.File
import java.io.IOException

/**
 * `filesDir/itineraries/<tripId>.json` (D38, DATA-06) through `:core`'s ItineraryCodec. Blocking: Dispatchers.IO.
 * [filesDir] is resolved on first use, because `Context.getFilesDir` touches the disk. A trip id that isn't safe as a
 * file name has no file.
 */
class FileItineraryStore(filesDir: () -> File) {
    private val dir by lazy { File(filesDir(), ItineraryConfig.ITINERARY_DIR) }

    fun load(tripId: String, nowEpochMs: Long): StoreRead<Itinerary> {
        val file = file(tripId) ?: return StoreRead.Absent
        return file.read(nowEpochMs, ItineraryCodec::decode)
    }

    fun save(itinerary: Itinerary) {
        val file = file(itinerary.tripId) ?: throw IOException("unsafe trip id")
        // Plans for different trips can save close together, and another may have just created the folder.
        if (!dir.mkdirs() && !dir.isDirectory) throw IOException("mkdirs")
        file.write(ItineraryCodec.encode(itinerary))
    }

    /** Trip [tripId]'s plan goes (debug builds, DBG `plan_clear`). */
    fun delete(tripId: String) {
        ItineraryCodec.fileName(tripId)?.let { File(dir, it).delete() }
    }

    /**
     * The plans of trips not in [keep] go; `.tmp` and `.corrupt-<ms>` files stay, as with every store. Returns how many
     * went.
     */
    fun prune(keep: Set<String>): Int =
        dir.listFiles().orEmpty().count { file ->
            val id = ItineraryCodec.tripId(file.name)
            id != null && id !in keep && file.delete()
        }

    private fun file(tripId: String): JsonFile? = ItineraryCodec.fileName(tripId)?.let { JsonFile(File(dir, it)) }
}
