package com.uaybalam.globehop.ui.volumes.perch

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.IconButton
import com.pico.spatial.ui.design.IconButtonDefaults
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.TextField
import com.pico.spatial.ui.design.TextFieldDefaults
import com.pico.spatial.ui.foundation.geometry.DpOffset3D
import com.pico.spatial.ui.foundation.geometry.NormalizedPoint3D
import com.pico.spatial.ui.foundation.window.Augment
import com.pico.spatial.ui.foundation.window.AugmentContentAlignment
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.companion.chat.ChatTrouble
import com.uaybalam.globehop.core.companion.quota.QuotaLine
import com.uaybalam.globehop.core.companion.quota.QuotaView
import com.uaybalam.globehop.core.companion.quota.WaitParts
import com.uaybalam.globehop.core.config.ChupiChatConfig
import com.uaybalam.globehop.domain.ChatLine
import com.uaybalam.globehop.domain.ChatUi
import com.uaybalam.globehop.domain.ChupiChat
import com.uaybalam.globehop.domain.Speaker
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.platform.LocalAppLocale
import com.uaybalam.globehop.ui.common.FinderContent
import com.uaybalam.globehop.ui.common.ToolIcon
import com.uaybalam.globehop.ui.common.probeContainerSize
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import com.uaybalam.globehop.ui.theme.darkPanel
import com.uaybalam.globehop.ui.windows.search.DockScaled
import com.uaybalam.globehop.ui.windows.search.scaled

/**
 * Chupi's chat box (D50 C4, boards 30 and 32 without the suggestion chips): an Augment of the perch window, above
 * it, so it stays clear of the controls column and faces you. It's focusable, so its field takes the system
 * keyboard, as the dock's does; Send (or the keyboard's enter key) sends and closes the keyboard so you can read the
 * reply. Glass off, the dark panel, drawn at DOCK_SCALE like the preview's Augments. While the first-launch
 * walk-through runs (D51) it shows the walk-through's card ([guide]) in place of the conversation, with no close button.
 * The field shows only while World Hop's gate leaves a question free (D53, board 40); otherwise its place shows the
 * daily questions' dots and why none can be asked. The window keeps one size whatever it shows, the box at its foot
 * (UiConfig.CHAT_WINDOW_HEIGHT), so its text never stretches as a card changes or an answer grows.
 */
@Composable
fun ChatBubbleAugment(chat: ChupiChat, guide: @Composable ColumnScope.() -> Unit) {
    val ui by chat.ui.collectAsStateWithLifecycle()
    if (!ui.open) return
    Augment(
        // At the perch window's middle in depth, over Chupi on its branch: at its front face (z 1) the box floated in front
        // of Chupi (the human, 2026-11-26).
        anchor = NormalizedPoint3D(HALF, 0f, UiConfig.CHAT_ANCHOR_DEPTH),
        alignment = AugmentContentAlignment.BottomCenter,
        offset = DpOffset3D(0.dp, -scaled(UiConfig.CHAT_GAP), 0.dp),
        cornerRadius = scaled(UiConfig.CHAT_CORNER),
        enableMaterialBackground = false,
        // Focusable, so a field in the box takes the system keyboard: the chat's (C4) or the trip finder's Somewhere else (D56).
        focusable = true,
    ) {
        DockScaled {
            Box(modifier = Modifier.size(UiConfig.TOUR_WELCOME_WIDTH, UiConfig.CHAT_WINDOW_HEIGHT), contentAlignment = Alignment.BottomCenter) {
                when {
                    ui.guide -> GuideBox(guide)
                    ChupiChatConfig.CHAT_ON -> ChatBox(ui, chat)
                    else -> FinderBox(chat)
                }
            }
        }
    }
}

/** Chupi's offline trip finder in the box (D56): "CHUPI" with the chirp mark and the close button, over the finder. */
@Composable
private fun FinderBox(chat: ChupiChat) {
    Column(
        modifier =
            Modifier.width(UiConfig.TOUR_WELCOME_WIDTH)
                .darkPanel(UiConfig.CHAT_CORNER)
                .probeContainerSize(FINDER_PROBE)
                .padding(start = UiConfig.CHAT_PADDING_H, end = UiConfig.CHAT_PADDING_H, top = UiConfig.CHAT_PADDING_TOP, bottom = UiConfig.CHAT_PADDING_BOTTOM),
        verticalArrangement = Arrangement.spacedBy(UiConfig.TOUR_CARD_GAP),
    ) {
        Header(onClose = { chat.close(ChupiChat.CLOSE_BUTTON) })
        FinderContent(inTour = false)
    }
}

