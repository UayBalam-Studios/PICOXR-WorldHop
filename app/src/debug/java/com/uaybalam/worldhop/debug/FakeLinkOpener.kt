package com.uaybalam.worldhop.debug

import android.content.Context
import com.uaybalam.worldhop.data.links.LinkOpener
import com.uaybalam.worldhop.data.links.LinkResult
import com.uaybalam.worldhop.log.GhLog

/**
 * Debug builds' link opener (FR-07, DBG `link_opener fake`): records each URL and logs `link_captured url`, so the
 * emulator checks see exactly what Search flights would open. Nothing leaves the device.
 */
class FakeLinkOpener : LinkOpener {
    val captured = mutableListOf<String>()

    override fun open(context: Context, url: String): LinkResult {
        captured += url
        GhLog.evt("link_captured", "url" to url)
        return LinkResult(ok = true, handler = HANDLER, reason = null)
    }

    private companion object {
        const val HANDLER = "fake"
    }
}
