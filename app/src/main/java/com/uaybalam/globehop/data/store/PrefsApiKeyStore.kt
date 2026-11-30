package com.uaybalam.globehop.data.store

import android.content.Context
import android.content.SharedPreferences
import com.uaybalam.globehop.core.config.ApiKeyConfig
import com.uaybalam.globehop.core.keys.ApiKind
import com.uaybalam.globehop.core.keys.KeyCheckResult

/**
 * One service's stored key (D60): [blob] is the encrypted key in KeyBlob's form, never the key itself, and the last
 * check's result, time and searches left, which aren't secret.
 */
data class StoredKey(
    val blob: String? = null,
    val check: KeyCheckResult? = null,
    val checkedAtMs: Long? = null,
    val searchesLeft: Int? = null,
) {
    override fun toString(): String = "StoredKey(blob=${if (blob == null) "none" else "set"}, check=${check?.code})"
}

/**
 * The user's API keys (D60) in their own SharedPreferences file, `globehop_keys`, which the backup rules leave out:
 * `<kind>` holds the blob, and `<kind>_check`, `<kind>_checked_at` and `<kind>_left` the last check. A value of the
 * wrong type reads as none. Blocking: every call, the first `getSharedPreferences` included, runs on Dispatchers.IO.
 */
class PrefsApiKeyStore(private val context: Context) {
    private val prefs: SharedPreferences by lazy { context.getSharedPreferences(ApiKeyConfig.PREFS_NAME, Context.MODE_PRIVATE) }

    fun load(kind: ApiKind): StoredKey =
        StoredKey(
            blob = read { prefs.getString(kind.code, null) },
            check = KeyCheckResult.fromCode(read { prefs.getString(kind.code + CHECK, null) }),
            checkedAtMs = read { if (prefs.contains(kind.code + CHECKED_AT)) prefs.getLong(kind.code + CHECKED_AT, 0) else null },
            searchesLeft = read { if (prefs.contains(kind.code + LEFT)) prefs.getInt(kind.code + LEFT, 0) else null },
        )

    /** Writes [stored] whole; a null field removes its value. */
    fun save(kind: ApiKind, stored: StoredKey) {
        val editor = prefs.edit()
        editor.putOrRemove(kind.code, stored.blob)
        editor.putOrRemove(kind.code + CHECK, stored.check?.code)
        if (stored.checkedAtMs == null) editor.remove(kind.code + CHECKED_AT) else editor.putLong(kind.code + CHECKED_AT, stored.checkedAtMs)
        if (stored.searchesLeft == null) editor.remove(kind.code + LEFT) else editor.putInt(kind.code + LEFT, stored.searchesLeft)
        editor.commit()
    }

    /** Removes everything stored for [kind]. */
    fun clear(kind: ApiKind) = save(kind, StoredKey())

    private fun SharedPreferences.Editor.putOrRemove(key: String, value: String?) {
        if (value == null) remove(key) else putString(key, value)
    }

    private fun <T> read(get: () -> T?): T? =
        try {
            get()
        } catch (e: ClassCastException) {
            null
        }

    private companion object {
        const val CHECK = "_check"
        const val CHECKED_AT = "_checked_at"
        const val LEFT = "_left"
    }
}
