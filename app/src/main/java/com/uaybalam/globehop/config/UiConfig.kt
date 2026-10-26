package com.uaybalam.globehop.config

import androidx.compose.ui.unit.dp

/** 2D sizes from UI-01, UI-07, SP-03 and SP-11, matching the mockups (px = dp). */
object UiConfig {
    // SearchWindow (UI-01, SP-01)
    val SEARCH_WIDTH = 1280.dp
    val SEARCH_HEIGHT = 272.dp
    val SEARCH_PADDING = 24.dp
    val ROW_GAP = 16.dp
    val ROW1_HEIGHT = 56.dp
    val ROW2_HEIGHT = 88.dp
    val ROW3_HEIGHT = 48.dp
    val TRIP_TYPE_WIDTH = 200.dp
    val PASSENGERS_WIDTH = 140.dp
    val FIELD_WIDTH = 288.dp
    val FIELD_CORNER = 22.dp
    val DATE_BUTTON_WIDTH = 168.dp
    val SEARCH_BUTTON_WIDTH = 184.dp
    val GROUP_GAP = 24.dp
    val ITEM_GAP = 8.dp

    // Suggestions (UI-02, SP-07) and the candidate list (UI-08)
    val POPUP_OFFSET = 8.dp
    val SUGGESTIONS_WIDTH = 520.dp
    val CANDIDATES_WIDTH = 560.dp

    /** FR-10's "No airports here" snack (4 s). */
    const val NO_AIRPORTS_SNACK_MS = 4000L

    // SP-11: every 2D target is at least this big.
    val MIN_TARGET = 56.dp
    val ICON = 24.dp
    val SMALL_ICON = 20.dp

    // GlobeToolbar (UI-07)
    val LEVEL_NAME_WIDTH = 140.dp
    val SEGMENT_ITEM_WIDTH = 96.dp
    val TOOLBAR_DIVIDER_HEIGHT = 32.dp
    val TOOLBAR_GAP = 12.dp

    // SettingsWindow (SP-03, UI-09)
    val SETTINGS_WIDTH = 720.dp
    val SETTINGS_HEIGHT = 760.dp
    val SETTINGS_PADDING = 32.dp
    val SETTINGS_GAP = 24.dp

    // Settings rows and groups (docs/ui/10–11)
    val SETTINGS_TITLE_TOP = 28.dp
    val SETTINGS_TITLE_BOTTOM = 16.dp
    val SETTINGS_CAPTION_GAP = 8.dp
    val SETTINGS_CAPTION_INSET = 4.dp
    val SETTINGS_GROUP_CORNER = 20.dp
    val SETTINGS_ROW_HEIGHT = 60.dp
    val SETTINGS_SEGMENT_ROW_HEIGHT = 72.dp
    val SETTINGS_ROW_PADDING = 18.dp
    val SETTINGS_SEGMENT_WIDTH = 88.dp
    val SETTINGS_ABOUT_GAP = 8.dp

    /** FR-20: two taps on Clear recent searches within this window (Phase 3). */
    const val CONFIRM_ARM_MS = 3000L
}
