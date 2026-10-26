package com.uaybalam.globehop.data.store

import com.uaybalam.globehop.core.trip.RecentSearch
import com.uaybalam.globehop.core.trip.RecentsCodec
import java.io.File

/**
 * `filesDir/recents.json` (DATA-04, DATA-06) through `:core`'s RecentsCodec. Blocking: Dispatchers.IO. [filesDir] is
 * resolved on first use, because `Context.getFilesDir` touches the disk.
 */
class FileRecentsStore(filesDir: () -> File) {
    private val json by lazy { JsonFile(File(filesDir(), NAME)) }

    fun load(nowEpochMs: Long): StoreRead<List<RecentSearch>> = json.read(nowEpochMs, RecentsCodec::decode)

    fun save(items: List<RecentSearch>) = json.write(RecentsCodec.encode(items))

    companion object {
        const val NAME = "recents.json"
    }
}
