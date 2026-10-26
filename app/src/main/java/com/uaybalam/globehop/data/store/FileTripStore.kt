package com.uaybalam.globehop.data.store

import com.uaybalam.globehop.core.trip.TripCodec
import com.uaybalam.globehop.core.trip.TripDraft
import java.io.File

/**
 * `filesDir/trip.json` (DATA-03, DATA-06) through `:core`'s TripCodec. Blocking: Dispatchers.IO. [filesDir] is
 * resolved on first use, because `Context.getFilesDir` touches the disk.
 */
class FileTripStore(filesDir: () -> File) {
    private val json by lazy { JsonFile(File(filesDir(), NAME)) }

    fun load(nowEpochMs: Long): StoreRead<TripDraft> = json.read(nowEpochMs, TripCodec::decode)

    fun save(draft: TripDraft) = json.write(TripCodec.encode(draft))

    companion object {
        const val NAME = "trip.json"
    }
}