@Composable
private fun ChatBox(ui: ChatUi, chat: ChupiChat) {
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val field = remember { FocusRequester() }
    var text by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(chat) { chat.focusRequests.collect { runCatching { field.requestFocus() } } }
    val send = {
        if (chat.send(text)) {
            text = ""
            keyboard?.hide()
            focusManager.clearFocus(force = true)
            GhLog.evt("keyboard_closed", "reason" to "chat_send")
        }
    }
    Column(
        modifier =
            Modifier.width(UiConfig.CHAT_WIDTH)
                .darkPanel(UiConfig.CHAT_CORNER)
                .probeContainerSize(CHAT_PROBE)
                .padding(start = UiConfig.CHAT_PADDING_H, end = UiConfig.CHAT_PADDING_H, top = UiConfig.CHAT_PADDING_TOP, bottom = UiConfig.CHAT_PADDING_BOTTOM),
        verticalArrangement = Arrangement.spacedBy(UiConfig.CHAT_SPACING),
    ) {
        Header(onClose = { chat.close(ChupiChat.CLOSE_BUTTON) })
        Lines(ui)
        // The field shows only while the gate's fresh answer leaves a question free (D53); otherwise its place says why.
        if (ui.canAsk) {
            QuotaCount(ui.quota)
            Field(text = text, onText = { text = it.take(ChupiChatConfig.MAX_QUESTION_CHARS) }, canSend = text.isNotBlank() && !ui.waiting, onSend = send, focus = field)
        } else {
            QuotaNotice(ui.quota, onRetry = chat::retryQuota)
        }
    }
}

/** "2 of 3 questions left" with its dots, over the field (D53, board 40). */
@Composable
private fun QuotaCount(quota: QuotaView) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = UiConfig.CHAT_FIELD_PADDING_START),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(UiConfig.QUOTA_GAP),
    ) {
        QuotaDots(quota)
        Text(text = quotaLine(quota), style = PicoTheme.typography.bodySmall, color = GlobeHopColors.onPanelSecondary)
    }
}

/**
 * In the field's place while no question can be asked (D53, board 40): the dots and why (questions open soon, used up
 * with the wait, offline, the gate's trouble, a pause), with Try again after a failed check. Spoken as it changes.
 */
@Composable
private fun QuotaNotice(quota: QuotaView, onRetry: () -> Unit) {
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(UiConfig.CHAT_FIELD_CORNER))
                .background(GlobeHopColors.panelFill)
                .padding(horizontal = UiConfig.CHAT_FIELD_PADDING_START, vertical = UiConfig.QUOTA_PADDING_V),
        verticalArrangement = Arrangement.spacedBy(UiConfig.QUOTA_GAP),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiConfig.QUOTA_GAP)) {
            QuotaDots(quota)
            Text(
                text = quotaLine(quota),
                style = PicoTheme.typography.bodyMedium,
                color = GlobeHopColors.onPanel,
                modifier = Modifier.weight(1f).semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
        if (quota.canRetry) {
            Button(
                onClick = onRetry,
                modifier = Modifier.align(Alignment.End),
                size = ButtonDefaults.buttonSize(height = UiConfig.MIN_TARGET),
                shape = RoundedCornerShape(UiConfig.MIN_TARGET / 2),
                colors = ButtonDefaults.buttonColors(containerColor = GlobeHopColors.action, contentColor = PicoTheme.colorScheme.labelPrimaryLight),
            ) {
                Text(text = stringResource(R.string.chupi_quota_retry))
            }
        }
    }
}

/** A dot per question: the free ones Cobalt Light, the used ones dim; all dim before the gate has answered. */
@Composable
private fun QuotaDots(quota: QuotaView) {
    val free = quota.left ?: 0
    Row(horizontalArrangement = Arrangement.spacedBy(UiConfig.QUOTA_DOT_GAP), verticalAlignment = Alignment.CenterVertically) {
        repeat(quota.limit) { i ->
            Box(
                modifier =
                    Modifier.size(UiConfig.QUOTA_DOT)
                        .clip(CircleShape)
                        .background(if (i < free) GlobeHopColors.quotaFree else GlobeHopColors.quotaUsed),
            )
        }
    }
}

