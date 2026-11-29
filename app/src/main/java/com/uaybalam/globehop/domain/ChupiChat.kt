package com.uaybalam.globehop.domain

import com.uaybalam.globehop.core.companion.chat.ChatConversation
import com.uaybalam.globehop.core.companion.chat.ChatHistory
import com.uaybalam.globehop.core.companion.chat.ChatTrouble
import com.uaybalam.globehop.core.companion.chat.FreshReason
import com.uaybalam.globehop.core.companion.chat.TalkPhrase
import com.uaybalam.globehop.core.companion.chat.TalkPhrases
import com.uaybalam.globehop.core.companion.quota.QuotaState
import com.uaybalam.globehop.core.companion.quota.QuotaTrouble
import com.uaybalam.globehop.core.companion.quota.QuotaView
import com.uaybalam.globehop.core.config.ChupiChatConfig
import com.uaybalam.globehop.core.config.ChupiQuotaConfig
import com.uaybalam.globehop.data.companion.ChatAnswer
import com.uaybalam.globehop.data.companion.ChatSource
import com.uaybalam.globehop.data.companion.ChupiGate
import com.uaybalam.globehop.data.companion.GateReply
import com.uaybalam.globehop.data.companion.QuestionCounter
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.Clock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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
 * without an answer source (every build in D53's stage but a debug build's fake). [quota] is the daily questions'
 * line, dots and countdown (D53). [waiting] while an answer is on its way, [streaming] once its first words came. While
 * [guide], the box shows the first-launch walk-through's card in place of the conversation (D51).
 */
data class ChatUi(
    val open: Boolean = false,
    val guide: Boolean = false,
    val available: Boolean = false,
    val quota: QuotaView = QuotaView.NONE,
    val lines: List<ChatLine> = emptyList(),
    val waiting: Boolean = false,
    val streaming: Boolean = false,
) {
    /** Whether the box offers the field and Send: a source, and the gate's fresh word that a question is free. */
    val canAsk: Boolean get() = available && quota.canAsk
}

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
 *
 * **The daily questions (D53).** Only World Hop's [gate] knows how many of its 3 questions in any 24 hours this headset
 * has left: it counts them on its own clock, so nothing on the headset (its date, Clear data, a reinstall) changes the
 * count. The chat asks the gate when the box opens, while it's open once the answer is stale (FRESH_MS, or the wait it
 * gave is over), after each answer, and on Try again. A question goes out only while QuotaView says one may: an open
 * gate's fresh answer with a question free. Without the internet there's no answer, so nothing can be asked. Since D54
 * the answers come through the gate too (GateChatSource): it counts the question before asking Claude with its own
 * keys, and its refusals come back as [ChatAnswer.Refused]. A gate that's a [QuestionCounter] (a debug build's fake)
 * is counted here instead, and given back when Claude never took the request.
 *
 * Logs `chupi_chat`, `chupi_asked`, `chupi_answer`, `chupi_failed`, `chupi_conversation`, `chupi_quota` and
 * `chupi_ask_refused`; never the text or the headset's ID.
 */
