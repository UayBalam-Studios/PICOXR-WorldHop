package com.uaybalam.globehop.domain

import com.uaybalam.globehop.core.keys.ApiKeyText
import com.uaybalam.globehop.core.keys.ApiKind
import com.uaybalam.globehop.core.keys.KeyBlob
import com.uaybalam.globehop.core.keys.KeyCheckOutcome
import com.uaybalam.globehop.core.keys.KeyCheckResult
import com.uaybalam.globehop.core.keys.KeyRefusal
import com.uaybalam.globehop.core.keys.KeySlot
import com.uaybalam.globehop.core.keys.LiveGate
import com.uaybalam.globehop.data.store.KeyCipher
import com.uaybalam.globehop.data.store.PrefsApiKeyStore
import com.uaybalam.globehop.data.store.StoredKey
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.Clock
import java.util.EnumMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** What Settings shows about the keys (D60): [loaded] once the stored ones are read, and each service's [KeySlot]. */
data class KeysState(
    val loaded: Boolean = false,
    val slots: Map<ApiKind, KeySlot> = ApiKind.entries.associateWith { KeySlot(it) },
) {
    fun slot(kind: ApiKind): KeySlot = slots.getValue(kind)

    /** Whether Live services may be on: the keys are read and both are added (LiveGate). */
    val liveReady: Boolean get() = loaded && LiveGate.ready(slots)
}

/** How saving a key went (D60). */
sealed interface SaveOutcome {
    data class Saved(val slot: KeySlot) : SaveOutcome

    data class Refused(val reason: KeyRefusal) : SaveOutcome

    /** The service said it's a wrong key (401); nothing was saved. */
    data object Rejected : SaveOutcome

    /** It couldn't be encrypted or stored; [reason] names the exception. */
    data class Failed(val reason: String) : SaveOutcome
}

/** A key's free check (D60): SerpApi's account page or Anthropic's model list. Never throws. */
fun interface KeyChecker {
    suspend fun check(kind: ApiKind, key: String): KeyCheckOutcome
}

/**
 * The user's own API keys (D60, the human's choice 2026-11-30): SerpApi's for the fares and Things to do, Anthropic's for
 * Plan my trip. Each is encrypted by [cipher] (the Keystore) into [store], decrypted once at startup, and held only here:
 * [secret] is for the services that send it, and [state] shows Settings no key characters but the last few. Nothing
 * logged carries key material.
 *
 * A key saved while [online] is checked first (KeyChecker), and a wrong key (401) isn't saved; one saved offline, or
 * whose check didn't answer, is checked once [online] turns on, once per process. Every change of a key bumps its
 * slot's generation, which AppContainer follows to rewire that service.
 */
