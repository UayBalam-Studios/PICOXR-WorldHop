package com.uaybalam.globehop.domain

import com.uaybalam.globehop.core.companion.chat.ChatConversation
import com.uaybalam.globehop.core.companion.chat.ChatHistory
import com.uaybalam.globehop.core.companion.chat.ChatTrouble
import com.uaybalam.globehop.core.companion.chat.FreshReason
import com.uaybalam.globehop.core.companion.chat.TalkPhrase
import com.uaybalam.globehop.core.companion.chat.TalkPhrases
import com.uaybalam.globehop.core.config.ChupiChatConfig
import com.uaybalam.globehop.data.companion.ChatAnswer
import com.uaybalam.globehop.data.companion.ChatSource
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.Clock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class Speaker { YOU, CHUPI }

/** One line of Chupi's chat box (C4): your question, or Chupi's reply ([trouble] when it couldn't answer). */
data class ChatLine(val id: Long, val from: Speaker, val text: String, val trouble: ChatTrouble? = null)

/**
 * What the chat box shows (C4). The greeting isn't a line: the box always starts with it. [available] is false
 * without a source (no keys), and the box then says so instead of showing the field. [waiting] while an answer is on
 * its way, [streaming] once its first words came. While [guide], the box shows the first-launch walk-through's card in
 * place of the conversation (D51).
 */
data class ChatUi(
    val open: Boolean = false,
    val guide: Boolean = false,
    val available: Boolean = false,
    val lines: List<ChatLine> = emptyList(),
    val waiting: Boolean = false,
    val streaming: Boolean = false,
)

/** What the chat tells Chupi (CompanionSession): it thinks, it says something, it failed, the box closed. */
interface ChatHost {
    fun onChatThinking(on: Boolean)

    /** The reply's finished sentences, as C2's talk phrases (`talk_<length>_<kind>`). */
    fun onChatPhrases(soundIds: List<String>)

    fun onChatTrouble()

    /** The box closed from outside Chupi (its close button, Settings, the globe), with [reason]. */
    fun onChatClosed(reason: String)
}

/**
 * Chupi's chat (D50, C4), app-scoped, on the main thread: the conversation, the box's lines and the requests. A
 * question goes to [source] with the conversation so far (only today's date added, the human's choice); the reply
 * shows as it streams in, and each finished sentence chirps. A failed question leaves the conversation as it was
 * (ChatConversation). The conversation lives in memory while the app runs and starts fresh after MAX_TURNS answered
 * questions, IDLE_RESET_MS without one, or Chupi turned off. Closing the box doesn't stop an answer: it shows when the
 * box opens again. CompanionSession opens and closes the box ([show]); the box's own close button calls [close].
 * Logs `chupi_chat`, `chupi_asked`, `chupi_answer`, `chupi_failed` and `chupi_conversation`; never the text.
 */
