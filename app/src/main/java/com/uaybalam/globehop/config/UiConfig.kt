package com.uaybalam.globehop.config

import androidx.compose.ui.unit.dp

/** 2D sizes from UI-01, UI-07, SP-03 and SP-11, matching the mockups (px = dp). */
object UiConfig {
    // SearchWindow (UI-01, SP-01)
    val SEARCH_WIDTH = 1280.dp
    val SEARCH_HEIGHT = 272.dp
    val SEARCH_PADDING = 24.dp

    /** The windows' corner, the mockups' 32 dp: their dark panels are clipped to it (D34). */
    val WINDOW_CORNER = 32.dp
    val ROW_GAP = 16.dp
    val ROW1_HEIGHT = 56.dp
    val ROW2_HEIGHT = 88.dp
    val ROW3_HEIGHT = 48.dp
    val TRIP_TYPE_WIDTH = 200.dp
    val PASSENGERS_WIDTH = 140.dp
    val FIELD_WIDTH = 288.dp

    /** The mockups' 22 dp corner (docs/ui/05): the airport fields, the date buttons, Search flights and Show globe. */
    val FIELD_CORNER = 22.dp
    val DATE_BUTTON_WIDTH = 168.dp
    val SEARCH_BUTTON_WIDTH = 184.dp
    val GROUP_GAP = 24.dp
    val ITEM_GAP = 8.dp

    // The date panel (UI-04, FR-05, docs/ui/04): an Augment in front of SearchWindow, hanging below it
    val DATES_PANEL_WIDTH = 560.dp
    val DATES_PANEL_PADDING = 28.dp
    val DATES_PANEL_CORNER = 32.dp
    val DATES_PANEL_GAP = 16.dp

    /** The panel's top below SearchWindow's top: just above row 2, as on docs/ui/04. */
    val DATES_PANEL_DROP = 80.dp

    /** How far the panel sits in front of SearchWindow: the design guideline's depth for an Augment before its window. */
    val DATES_PANEL_LIFT = 16.dp

    // The fares window (D28): right of SearchWindow, with one row per itinerary and its airline's logo
    val FARES_WIDTH = 560.dp
    val FARES_HEIGHT = 640.dp
    val FARES_PADDING = 20.dp
    val FARES_GAP = 8.dp
    val FARE_LOGO = 40.dp

    // The Trips window (D30, SP-20, UI-32 to UI-35; docs/ui/12): the saved trips in a sidebar beside one trip's details
    val TRIPS_WIDTH = 1440.dp
    val TRIPS_HEIGHT = 860.dp
    val TRIPS_SIDEBAR_WIDTH = 380.dp
    val TRIPS_SIDEBAR_TOP = 24.dp
    val TRIPS_SIDEBAR_SIDE = 16.dp
    val TRIPS_HEADING_TOP = 4.dp
    val TRIPS_HEADING_SIDE = 8.dp
    val TRIPS_HEADING_BOTTOM = 10.dp
    val TRIPS_HEADING_GAP = 10.dp
    val TRIP_CARD_GAP = 8.dp
    val TRIP_CARD_CORNER = 18.dp
    val TRIP_CARD_PADDING_V = 14.dp
    val TRIP_CARD_PADDING_H = 16.dp
    val TRIP_CARD_LINE_GAP = 3.dp
    val NEW_BADGE_CORNER = 10.dp
    val NEW_BADGE_PADDING = 8.dp
    val DIVIDER = 1.dp
    val TRIPS_HEADER_TOP = 26.dp
    val TRIPS_HEADER_END = 24.dp
    val TRIPS_DETAIL_PADDING = 32.dp
    val TRIPS_BODY_TOP = 20.dp
    val TRIPS_BODY_BOTTOM = 28.dp
    val TRIPS_SECTION_GAP = 20.dp
    val TRIPS_RIGHT_COLUMN = 400.dp
    val TRIPS_CARD_CORNER = 24.dp
    val TRIPS_CARD_PADDING_V = 20.dp
    val TRIPS_CARD_PADDING_H = 22.dp
    val TRIPS_CARD_GAP = 14.dp
    val TRIPS_ROW_GAP = 10.dp

    /**
     * Destination details (D31, UI-37 to UI-40; docs/ui/13): the tab row under the header, with Things to do's filters at
     * its end, About's banner, and the places grid. Every filter segment is as wide as the widest shown label plus
     * PLACE_FILTER_PADDING_H a side (the board's `padding: 0 18px`), and the filter keeps TRIPS_FILTER_GAP from the tabs.
     */
    val TRIPS_TAB_ROW_TOP = 18.dp
    val TRIPS_TAB_WIDTH = 156.dp
    val PLACE_FILTER_PADDING_H = 18.dp
    val TRIPS_FILTER_GAP = 16.dp
    val TRIPS_BANNER_HEIGHT = 132.dp
    val PLACE_IMAGE_HEIGHT = 156.dp
    const val PLACE_COLUMNS = 3
    val PLACE_CARD_CORNER = 20.dp
    val PLACE_GRID_GAP = 16.dp
    val PLACE_CARD_PADDING_H = 16.dp
    val PLACE_CARD_PADDING_V = 14.dp
    val PLACE_CARD_LINE_GAP = 2.dp

    /** About's summary: about six lines show, filling the right column beside When you land; a longer one scrolls. */
    val ABOUT_SUMMARY_MAX_HEIGHT = 168.dp
    val SCROLL_INDICATOR_GAP = 12.dp

