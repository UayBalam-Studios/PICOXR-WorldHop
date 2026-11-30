package com.uaybalam.globehop.debug

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Binder
import android.os.Bundle
import com.uaybalam.globehop.core.keys.ApiKind
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.DebugCommand
import com.uaybalam.globehop.platform.GlobeHopApp
import kotlinx.coroutines.launch

/**
 * A second way in for DBG commands (D55 step 0): `adb shell content call --uri content://com.uaybalam.globehop.debug
 * --method <cmd> [--arg <value>]`. On the headset (PICO OS 6.2, 2026-11-27) the system held every DBG broadcast for
 * DebugCommandReceiver ("DEFERRED URGENT for manifest", reason mBroadcastConsumerDeferApply), even with
 * `--receiver-foreground`; a provider call is a direct binder call, so it arrives while the app runs. It forwards to
 * `AppContainer.debugCommands` exactly as the receiver does, and logs `debug_cmd cmd arg via=provider`.
 *
 * D60: `--method api_key --arg '<serpapi|anthropic> <key>'` saves a key as Settings does. It's taken only from the shell
 * or root (the provider is exported, so another app could otherwise swap in its own key), goes straight to
 * ApiKeysRepository instead of the command flow, and is logged as `arg=<redacted>`.
 */
class DebugCommandProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
        if (method == CMD_API_KEY) return apiKey(arg)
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

    /** DBG `api_key <kind> <key>` (D60): never logged, never on the command flow. */
    private fun apiKey(arg: String?): Bundle {
        val result = Bundle()
        val uid = Binder.getCallingUid()
        if (uid != SHELL_UID && uid != ROOT_UID) {
            GhLog.evt("debug_cmd_refused", "cmd" to CMD_API_KEY, "reason" to "caller")
            return result.apply { putBoolean(KEY_SENT, false) }
        }
        GhLog.evt("debug_cmd", "cmd" to CMD_API_KEY, "arg" to REDACTED, "via" to "provider")
        val app = context?.applicationContext as? GlobeHopApp
        val kind = ApiKind.fromCode(arg?.substringBefore(' ')?.trim().orEmpty())
        val key = arg?.substringAfter(' ', "")?.trim().orEmpty()
        if (app == null || kind == null || key.isEmpty()) {
            GhLog.evt("debug_cmd_ignored", "cmd" to CMD_API_KEY, "arg" to REDACTED)
            return result.apply { putBoolean(KEY_SENT, false) }
        }
        app.container.mainScope.launch { app.container.apiKeys.save(kind, key) }
        return result.apply { putBoolean(KEY_SENT, true) }
    }

    companion object {
        /** D60's key command, which the receiver and the command flow refuse. */
        const val CMD_API_KEY = "api_key"

        private const val KEY_SENT = "sent"
        private const val REDACTED = "<redacted>"

        /** Android's fixed IDs for `adb shell` and root. */
        private const val SHELL_UID = 2000
        private const val ROOT_UID = 0
    }
}