class ApiKeysRepository(
    private val store: PrefsApiKeyStore,
    private val cipher: KeyCipher,
    private val checker: KeyChecker,
    private val scope: CoroutineScope,
    private val clock: Clock,
    private val online: () -> Boolean,
) {
    private val mutex = Mutex()
    private val secrets = EnumMap<ApiKind, String>(ApiKind::class.java)
    private val checkedThisProcess = HashSet<ApiKind>()

    private val _state = MutableStateFlow(KeysState())
    val state: StateFlow<KeysState> = _state.asStateFlow()

    init {
        scope.launch { load() }
    }

    /** [kind]'s key, for the service that sends it; null without one. Main thread. */
    fun secret(kind: ApiKind): String? = secrets[kind]

    /**
     * [raw] as [kind]'s key: refused when ApiKeyText refuses it, checked first while [online] (a wrong key isn't saved),
     * then encrypted and stored, replacing any key before it.
     */
    suspend fun save(kind: ApiKind, raw: String): SaveOutcome {
        val normalized = ApiKeyText.normalize(kind, raw)
        if (normalized is ApiKeyText.Normalized.Refused) {
            GhLog.evt("api_key_refused", "kind" to kind.code, "reason" to normalized.reason.code)
            return SaveOutcome.Refused(normalized.reason)
        }
        val key = (normalized as ApiKeyText.Normalized.Ok).key
        return mutex.withLock {
            val outcome = if (online()) timed(kind) { checker.check(kind, key) } else null
            if (outcome?.result == KeyCheckResult.REJECTED) {
                GhLog.evt("api_key_refused", "kind" to kind.code, "reason" to KeyCheckResult.REJECTED.code)
                return@withLock SaveOutcome.Rejected
            }
            val nowMs = clock.nowEpochMs()
            val (blob, renewed) =
                try {
                    withContext(Dispatchers.IO) { encrypt(kind, key) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    GhLog.evt("api_key_store_failed", "kind" to kind.code, "reason" to e.javaClass.simpleName)
                    return@withLock SaveOutcome.Failed(e.javaClass.simpleName)
                }
            val slot = slot(kind).saved(ApiKeyText.shown(key), outcome, nowMs)
            withContext(NonCancellable + Dispatchers.IO) {
                store.save(kind, StoredKey(blob, slot.check, slot.checkedAtMs, slot.searchesLeft))
                if (renewed) reencryptOthers(kind)
            }
            secrets[kind] = key
            if (outcome != null && outcome.result != KeyCheckResult.OFFLINE) checkedThisProcess += kind else checkedThisProcess -= kind
            publish(slot)
            GhLog.evt("api_key_saved", "kind" to kind.code, "checked" to (outcome?.result?.code ?: "no"), "warnings" to normalized.warnings.joinToString(",") { it.code }.ifEmpty { "-" })
            SaveOutcome.Saved(slot)
        }
    }

    /** No key for [kind] any more: the stored one goes. */
    suspend fun remove(kind: ApiKind) {
        mutex.withLock {
            withContext(NonCancellable + Dispatchers.IO) { store.clear(kind) }
            secrets.remove(kind)
            checkedThisProcess -= kind
            publish(slot(kind).removed())
            GhLog.evt("api_key_removed", "kind" to kind.code)
        }
    }

    /** [kind]'s key checked again (Settings, DBG `api_key_check`); nothing without a key or a connection. */
    suspend fun check(kind: ApiKind) {
        if (online()) mutex.withLock { checkLocked(kind) }
    }

    /**
     * Live services turned [on] (after NetworkGate opened): each key that wants a check and wasn't checked in this
     * process gets one.
     */
    fun onLiveChanged(on: Boolean) {
        if (on && state.value.loaded) scope.launch { checkWaiting() }
    }

    private suspend fun checkWaiting() {
        mutex.withLock {
            for (kind in ApiKind.entries) {
                if (online() && slot(kind).needsCheck && kind !in checkedThisProcess) checkLocked(kind)
            }
        }
    }

    private suspend fun checkLocked(kind: ApiKind) {
        val key = secrets[kind] ?: return
        val asked = slot(kind).generation
        val outcome = timed(kind) { checker.check(kind, key) }
        if (outcome.result != KeyCheckResult.OFFLINE) checkedThisProcess += kind
        val slot = slot(kind).checked(asked, outcome, clock.nowEpochMs())
        if (slot == slot(kind)) return
        publish(slot)
        withContext(NonCancellable + Dispatchers.IO) {
            val stored = store.load(kind)
            if (stored.blob != null) store.save(kind, stored.copy(check = slot.check, checkedAtMs = slot.checkedAtMs, searchesLeft = slot.searchesLeft))
        }
    }

    private suspend fun timed(kind: ApiKind, block: suspend () -> KeyCheckOutcome): KeyCheckOutcome {
        val startMs = clock.elapsedRealtimeMs()
        val outcome = block()
        GhLog.evt(
            "api_key_checked",
            "kind" to kind.code,
            "result" to outcome.result.code,
            "ms" to clock.elapsedRealtimeMs() - startMs,
            "searches_left" to (outcome.searchesLeft ?: "-"),
        )
        return outcome
    }

    /** The stored keys, decrypted on Dispatchers.IO; one that can't be read is dropped, and Settings asks for it again. */
    private suspend fun load() {
        val startMs = clock.elapsedRealtimeMs()
        val read = withContext(Dispatchers.IO) { ApiKind.entries.associateWith(::read) }
        mutex.withLock {
            val slots = HashMap<ApiKind, KeySlot>()
            for ((kind, loaded) in read) {
                slots[kind] =
                    when (loaded) {
                        is Loaded.None -> KeySlot(kind)
                        is Loaded.Key -> {
                            secrets[kind] = loaded.key
                            KeySlot(kind, set = true, shown = ApiKeyText.shown(loaded.key), check = loaded.stored.check, checkedAtMs = loaded.stored.checkedAtMs, searchesLeft = loaded.stored.searchesLeft)
                        }
                        is Loaded.Unreadable -> {
                            GhLog.evt("api_key_unreadable", "kind" to kind.code, "reason" to loaded.reason)
                            withContext(NonCancellable + Dispatchers.IO) { store.clear(kind) }
                            KeySlot(kind).lost()
                        }
                    }
            }
            _state.value = KeysState(loaded = true, slots = slots)
        }
        GhLog.evt(
            "api_keys_loaded",
            "serpapi" to code(read.getValue(ApiKind.SERPAPI)),
            "anthropic" to code(read.getValue(ApiKind.ANTHROPIC)),
            "ms" to clock.elapsedRealtimeMs() - startMs,
        )
        if (online()) checkWaiting()
    }

    private sealed interface Loaded {
        data object None : Loaded

        class Key(val key: String, val stored: StoredKey) : Loaded {
            override fun toString(): String = "Key"
        }

        data class Unreadable(val reason: String) : Loaded
    }

    /** Blocking: Dispatchers.IO. The Keystore is touched only when a key was stored. */
    private fun read(kind: ApiKind): Loaded {
        val stored = store.load(kind)
        val blob = stored.blob ?: return Loaded.None
        val (iv, ciphertext) = KeyBlob.decode(blob) ?: return Loaded.Unreadable(REASON_BLOB)
        return try {
            val key = String(cipher.decrypt(iv, ciphertext, kind.code.toByteArray(Charsets.UTF_8)), Charsets.UTF_8)
            when (val normalized = ApiKeyText.normalize(kind, key)) {
                is ApiKeyText.Normalized.Ok -> Loaded.Key(normalized.key, stored)
                is ApiKeyText.Normalized.Refused -> Loaded.Unreadable(normalized.reason.code)
            }
        } catch (e: Exception) {
            Loaded.Unreadable(e.javaClass.simpleName)
        }
    }

    /**
     * [key] encrypted in KeyBlob's form, and whether the Keystore key had to be made again first (it stopped working:
     * KeyPermanentlyInvalidatedException…), which leaves the other stored key unreadable until [reencryptOthers].
     * Blocking: Dispatchers.IO.
     */
    private fun encrypt(kind: ApiKind, key: String): Pair<String, Boolean> {
        val aad = kind.code.toByteArray(Charsets.UTF_8)
        val plain = key.toByteArray(Charsets.UTF_8)
        return try {
            KeyBlob.encode(cipher.encrypt(plain, aad)) to false
        } catch (e: java.security.GeneralSecurityException) {
            cipher.reset()
            KeyBlob.encode(cipher.encrypt(plain, aad)) to true
        }
    }

    /** After a new Keystore key, the other services' keys (still in memory) stored again with it. Blocking: Dispatchers.IO. */
    private fun reencryptOthers(saved: ApiKind) {
        for ((other, key) in secrets.toMap()) {
            if (other == saved) continue
            val stored = store.load(other)
            store.save(other, stored.copy(blob = encrypt(other, key).first))
        }
    }

    private fun KeyBlob.encode(parts: Pair<ByteArray, ByteArray>): String = encode(parts.first, parts.second)

    private fun slot(kind: ApiKind): KeySlot = _state.value.slot(kind)

    private fun publish(slot: KeySlot) {
        _state.value = _state.value.copy(slots = _state.value.slots + (slot.kind to slot))
    }

    private fun code(loaded: Loaded): String =
        when (loaded) {
            is Loaded.None -> "none"
            is Loaded.Key -> "set"
            is Loaded.Unreadable -> "unreadable"
        }

    private companion object {
        const val REASON_BLOB = "blob"
    }
}