    /** How far the summary's edge fades while there's more of it above or below. */
    val ABOUT_SUMMARY_FADE = 28.dp

    /**
     * Plan my trip (D38, docs/ui/15_trips_plan, board 4b). The plan: the header's stepper and Plan again, "Your plan" with
     * the paging, and PLAN_DAY_WIDTH day columns PLAN_COLUMN_GAP apart; ‹ › scroll by PLAN_PAGE_SIZE days. Its stops are
     * PLAN_STOP_CORNER cards with a PLAN_STOP_PHOTO photo for a place, and the flights' pinned stops a PLAN_ICON_CIRCLE
     * plane. The ask card is PLAN_ASK_WIDTH wide, with a PLAN_ASK_ICON_CIRCLE icon.
     */
    val PLAN_HEADER_TOP = 16.dp
    val PLAN_HEADER_GAP = 14.dp
    val PLAN_TITLE_TOP = 18.dp
    val PLAN_TITLE_GAP = 10.dp
    val PLAN_PAGER_GAP = 12.dp
    val PLAN_ROW_TOP = 14.dp
    val PLAN_DAY_WIDTH = 300.dp
    val PLAN_COLUMN_GAP = 16.dp
    const val PLAN_PAGE_SIZE = 3
    val PLAN_DAY_CORNER = 22.dp
    val PLAN_DAY_PADDING = 12.dp
    val PLAN_DAY_HEADER_SIDE = 4.dp
    val PLAN_DAY_HEADER_BOTTOM = 10.dp
    val PLAN_STOP_GAP = 10.dp
    val PLAN_STOP_CORNER = 14.dp
    val PLAN_STOP_PADDING = 12.dp
    val PLAN_STOP_LINE_GAP = 2.dp
    val PLAN_STOP_PHOTO = 48.dp
    val PLAN_STOP_PHOTO_CORNER = 10.dp
    val PLAN_ICON_CIRCLE = 36.dp
    val PLAN_ICON = 18.dp
    val PLAN_LOCK_ICON = 16.dp
    val PLAN_FOOTER_TOP = 12.dp
    val PLAN_FOOTER_BOTTOM = 20.dp
    val PLAN_BUTTON_START = 18.dp
    val PLAN_BUTTON_END = 22.dp
    val PLAN_ASK_CORNER = 24.dp
    val PLAN_ASK_WIDTH = 560.dp
    val PLAN_ASK_GAP = 18.dp
    val PLAN_ASK_STEPPER_GAP = 10.dp
    val PLAN_ASK_ICON_CIRCLE = 72.dp
    val PLAN_ASK_ICON = 32.dp
    val PLAN_ASK_BUTTON_START = 24.dp
    val PLAN_ASK_BUTTON_END = 28.dp

    /**
     * Editing the plan (D39, board 4b). Movable stops lead with a PLAN_GRIP grip, PLAN_GRIP_GAP from the text, and start
     * PLAN_STOP_PADDING_START in. While a stop is lifted, the PLAN_DROP_SLOT "Drop here" slot opens where it would land,
     * the lifted card is tilted PLAN_DRAG_TILT degrees with a PLAN_DRAG_SHADOW shadow, and a release that lands nowhere
     * fades it in PLAN_DRAG_FADE_MS (as PICO's own drags fade). Within PLAN_EDGE_BAND of the row's sides, or of a
     * column's top and bottom, the days or the stops scroll, up to PLAN_EDGE_SPEED a second. The foot strip under the
     * row is PLAN_FOOT tall: the footnote, or the remove area while a stop is lifted. "Add a stop" sits PLAN_ADD_TOP under
     * a day's stops. A DBG frozen drag draws the lifted card PLAN_DRAG_DEBUG_X and PLAN_DRAG_DEBUG_Y off the slot.
     */
    val PLAN_GRIP = 16.dp
    val PLAN_GRIP_GAP = 8.dp
    val PLAN_STOP_PADDING_START = 8.dp
    val PLAN_DROP_SLOT = 84.dp
    const val PLAN_DRAG_TILT = -3f
    val PLAN_DRAG_SHADOW = 28.dp
    const val PLAN_DRAG_FADE_MS = 150
    val PLAN_EDGE_BAND = 72.dp
    val PLAN_EDGE_SPEED = 900.dp
    val PLAN_FOOT = 56.dp
    val PLAN_ADD_TOP = 10.dp
    val PLAN_HINT_GAP = 8.dp
    val PLAN_TITLE_DIVIDER = 28.dp
    val PLAN_DRAG_DEBUG_X = 24.dp
    val PLAN_DRAG_DEBUG_Y = (-18).dp

    /** Add a stop's sheet (D39): its places list is at most PLAN_SHEET_LIST tall, and it scrolls. */
    val PLAN_SHEET_WIDTH = 560.dp
    val PLAN_SHEET_LIST = 360.dp
    val PLAN_SHEET_GAP = 16.dp

    /** The search bar's Trips pill (UI-30, docs/ui/mockups/FindDates): its icon, paddings and count badge. */
    val TRIPS_PILL_ICON = 22.dp
    val TRIPS_PILL_START = 18.dp
    val TRIPS_PILL_END = 14.dp
    val TRIPS_COUNT_BADGE = 28.dp
    val TRIPS_COUNT_GAP = 8.dp

    /** Messages without Undo in the Trips window (UI-36). */
    const val TRIPS_MESSAGE_MS = 4000L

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
