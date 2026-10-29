package com.uaybalam.globehop.data.store

import com.uaybalam.globehop.core.config.DestinationConfig
import com.uaybalam.globehop.core.destination.Destination
import com.uaybalam.globehop.core.destination.DestinationCodec
import java.io.File
import java.io.IOException

/**
 * `filesDir/destinations/<IATA>_<lang>.json` (FR-44, DATA-06) through `:core`'s DestinationCodec. Blocking:
 * Dispatchers.IO. [filesDir] is resolved on first use, because `Context.getFilesDir` touches the disk.
 */
class FileDestinationStore(filesDir: () -> File) {
    private val dir by lazy { File(filesDir(), DestinationConfig.DESTINATION_DIR) }

    fun load(iata: String, language: String, nowEpochMs: Long): StoreRead<Destination> =
        file(iata, language).read(nowEpochMs, DestinationCodec::decode)

    fun save(destination: Destination) {
        // Destinations can save close together, and another may have just created the folder.
        if (!dir.mkdirs() && !dir.isDirectory) throw IOException("mkdirs")
        file(destination.iata, destination.language).write(DestinationCodec.encode(destination))
    }

    /** Debug builds (DBG `destination refresh`): every destination file goes. */
    fun clear() {
        dir.listFiles()?.forEach { it.delete() }
    }

    private fun file(iata: String, language: String) = JsonFile(File(dir, DestinationCodec.fileName(iata, language)))
}
