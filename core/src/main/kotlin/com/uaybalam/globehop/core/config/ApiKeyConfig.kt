package com.uaybalam.globehop.core.config

import com.uaybalam.globehop.core.keys.ApiKind

/**
 * Your own API keys (D60, the human's choice 2026-11-30): live services use the keys the user enters in Settings, kept
 * encrypted on the headset, instead of keys compiled into the APK. Each key gets a free check when it's saved.
 */
object ApiKeyConfig {
    /** SerpApi's account page: free (it isn't a search), and it says how many searches are left this month. */
    const val SERPAPI_ACCOUNT_URL = "https://serpapi.com/account.json"

    /** Anthropic's model list: free (no tokens), and a wrong key answers 401. Sent without the Messages beta header. */
    const val ANTHROPIC_MODELS_URL = "https://api.anthropic.com/v1/models?limit=1"

    /** Each check: connecting, and the wait for its answer. */
    const val CONNECT_TIMEOUT_MS = 10_000
    const val READ_TIMEOUT_MS = 15_000

    /** A key's length once trimmed: SerpApi's are 64 characters and Anthropic's about 108. */
    const val MIN_LENGTH = 20
    const val MAX_LENGTH = 200

    /** How Anthropic's API keys start; another start is a warning, not a refusal. */
    const val ANTHROPIC_PREFIX = "sk-ant-"

    /** Where each service's keys are made, opened by Settings' Get a key. */
    const val SERPAPI_KEY_PAGE = "https://serpapi.com/manage-api-key"
    const val ANTHROPIC_KEY_PAGE = "https://platform.claude.com/settings/keys"

    /** The Android Keystore key that encrypts them (AES-GCM: key and tag sizes), and the stored form's version. */
    const val KEYSTORE_ALIAS = "worldhop_api_keys_v1"
    const val KEY_BITS = 256
    const val GCM_TAG_BITS = 128
    const val BLOB_VERSION = "v1"

    /** The private preferences file that holds the encrypted keys and their checks; excluded from backups. */
    const val PREFS_NAME = "globehop_keys"

    /** How many characters of a key Settings shows (never logged). */
    const val SHOWN_CHARS = 4

    /** The keys Live services needs before it can be turned on (the human's choice, 2026-11-30): both. */
    val LIVE_NEEDS = setOf(ApiKind.SERPAPI, ApiKind.ANTHROPIC)
}
