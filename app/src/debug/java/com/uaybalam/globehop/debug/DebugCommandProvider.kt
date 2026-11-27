package com.uaybalam.globehop.debug

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.DebugCommand
import com.uaybalam.globehop.platform.GlobeHopApp

/**
 * A second way in for DBG commands (D55 step 0): `adb shell content call --uri content://com.uaybalam.globehop.debug
 * --method <cmd> [--arg <value>]`. On the headset (PICO OS 6.2, 2026-11-27) the system held every DBG broadcast for
 * DebugCommandReceiver ("DEFERRED URGENT for manifest", reason mBroadcastConsumerDeferApply), even with
 * `--receiver-foreground`; a provider call is a direct binder call, so it arrives while the app runs. It forwards to
 * `AppContainer.debugCommands` exactly as the receiver does, and logs `debug_cmd cmd arg via=provider`.
 */
class DebugCommandProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
        GhLog.evt("debug_cmd", "cmd" to method, "arg" to arg, "via" to "provider")
        val app = context?.applicationContext as? GlobeHopApp ?: return null
        val sent = app.container.debugCommands.tryEmit(DebugCommand(method, arg))
        return Bundle().apply { putBoolean(KEY_SENT, sent) }
    }

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? = null

    override fun getType(uri: Uri): String? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0

    private companion object {
        const val KEY_SENT = "sent"
    }
}