@Composable
private fun quotaLine(q: QuotaView): String =
    when (q.line) {
        QuotaLine.OPENS_SOON -> pluralStringResource(R.plurals.chupi_quota_opens_soon, q.limit, q.limit)
        QuotaLine.CHECKING -> stringResource(R.string.chupi_quota_checking)
        QuotaLine.OFFLINE -> stringResource(R.string.chupi_quota_offline)
        QuotaLine.TROUBLE -> stringResource(R.string.chupi_quota_trouble)
        QuotaLine.LEFT -> pluralStringResource(R.plurals.chupi_quota_left, q.limit, q.left ?: 0, q.limit)
        QuotaLine.USED_UP -> pluralStringResource(R.plurals.chupi_quota_used_up, q.limit, q.limit, waitText(q.waitMs ?: 0L))
        QuotaLine.PAUSED -> stringResource(R.string.chupi_quota_paused)
    }

/** "5 h 13 min", "5 h" or "13 min", rounded up to the minute. */
@Composable
private fun waitText(ms: Long): String {
    val w = WaitParts.of(ms)
    return when {
        w.hours > 0 && w.minutes > 0 -> stringResource(R.string.chupi_quota_wait_hours_minutes, w.hours, w.minutes)
        w.hours > 0 -> stringResource(R.string.chupi_quota_wait_hours, w.hours)
        else -> stringResource(R.string.chupi_quota_wait_minutes, w.minutes)
    }
}

/** The walk-through in Chupi's box (D51, boards 34–38): "CHUPI" and the chirp mark over the card's content. */
@Composable
private fun GuideBox(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier =
            Modifier.width(UiConfig.TOUR_WELCOME_WIDTH)
                .darkPanel(UiConfig.CHAT_CORNER)
                .probeContainerSize(CHAT_PROBE)
                .padding(start = UiConfig.CHAT_PADDING_H, end = UiConfig.CHAT_PADDING_H, top = UiConfig.CHAT_PADDING_TOP, bottom = UiConfig.CHAT_PADDING_BOTTOM),
        verticalArrangement = Arrangement.spacedBy(UiConfig.TOUR_CARD_GAP),
    ) {
        Header(onClose = null)
        content()
    }
}

/** "CHUPI" with the chirp mark (board 30), and the close button (none while it guides). */
@Composable
private fun Header(onClose: (() -> Unit)?) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
        Text(
            text = stringResource(R.string.chupi_chat_title).uppercase(LocalAppLocale.current.locale),
            style = PicoTheme.typography.labelLarge,
            color = GlobeHopColors.chatLabel,
        )
        Icon(painter = painterResource(R.drawable.ic_gh_chirp), contentDescription = null, tint = GlobeHopColors.chatLabel, modifier = Modifier.size(UiConfig.SMALL_ICON))
        Box(modifier = Modifier.weight(1f))
        if (onClose != null) ToolIcon(icon = R.drawable.ic_gh_clear, label = R.string.chupi_chat_close, enabled = true, onClick = onClose)
    }
}

/**
 * The greeting, then the conversation, newest at the bottom (the list is laid out from the bottom). A new line, or a
 * reply growing as it streams, scrolls the newest into view: a lazy list otherwise keeps the line you were looking at
 * where it was, and the new ones stayed out of sight (the emulator, 2026-11-23).
 */
@Composable
private fun Lines(ui: ChatUi) {
    val greeting = stringResource(R.string.chupi_chat_greeting)
    val newestFirst = remember(ui.lines) { ui.lines.asReversed() }
    val list = rememberLazyListState()
    val newest = ui.lines.lastOrNull()
    LaunchedEffect(ui.lines.size, newest?.text?.length, newest?.trouble, ui.waiting) { list.scrollToItem(0) }
    LazyColumn(
        modifier = Modifier.fillMaxWidth().heightIn(max = UiConfig.CHAT_LINES_MAX_HEIGHT),
        state = list,
        reverseLayout = true,
        verticalArrangement = Arrangement.spacedBy(UiConfig.CHAT_LINE_GAP),
    ) {
        items(newestFirst, key = { it.id }) { line -> Line(line, ui.waiting) }
        item(key = GREETING_KEY) { ChupiText(greeting) }
    }
}

@Composable
private fun Line(line: ChatLine, waiting: Boolean) {
    when {
        line.from == Speaker.YOU -> YouText(line.text)
        line.trouble != null -> ChupiText(stringResource(troubleLine(line.trouble)), secondary = true)
        line.text.isEmpty() && waiting -> ThinkingDots()
        else -> ChupiText(line.text)
    }
}

