package com.uaybalam.globehop.core.companion.quota

import com.uaybalam.globehop.core.config.ChupiQuotaConfig
import java.net.URI
import java.security.MessageDigest
import java.util.Locale

/**
 * The ID that names this headset to World Hop's gate (D53): SHA-256 of HEADSET_ID_SALT and the headset's ANDROID_ID,
 * as 64 lowercase hex characters. ANDROID_ID stays the same through Clear data and a reinstall (it changes only with a
 * factory reset), so neither gives the headset new questions; the raw value never leaves the headset, and the gate
 * keys its count on an HMAC of this one. Null for a blank ID or Android's old shared emulator value.
 */
object HeadsetId {
    fun of(androidId: String?): String? {
        val raw = androidId?.trim()?.lowercase(Locale.ROOT)?.takeIf { it.isNotEmpty() && it != SHARED_ID } ?: return null
        val digest = MessageDigest.getInstance(SHA_256).digest((ChupiQuotaConfig.HEADSET_ID_SALT + raw).toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it.toInt() and BYTE) }
    }

    /** What the gate accepts in HEADSET_HEADER. */
    fun valid(id: String): Boolean = id.length == HEX_LENGTH && id.all { it in '0'..'9' || it in 'a'..'f' }

    /** The value many early Android builds gave every device (a known bug), so it names no one headset. */
    private const val SHARED_ID = "9774d56d682e549c"
    private const val SHA_256 = "SHA-256"
    private const val BYTE = 0xff
    private const val HEX_LENGTH = 64
}

/**
 * The gate's base URL from the build (`.env`'s CHUPI_GATE_URL): https only, a host, no user info, query or fragment;
 * trailing slashes dropped. Anything else is no gate, so a typo can't send the headset's ID somewhere in the clear.
 */
object GateUrl {
    fun parse(raw: String): String? {
        val text = raw.trim().trimEnd('/')
        if (text.isEmpty()) return null
        val uri = runCatching { URI(text) }.getOrNull() ?: return null
        if (!uri.scheme.equals(HTTPS, ignoreCase = true) || uri.host.isNullOrEmpty()) return null
        if (uri.rawUserInfo != null || uri.rawQuery != null || uri.rawFragment != null) return null
        return text
    }

    private const val HTTPS = "https"
}
