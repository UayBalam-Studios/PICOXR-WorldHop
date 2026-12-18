package com.uaybalam.worldhop.data.store

import com.uaybalam.worldhop.core.saved.SavedTrip
import com.uaybalam.worldhop.core.saved.SavedTripsCodec
import java.io.File

/**
 * `filesDir/saved_trips.json` (DATA-20, DATA-06) through `:core`'s SavedTripsCodec. Blocking: Dispatchers.IO. [filesDir]
 * is resolved on first use, because `Context.getFilesDir` touches the disk.
 */
class FileSavedTripsStore(filesDir: () -> File) {
    private val json by lazy { JsonFile(File(filesDir(), NAME)) }

    fun load(nowEpochMs: Long): StoreRead<List<SavedTrip>> = json.read(nowEpochMs, SavedTripsCodec::decode)

    fun save(items: List<SavedTrip>) = json.write(SavedTripsCodec.encode(items))

    companion object {
        const val NAME = "saved_trips.json"
    }
}