/** Your question: a pill on the right (board 32). */
@Composable
private fun YouText(text: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(start = UiConfig.CHAT_YOU_INSET), horizontalArrangement = Arrangement.End) {
        Text(
            text = text,
            style = PicoTheme.typography.bodyMedium,
            modifier =
                Modifier.clip(RoundedCornerShape(UiConfig.CHAT_YOU_CORNER))
                    .background(GlobeHopColors.chatYou)
                    .padding(horizontal = UiConfig.CHAT_YOU_PADDING_H, vertical = UiConfig.CHAT_YOU_PADDING_V),
        )
    }
}

@Composable
private fun ChupiText(text: String, secondary: Boolean = false) {
    Text(
        text = text,
        style = PicoTheme.typography.bodyLarge,
        color = if (secondary) GlobeHopColors.onPanelSecondary else GlobeHopColors.onPanel,
        overflow = TextOverflow.Clip,
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
    )
}

/** Three dots bouncing in turn while Chupi waits for its first words; spoken as "Chupi is thinking". */
@Composable
private fun ThinkingDots() {
    val label = stringResource(R.string.chupi_chat_thinking)
    val beat = rememberInfiniteTransition(label = "chupi_thinking")
    val phase by beat.animateFloat(
        initialValue = 0f,
        targetValue = DOTS.toFloat(),
        animationSpec = infiniteRepeatable(tween(UiConfig.CHAT_DOT_MS, easing = LinearEasing), RepeatMode.Restart),
        label = "chupi_thinking_phase",
    )
    Row(
        modifier = Modifier.padding(vertical = UiConfig.CHAT_DOT_LIFT).semantics { contentDescription = label },
        horizontalArrangement = Arrangement.spacedBy(UiConfig.CHAT_DOT),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(DOTS) { i ->
            // The dot whose turn it is lifts and brightens.
            val lift = (1f - kotlin.math.abs(phase - i - HALF) * 2f).coerceIn(0f, 1f)
            Box(
                modifier =
                    Modifier.offset(y = -UiConfig.CHAT_DOT_LIFT * lift)
                        .size(UiConfig.CHAT_DOT)
                        .alpha(DOT_DIM + (1f - DOT_DIM) * lift)
                        .clip(CircleShape)
                        .background(GlobeHopColors.onPanelSecondary),
            )
        }
    }
}

/** "Ask Chupi…" with Send (board 30). */
@Composable
private fun Field(text: String, onText: (String) -> Unit, canSend: Boolean, onSend: () -> Unit, focus: FocusRequester) {
    Row(
        modifier =
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(UiConfig.CHAT_FIELD_CORNER))
                .background(GlobeHopColors.panelFill)
                .padding(start = UiConfig.CHAT_FIELD_PADDING_START),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextField(
            value = text,
            onValueChange = onText,
            modifier = Modifier.weight(1f).focusRequester(focus),
            // The field's default placeholder was barely readable on the dark panel (the emulator, 2026-11-23): board 30's light grey.
            placeholder = {
                Text(text = stringResource(R.string.chupi_chat_hint), color = GlobeHopColors.onPanelSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            textStyle = PicoTheme.typography.bodyMedium,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            // Whichever action the system keyboard's enter key sends, it sends the question.
            keyboardActions = KeyboardActions(onSend = { onSend() }, onDone = { onSend() }, onGo = { onSend() }),
            singleLine = true,
            colors = TextFieldDefaults.textFieldColors(backgroundColor = Color.Transparent, focusedColor = Color.Transparent),
        )
        IconButton(
            onClick = onSend,
            enabled = canSend,
            size = IconButtonDefaults.iconButtonSize(UiConfig.MIN_TARGET),
            colors = IconButtonDefaults.iconButtonColors(containerColor = GlobeHopColors.action, contentColor = PicoTheme.colorScheme.labelPrimaryLight),
        ) {
            Icon(painter = painterResource(R.drawable.ic_gh_send), contentDescription = stringResource(R.string.chupi_chat_send))
        }
    }
}

private fun troubleLine(trouble: ChatTrouble): Int =
    when (trouble) {
        ChatTrouble.OFFLINE -> R.string.chupi_trouble_offline
        ChatTrouble.BUSY -> R.string.chupi_trouble_busy
        ChatTrouble.TANGLED -> R.string.chupi_trouble_tangled
        ChatTrouble.DECLINED -> R.string.chupi_trouble_declined
        ChatTrouble.TOO_LONG -> R.string.chupi_trouble_too_long
    }

private const val HALF = 0.5f
private const val DOTS = 3
private const val DOT_DIM = 0.35f
private const val GREETING_KEY = -1L
private const val CHAT_PROBE = "chupi_chat"
private const val FINDER_PROBE = "chupi_finder"