class ChupiChat(
    source: ChatSource?,
    private val clock: Clock,
    private val scope: CoroutineScope,
) {
    private val _ui = MutableStateFlow(ChatUi(available = source != null))
    val ui: StateFlow<ChatUi> = _ui.asStateFlow()

    var host: ChatHost? = null

    var source: ChatSource? = source
        private set

    private var history = ChatHistory()
    private var job: Job? = null
    private var nextId = 0L

    /** The request whose answer may still change the box: a reset or a newer question makes an older one stale. */
    private var request = 0L

    /** Answered questions in this conversation (dump_state). */
    val turns: Int get() = history.questions

    private val _focusRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /** The box's field takes the keys when asked (DBG `chupi_field_focus`, for typing with key events). */
    val focusRequests: SharedFlow<Unit> = _focusRequests

    fun requestFocus() {
        _focusRequests.tryEmit(Unit)
    }

    /**
     * Chupi opens or closes the box (its director's Chat command), with `chupi_chat`'s [reason]; open, it shows the
     * walk-through while [guide] (D51), else the conversation.
     */
    fun show(open: Boolean, reason: String, guide: Boolean = false) {
        val s = _ui.value
        val showsGuide = open && guide
        if (s.open == open && s.guide == showsGuide) return
        if (open && !s.open && job == null && ChatConversation.idle(history, clock.elapsedRealtimeMs())) startFresh(REASON_IDLE)
        _ui.value = _ui.value.copy(open = open, guide = showsGuide)
        GhLog.evt("chupi_chat", "state" to if (open) "open" else "closed", "reason" to reason, "guide" to showsGuide)
    }

    /** The box closes from outside Chupi: its close button, Settings opening, the globe going. */
    fun close(reason: String) {
        if (!_ui.value.open) return
        show(false, reason)
        host?.onChatClosed(reason)
    }

    /** Debug builds swap the source (DBG `chupi_chat_source`): the conversation starts fresh. */
    fun use(next: ChatSource?) {
        source = next
        reset(REASON_DEBUG)
        _ui.value = _ui.value.copy(available = next != null)
    }

    /** Starts the conversation fresh, an answer on its way included ([reason]: `off`, `debug`). */
    fun reset(reason: String) {
        request += 1
        job?.cancel()
        job = null
        startFresh(reason)
    }

    /**
     * Sends [raw] (typed, or DBG `chupi_ask`), trimmed and cut at MAX_QUESTION_CHARS. Refused (false) while an answer
     * is on its way, when it's blank, or without a source.
     */
    fun send(raw: String): Boolean {
        val question = raw.trim().take(ChupiChatConfig.MAX_QUESTION_CHARS)
        val src = source
        if (question.isEmpty() || job != null || src == null) return false
        val nowMs = clock.elapsedRealtimeMs()
        ChatConversation.freshReason(history, nowMs)?.let { startFresh(it.code, clear = it != FreshReason.FIRST) }
        val pending = ChatConversation.ask(history, question, clock.today(), nowMs)
        val turn = pending.questions + 1
        val reply = ChatLine(nextId++, Speaker.CHUPI, "")
        _ui.value = _ui.value.copy(lines = _ui.value.lines + ChatLine(nextId++, Speaker.YOU, question) + reply, waiting = true, streaming = false)
        GhLog.evt("chupi_asked", "turn" to turn, "chars" to question.length)
        host?.onChatThinking(true)
        val id = ++request
        job = scope.launch { answer(src, pending, turn, reply.id, id) }
        return true
    }

    private suspend fun answer(src: ChatSource, pending: ChatHistory, turn: Int, replyId: Long, id: Long) {
        val startMs = clock.uptimeMs()
        val phrases = TalkPhrases()
        val partial = MutableStateFlow("")
        var firstMs: Long? = null
        var sentences = 0
        // The source reports from its own thread; the box and the chirps follow here, on the main thread.
        val follower =
            scope.launch {
                partial.collect { text ->
                    if (text.isEmpty()) return@collect
                    if (firstMs == null) {
                        firstMs = clock.uptimeMs() - startMs
                        host?.onChatThinking(false)
                        _ui.value = _ui.value.copy(streaming = true)
                    }
                    setReply(replyId, text, null)
                    sentences += chirp(phrases.take(text, final = false))
                }
            }
        try {
            when (val answer = src.answer(pending) { partial.value = it }) {
                is ChatAnswer.Ok -> {
                    follower.cancel()
                    if (firstMs == null) host?.onChatThinking(false)
                    setReply(replyId, answer.text, null)
                    sentences += chirp(phrases.take(answer.text, final = true))
                    history = ChatConversation.answered(pending, answer.text, clock.elapsedRealtimeMs())
                    GhLog.evt(
                        "chupi_answer",
                        "turn" to turn,
                        "model" to answer.model,
                        "ms" to clock.uptimeMs() - startMs,
                        "first_ms" to (firstMs ?: -1L),
                        "chars" to answer.text.length,
                        "sentences" to sentences,
                        "tokens_in" to (answer.inputTokens ?: -1),
                        "tokens_out" to (answer.outputTokens ?: -1),
                        "cache_read" to (answer.cacheReadTokens ?: -1),
                    )
                }
                is ChatAnswer.Failed -> {
                    follower.cancel()
                    // The conversation stays as it was before the question: the next request is valid.
                    host?.onChatThinking(false)
                    if (_ui.value.open) host?.onChatTrouble()
                    val trouble = ChatTrouble.of(answer.failure)
                    setReply(replyId, "", trouble)
                    GhLog.evt(
                        "chupi_failed",
                        "turn" to turn,
                        "stage" to answer.stage.code,
                        "reason" to answer.failure.code,
                        "detail" to (answer.detail ?: "-"),
                        "ms" to clock.uptimeMs() - startMs,
                    )
                }
            }
        } catch (e: CancellationException) {
            follower.cancel()
            host?.onChatThinking(false)
            throw e
        } finally {
            // A reset may have started a newer request meanwhile: only the current one settles the box.
            if (id == request) {
                job = null
                _ui.value = _ui.value.copy(waiting = false, streaming = false)
            }
        }
    }

    /** Chirps [found] while the box is open; returns how many sentences there were. */
    private fun chirp(found: List<TalkPhrase>): Int {
        if (found.isNotEmpty() && _ui.value.open) host?.onChatPhrases(found.map { it.soundId })
        return found.size
    }

    private fun setReply(id: Long, text: String, trouble: ChatTrouble?) {
        val shown = text.take(ChupiChatConfig.MAX_REPLY_CHARS)
        _ui.value = _ui.value.copy(lines = _ui.value.lines.map { if (it.id == id) it.copy(text = shown, trouble = trouble) else it })
    }

    /** A new conversation; [clear] empties the box too (a first question keeps a failed attempt's lines). */
    private fun startFresh(reason: String, clear: Boolean = true) {
        history = ChatHistory()
        if (clear) _ui.value = _ui.value.copy(lines = emptyList(), waiting = false, streaming = false)
        GhLog.evt("chupi_conversation", "reason" to reason)
    }

    companion object {
        const val REASON_OFF = "off"
        const val REASON_DEBUG = "debug"
        const val REASON_IDLE = "idle"

        /** `chupi_chat reason` for the closes that come from outside Chupi. */
        const val CLOSE_BUTTON = "close"
        const val CLOSE_SETTINGS = "settings"
        const val CLOSE_GLOBE = "globe"
    }
}