class ChupiChat(
    source: ChatSource?,
    gate: ChupiGate?,
    private val clock: Clock,
    private val scope: CoroutineScope,
) {
    private val _ui = MutableStateFlow(ChatUi(available = source != null, quota = QuotaView.of(QuotaState(gate = gate != null), 0L)))
    val ui: StateFlow<ChatUi> = _ui.asStateFlow()

    var host: ChatHost? = null

    var source: ChatSource? = source
        private set

    var gate: ChupiGate? = gate
        private set

    private var history = ChatHistory()
    private var job: Job? = null
    private var nextId = 0L

    /** The request whose answer may still change the box: a reset or a newer question makes an older one stale. */
    private var request = 0L

    private var quota = QuotaState(gate = gate != null)
    private var quotaJob: Job? = null
    private var ticker: Job? = null

    /** The check whose answer may still change the count: a swapped gate makes an older one stale. */
    private var quotaRequest = 0L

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
     * walk-through while [guide] (D51), else the conversation, whose questions are checked with the gate.
     */
    fun show(open: Boolean, reason: String, guide: Boolean = false) {
        val s = _ui.value
        val showsGuide = open && guide
        if (s.open == open && s.guide == showsGuide) return
        if (open && !s.open && job == null && ChatConversation.idle(history, clock.elapsedRealtimeMs())) startFresh(REASON_IDLE)
        _ui.value = _ui.value.copy(open = open, guide = showsGuide)
        GhLog.evt("chupi_chat", "state" to if (open) "open" else "closed", "reason" to reason, "guide" to showsGuide)
        if (open && !showsGuide) conversationShown() else stopTicker()
    }

    /** Chupi chirps [line] while the box is open (D56: each question and line of its trip finder), a phrase a sentence. */
    fun say(line: String) {
        chirp(TalkPhrases().take(line, true))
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

    /** Debug builds swap the gate (DBG `chupi_gate`): the count is forgotten and, with the box open, asked for again. */
    fun useGate(next: ChupiGate?) {
        gate = next
        quotaRequest += 1
        quotaJob?.cancel()
        quotaJob = null
        quota = QuotaState(gate = next != null)
        publishQuota()
        if (conversationOpen()) checkQuota(REASON_DEBUG)
    }

    /** Starts the conversation fresh, an answer on its way included ([reason]: `off`, `debug`). */
    fun reset(reason: String) {
        request += 1
        job?.cancel()
        job = null
        startFresh(reason)
    }

    /** The box's Try again, after a check that failed. */
    fun retryQuota() {
        checkQuota(REASON_RETRY)
    }

    /**
     * Asks the gate for this headset's count ([reason]: `open`, `tick`, `answer`, `retry`, `debug`), unless a check is on
     * its way or the build has no gate. A failed check forgets the count, so a stale one never lets a question out.
     */
    fun checkQuota(reason: String) {
        val g = gate ?: return
        if (quotaJob != null) return
        quota = quota.checking()
        publishQuota()
        val id = ++quotaRequest
        val startMs = clock.uptimeMs()
        quotaJob =
            scope.launch {
                val reply =
                    try {
                        g.quota()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: RuntimeException) {
                        // Anything unexpected is trouble, never a count: the box offers Try again.
                        GateReply.Failed(QuotaTrouble.HTTP, e.javaClass.simpleName)
                    }
                if (id != quotaRequest) return@launch
                quotaJob = null
                val ms = clock.uptimeMs() - startMs
                when (reply) {
                    is GateReply.Quota -> {
                        quota = quota.answered(reply.answer, clock.elapsedRealtimeMs())
                        val a = reply.answer
                        GhLog.evt(
                            "chupi_quota",
                            "result" to "ok",
                            "open" to a.open,
                            "limit" to a.limit,
                            "used" to a.used,
                            "left" to a.left,
                            "wait_ms" to (a.waitMs ?: -1L),
                            "paused" to a.paused,
                            "source" to g.name,
                            "reason" to reason,
                            "ms" to ms,
                        )
                    }
                    is GateReply.Failed -> {
                        quota = quota.failed(reply.trouble)
                        GhLog.evt(
                            "chupi_quota",
                            "result" to "failed",
                            "trouble" to reply.trouble.code,
                            "detail" to (reply.detail ?: "-"),
                            "source" to g.name,
                            "reason" to reason,
                            "ms" to ms,
                        )
                    }
                }
                publishQuota()
            }
    }

    /**
     * Sends [raw] (typed, or DBG `chupi_ask`), trimmed and cut at MAX_QUESTION_CHARS. Refused (false) while an answer
     * is on its way, when it's blank, without a source, or unless the gate's fresh answer leaves a question free
     * (`chupi_ask_refused`).
     */
    fun send(raw: String): Boolean {
        val question = raw.trim().take(ChupiChatConfig.MAX_QUESTION_CHARS)
        val src = source
        if (question.isEmpty() || job != null) return false
        val view = QuotaView.of(quota, clock.elapsedRealtimeMs())
        if (src == null || !view.canAsk) {
            GhLog.evt("chupi_ask_refused", "reason" to if (src == null) REFUSED_NO_SOURCE else view.line.code, "gate" to (gate?.name ?: NO_GATE))
            publishQuota()
            return false
        }
        val nowMs = clock.elapsedRealtimeMs()
        // The count's clock (D54): the last answer's internet time plus the elapsed time since, never the headset's date.
        val countAtMs = quota.gateNowMs(nowMs)
        ChatConversation.freshReason(history, nowMs)?.let { startFresh(it.code, clear = it != FreshReason.FIRST) }
        val pending = ChatConversation.ask(history, question, clock.today(), nowMs)
        val turn = pending.questions + 1
        val reply = ChatLine(nextId++, Speaker.CHUPI, "")
        _ui.value = _ui.value.copy(lines = _ui.value.lines + ChatLine(nextId++, Speaker.YOU, question) + reply, waiting = true, streaming = false)
        GhLog.evt("chupi_asked", "turn" to turn, "chars" to question.length)
        host?.onChatThinking(true)
        val id = ++request
        val counter = gate as? QuestionCounter
        job = scope.launch { answer(src, pending, turn, reply.id, id, counter, countAtMs) }
        return true
    }

    private suspend fun answer(src: ChatSource, pending: ChatHistory, turn: Int, replyId: Long, id: Long, counter: QuestionCounter?, countAtMs: Long?) {
        // A counter counts the question before Claude is asked (D54); a full window stops it here.
        if (counter != null && (countAtMs == null || !counter.take(countAtMs))) {
            host?.onChatThinking(false)
            _ui.value = _ui.value.copy(lines = _ui.value.lines.dropLast(2))
            GhLog.evt("chupi_ask_refused", "reason" to REFUSED_COUNT, "gate" to (gate?.name ?: NO_GATE))
            if (id == request) {
                job = null
                _ui.value = _ui.value.copy(waiting = false, streaming = false)
                checkQuota(REASON_ANSWER)
            }
            return
        }
        if (counter != null) GhLog.evt("chupi_counted", "turn" to turn, "gate" to (gate?.name ?: NO_GATE))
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
                    // Claude never took it (offline, an HTTP error, the prompt's fetch): the question doesn't count (D54).
                    if (counter != null && countAtMs != null && !answer.reachedClaude) {
                        counter.giveBack(countAtMs)
                        GhLog.evt("chupi_given_back", "turn" to turn, "reason" to answer.failure.code)
                    }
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
                is ChatAnswer.Refused -> {
                    follower.cancel()
                    if (counter != null && countAtMs != null) counter.giveBack(countAtMs)
                    // The gate didn't take it (used up, paused, not open): the question goes, and the count says why.
                    host?.onChatThinking(false)
                    _ui.value = _ui.value.copy(lines = _ui.value.lines.filter { it.id != replyId && it.id != replyId + 1 })
                    GhLog.evt("chupi_ask_refused", "reason" to answer.error.code, "gate" to (gate?.name ?: NO_GATE))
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
        // The gate counted (or gave back) the question: what's left comes from it, never from here.
        if (id == request) checkQuota(REASON_ANSWER)
    }

    /** The conversation shows: check the count when it's due (or after a failed check), and keep it current while open. */
    private fun conversationShown() {
        val now = clock.elapsedRealtimeMs()
        if (quota.needsCheck(now) || quota.trouble != null) checkQuota(REASON_OPEN) else publishQuota()
        if (ticker != null || gate == null) return
        ticker =
            scope.launch {
                while (true) {
                    delay(ChupiQuotaConfig.TICK_MS)
                    publishQuota()
                    if (quota.needsCheck(clock.elapsedRealtimeMs())) checkQuota(REASON_TICK)
                }
            }
    }

    private fun stopTicker() {
        ticker?.cancel()
        ticker = null
    }

    private fun conversationOpen(): Boolean = _ui.value.open && !_ui.value.guide

    private fun publishQuota() {
        _ui.value = _ui.value.copy(quota = QuotaView.of(quota, clock.elapsedRealtimeMs()))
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

        /** `chupi_quota reason`. */
        const val REASON_OPEN = "open"
        const val REASON_TICK = "tick"
        const val REASON_ANSWER = "answer"
        const val REASON_RETRY = "retry"

        /** `chupi_ask_refused reason` without an answer source (no keys), and `gate` without one. */
        const val REFUSED_NO_SOURCE = "no_source"

        /** `chupi_ask_refused reason` when the counter found the window full as the question was taken (D54). */
        const val REFUSED_COUNT = "count_full"
        const val NO_GATE = "none"

        /** `chupi_chat reason` for the closes that come from outside Chupi. */
        const val CLOSE_BUTTON = "close"
        const val CLOSE_SETTINGS = "settings"
        const val CLOSE_GLOBE = "globe"
    }
}
