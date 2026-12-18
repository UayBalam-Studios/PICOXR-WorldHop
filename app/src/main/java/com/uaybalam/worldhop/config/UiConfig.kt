package com.uaybalam.worldhop.config

import androidx.compose.ui.unit.dp

/** 2D sizes from UI-01, UI-07, SP-03 and SP-11, matching the mockups (px = dp). */
object UiConfig {
    // Shared sizes

    /**
     * Chinese type (D59, PICO's typesetting guide): a role up to CJK_MEDIUM_MAX_SP is Medium, so Han draws in the system's
     * PICO Sans SC Medium rather than a heavy or faked bold; larger SemiBold becomes Bold; no role under CJK_MIN_SP.
     */
    const val CJK_MEDIUM_MAX_SP = 17f
    const val CJK_MIN_SP = 12f

    /** The windows' corner, the mockups' 32 dp: their dark panels are clipped to it (D34). */
    val WINDOW_CORNER = 32.dp

    /** The mockups' 22 dp corner (docs/ui/05), on the windows' larger buttons and fields. */
    val FIELD_CORNER = 22.dp
    val ITEM_GAP = 8.dp

    // The landmark shelf, "Pick a destination" (D43; D51, docs/ui/39 and 35): a planar window right of the globe, a
    // 2-column grid of city cards under its header and region filter. A card has its landmark's picture
    // (SHELF_THUMB_HEIGHT), the name and the city, and a foot SHELF_FOOT_HEIGHT tall: the plane and the airport on the
    // left, the city's other landmarks as overlapping circles on the right (at most SHELF_STACK_MAX, the last "+N" when
    // there are more), each SHELF_STACK_SIZE across with a SHELF_STACK_RING ring that parts it from the one it covers.
    val SHELF_WIDTH = 520.dp
    val SHELF_HEIGHT = 760.dp
    val SHELF_PADDING = 20.dp
    val SHELF_GAP = 14.dp
    val SHELF_HEADER_GAP = 12.dp
    val SHELF_HEADER_INSET = 4.dp
    val SHELF_REGION_HEIGHT = 44.dp
    val SHELF_REGION_PADDING = 4.dp
    val SHELF_REGION_GAP = 4.dp
    val SHELF_REGION_CORNER = 26.dp
    const val SHELF_COLUMNS = 2
    val SHELF_GRID_GAP = 12.dp
    val SHELF_CARD_HEIGHT = 262.dp
    val SHELF_CARD_CORNER = 22.dp
    val SHELF_CARD_PADDING = 12.dp
    val SHELF_THUMB_HEIGHT = 136.dp
    val SHELF_THUMB_CORNER = 14.dp
    val SHELF_CARD_NAME_TOP = 10.dp
    val SHELF_FOOT_HEIGHT = 42.dp
    val SHELF_FOOT_GAP = 8.dp
    val SHELF_FLY_GAP = 6.dp
    val SHELF_PLANE_ICON = 16.dp
    val SHELF_STACK_SIZE = 42.dp
    val SHELF_STACK_OVERLAP = 10.dp
    val SHELF_STACK_RING = 2.dp
    const val SHELF_STACK_MAX = 3
    val SHELF_BADGE_HEIGHT = 20.dp
    val SHELF_BADGE_CORNER = 10.dp
    val SHELF_BADGE_PADDING = 7.dp
    val SHELF_FADE = 56.dp

    // The landmark preview (D43, docs/ui/mockups/V2LmPreview, V2LmAirports): the volume's Augments, its pill on top
    // and its card hanging under it, drawn at PREVIEW_AUGMENT_SCALE (a fixed-scale volume's Augments draw at 0.8 mm a
    // dp, and the volume opens about 1.25 m away; the headset tunes it).
    const val PREVIEW_AUGMENT_SCALE = 1.3f
    val PREVIEW_PILL_HEIGHT = 36.dp
    val PREVIEW_PILL_PADDING_START = 10.dp
    val PREVIEW_PILL_PADDING_END = 14.dp
    val PREVIEW_PILL_GAP = 8.dp
    val PREVIEW_CARD_WIDTH = 440.dp
    val PREVIEW_CARD_CORNER = 28.dp
    val PREVIEW_CARD_GAP = 8.dp
    val PREVIEW_CARD_PADDING_H = 18.dp
    val PREVIEW_CARD_PADDING_TOP = 16.dp
    val PREVIEW_CARD_PADDING_BOTTOM = 18.dp
    val PREVIEW_CARD_SPACING = 10.dp
    val PREVIEW_TITLE_GAP = 12.dp
    val PREVIEW_SECTION_GAP = 6.dp
    val PREVIEW_CODE_HEIGHT = 28.dp
    val PREVIEW_CODE_PADDING = 10.dp
    val PREVIEW_MORE_HEIGHT = 64.dp
    val PREVIEW_MORE_THUMB = 52.dp

    // Chupi's chat box (D50 C4, boards 30 and 32): an Augment over its perch window, drawn at PREVIEW_AUGMENT_SCALE
    // like the preview's (both are fixed-scale volumes); the headset tunes it.
    val CHAT_WIDTH = 420.dp
    val CHAT_CORNER = 28.dp

    /**
     * Its window's size, which never changes: the box is as tall as its content, at the window's foot, and the rest is
     * clear. Resized, the system stretched the old picture into the new size for a moment (the human, 2026-11-29). Room
     * for the longest conversation and the walk-through's welcome, the widest card (TOUR_WELCOME_WIDTH).
     */
    val CHAT_WINDOW_HEIGHT = 560.dp
    val CHAT_GAP = 12.dp

    /** The box's depth on the perch window, normalized (1 is its front face): its middle, where Chupi sits (2026-11-26). */
    const val CHAT_ANCHOR_DEPTH = 0.5f
    val CHAT_PADDING_H = 18.dp
    val CHAT_PADDING_TOP = 14.dp
    val CHAT_PADDING_BOTTOM = 16.dp
    val CHAT_SPACING = 10.dp
    val CHAT_LINES_MAX_HEIGHT = 300.dp
    val CHAT_LINE_GAP = 10.dp
    val CHAT_YOU_CORNER = 16.dp
    val CHAT_YOU_PADDING_H = 14.dp
    val CHAT_YOU_PADDING_V = 8.dp
    val CHAT_YOU_INSET = 48.dp
    val CHAT_FIELD_CORNER = 28.dp
    val CHAT_FIELD_PADDING_START = 18.dp
    val CHAT_DOT = 8.dp
    val CHAT_DOT_LIFT = 4.dp
    const val CHAT_DOT_MS = 900

    // Chupi's daily questions in the box (D53, board 40): a dot per question over the line, in the field's place while
    // no question can be asked; Try again under it after a failed check.
    val QUOTA_DOT = 10.dp
    val QUOTA_DOT_GAP = 6.dp
    val QUOTA_PADDING_V = 12.dp
    val QUOTA_GAP = 10.dp
    val PREVIEW_MORE_CORNER = 16.dp
    val PREVIEW_MORE_PADDING_START = 6.dp
    val PREVIEW_MORE_PADDING_END = 10.dp
    val PREVIEW_AIRPORT_HEIGHT = 44.dp
    const val PREVIEW_AIRPORT_COLUMNS = 2
    val PREVIEW_BUTTON_HEIGHT = 52.dp
    val PREVIEW_BUTTON_CORNER = 26.dp

    // The search dock (D41, docs/ui/mockups/V2Dock): one row in an Augment under the globe
    val DOCK_WIDTH = 656.dp
    val DOCK_HEIGHT = 96.dp
    val DOCK_PADDING = 12.dp
    val DOCK_GAP = 8.dp
    val DOCK_CORNER = 28.dp
    val DOCK_FIELD_WIDTH = 150.dp
    val DOCK_FIELD_HEIGHT = 72.dp
    val DOCK_FIELD_CORNER = 20.dp
    val DOCK_FIELD_PADDING = 14.dp
    val DOCK_CLEAR = 36.dp
    val DOCK_SWAP = 40.dp
    // 168 and 140 (D57, board 52): wide enough for Save plan, in both modes, so the dock doesn't move when they switch.
    val DOCK_DATES_WIDTH = 168.dp
    val DOCK_SEARCH_WIDTH = 140.dp

    /**
     * The dock's, its panels' and the column's dp size, one factor (D41). An Augment of the fixed-scale globe draws at
     * the volume's 0.8 mm a dp (`probe_container id=dock … w_m=0.52`), so at 1.0 the dock came out 0.65 of the globe's
     * width on the emulator; V2 Space draws it at 0.85.
     */
    const val DOCK_SCALE = 1.3f

    // The panels above the dock (D41): its lists, its hint, the dates panel, the browser card; Augments on its plane
    val DOCK_PANEL_GAP = 12.dp
    val DOCK_LIST_WIDTH = 380.dp
    val DOCK_LIST_PADDING = 8.dp
    val DOCK_LIST_CORNER = 24.dp
    val DOCK_LIST_ROW = 60.dp
    val DOCK_HINT_HEIGHT = 40.dp
    val DOCK_HINT_PADDING_START = 12.dp
    val DOCK_HINT_PADDING_END = 16.dp
    val DOCK_HINT_ICON = 18.dp
    val DOCK_CARD_WIDTH = 520.dp

    // The controls column (D41, docs/ui/mockups/V2Space): an Augment left of the globe
    val COLUMN_WIDTH = 72.dp
    val COLUMN_PADDING = 8.dp
    val COLUMN_GAP = 6.dp
    val COLUMN_CORNER = 36.dp
    val COLUMN_DIVIDER_WIDTH = 32.dp
    val COLUMN_BADGE_INSET = 4.dp

    // The note beside the column that Chupi went for a walk (2026-11-29), PICO's tooltip width; its pointer is the tour's
    val CHUPI_TIP_WIDTH = 240.dp
    val CHUPI_TIP_GAP = 8.dp
    val CHUPI_TIP_CORNER = 20.dp
    val CHUPI_TIP_PADDING = 16.dp
    val CHUPI_TIP_TEXT_GAP = 4.dp

    // The walk-through's cards (D44, D51; docs/ui/mockups/V2Onboard*): in Chupi's box over its perch, or, without Chupi,
    // an Augment by the globe drawn at DOCK_SCALE like the dock. The welcome is the widest; the dates', Search's and the
    // results' cards by the globe carry a pointer.
    val TOUR_WELCOME_WIDTH = 480.dp
    val TOUR_STEP_WIDTH = 420.dp
    val TOUR_POINTED_WIDTH = 400.dp
    val TOUR_WELCOME_PADDING = 28.dp
    val TOUR_WELCOME_CORNER = 32.dp
    val TOUR_WELCOME_GAP = 16.dp
    val TOUR_CARD_PADDING_H = 22.dp
    val TOUR_CARD_PADDING_V = 20.dp
    val TOUR_CARD_CORNER = 26.dp
    val TOUR_CARD_GAP = 12.dp
    val TOUR_ICON = 72.dp

    /** The welcome's three stages (board 34): a round icon, the stage's name and a line under it. */
    val TOUR_STAGE_ICON = 46.dp
    val TOUR_STAGE_ROW = 54.dp
    val TOUR_STAGE_ROW_GAP = 6.dp

    /** The stage bar over each line (boards 35–38): three bars with their names under them. */
    val TOUR_STAGE_BAR = 4.dp
    val TOUR_STAGE_GAP = 8.dp

    /** The pointer: a triangle beside the card, its tip toward what the card is about. */
    val TOUR_POINTER_WIDTH = 12.dp
    val TOUR_POINTER_HEIGHT = 24.dp

    /** The highlighted dock control's halo (boards 26–28): this far around it, in place of the boards' outline and glow. */
    val TOUR_HALO = 6.dp

    /**
     * The dock controls a step isn't about (boards 35, 36), at Search (board 28) and under the welcome: the dock and the
     * column wait at 28% while Chupi says hello (board 34).
     */
    const val TOUR_DIM_ALPHA = 0.45f
    const val TOUR_SOFT_DIM_ALPHA = 0.6f
    const val TOUR_WELCOME_DIM_ALPHA = 0.28f

    // The trip title above the globe (D51, boards 34–38): a dark pill, an Augment of the globe drawn at DOCK_SCALE, with
    // the plane in a Jaguar Cobalt circle and "Plan your trip" or "Plan your trip to Seattle".
    val TITLE_HEIGHT = 64.dp
    val TITLE_PADDING_START = 12.dp
    val TITLE_PADDING_END = 30.dp
    val TITLE_GAP = 14.dp
    val TITLE_ICON = 42.dp
    val TITLE_GLYPH = 24.dp

    // The date panel (UI-04, FR-05, docs/ui/04): an Augment above the dock since D41
    val DATES_PANEL_WIDTH = 560.dp
    val DATES_PANEL_PADDING = 28.dp
    val DATES_PANEL_CORNER = 32.dp

    /** How far it sits in front of the window it's over: PICO's depth for an Augment before its window (2026-11-29). */
    val DATES_PANEL_LIFT = 16.dp

    /** Over Trips, far wider than it, how far in from the window's left edge. */
    val DATES_PANEL_INSET = 24.dp
    val DATES_PANEL_GAP = 16.dp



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

    /** A plan's leg (D57, board 53): the plane in a circle this wide. */
    val PLAN_LEG_ICON = 44.dp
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

    /** A day column's top or bottom fades over this while its stops scroll past it (D58: five stops with notes don't fit). */
    val PLAN_COLUMN_FADE = 40.dp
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

    val TRIPS_COUNT_BADGE = 28.dp

    /** Messages without Undo in the Trips window (UI-36). */
    const val TRIPS_MESSAGE_MS = 4000L

    // Suggestions (UI-02, SP-07) and the candidate list (UI-08)
    val CANDIDATES_WIDTH = 560.dp

    /** FR-10's "No airports here" snack (4 s). */
    const val NO_AIRPORTS_SNACK_MS = 4000L

    // SP-11: every 2D target is at least this big.
    val MIN_TARGET = 56.dp
    val ICON = 24.dp
    val SMALL_ICON = 20.dp

    // GlobeToolbar (UI-07)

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
    /** A row's height; a row with a line under its label (a switch's detail, a key row, Help) grows past it. */
    val SETTINGS_ROW_HEIGHT = 60.dp
    val SETTINGS_SEGMENT_ROW_HEIGHT = 72.dp
    val SETTINGS_ROW_PADDING = 18.dp
    val SETTINGS_SEGMENT_WIDTH = 88.dp
    val SETTINGS_ABOUT_GAP = 8.dp

    /** FR-20: two taps on Clear recent searches within this window (Phase 3); also Remove in the key sheet (D60). */
    const val CONFIRM_ARM_MS = 3000L

    /** Settings' key sheet (D60): as wide as Add a stop's, its parts PLAN_SHEET_GAP apart; a key row's status column. */
    val KEY_SHEET_WIDTH = 560.dp
    val KEY_SHEET_GAP = 16.dp
    val KEY_STATUS_GAP = 2.dp
    val KEY_STATUS_END = 8.dp

    // Chupi's offline trip finder (D56, the canvas's "Chupi — offline trip finder" row). In Chupi's box everything is
    // drawn at DOCK_SCALE, so a FINDER_CHIP_HEIGHT chip is about MIN_TARGET there.
    val FINDER_CHIP_HEIGHT = 44.dp
    val FINDER_CHIP_GAP = 8.dp
    val FINDER_GROUP_GAP = 6.dp
    const val FINDER_STYLE_COLUMNS = 2
    const val FINDER_MONTH_COLUMNS = 6

    /**
     * The picks window: right of the globe in the shelf's place, as wide as the shelf. Its height follows its content
     * (the human, 2026-11-29; `fitWindowHeight`), from PICKS_MIN_HEIGHT to PICKS_HEIGHT, past which its list scrolls; it
     * opens at PICKS_HEIGHT. While it resizes its content hides, and shows anyway after PICKS_FIT_WAIT_MS. Heights
     * within FIT_TOLERANCE count as the same.
     */
    val PICKS_WIDTH = 520.dp
    val PICKS_HEIGHT = 780.dp
    val PICKS_MIN_HEIGHT = 240.dp
    const val PICKS_FIT_WAIT_MS = 1500L
    val FIT_TOLERANCE = 2.dp
    val PICKS_PADDING = 20.dp
    val PICKS_GAP = 12.dp
    val PICKS_HEADER_INSET = 4.dp
    val PICKS_ANSWER_HEIGHT = 28.dp
    val PICKS_ANSWER_CORNER = 14.dp
    val PICKS_ANSWER_PADDING = 10.dp
    val PICKS_CARD_HEIGHT = 168.dp
    val PICKS_CARD_CORNER = 22.dp
    val PICKS_CARD_PADDING = 12.dp
    val PICKS_CARD_GAP = 10.dp
    val PICKS_PICTURE_WIDTH = 100.dp
    val PICKS_PICTURE_CORNER = 16.dp
    val PICKS_GLOBE_ICON = 40.dp
    val PICKS_CODE_HEIGHT = 26.dp
    val PICKS_CODE_PADDING = 9.dp
    val PICKS_FADE = 40.dp
    val PICKS_DATE_ROW_HEIGHT = 64.dp
    val PICKS_DATE_CORNER = 18.dp

    /** A pick's 12 months as bars (boards 6–7): a column per month, the bar's height by how good the month is (0–3). */
    val MONTH_COLUMN_HEIGHT = 42.dp
    val MONTH_COLUMN_CORNER = 7.dp
    val MONTH_BAR_WIDTH = 12.dp
    val MONTH_BAR_CORNER = 3.dp
    val MONTH_BAR_GAP = 2.dp
    val MONTH_BARS = listOf(5.dp, 10.dp, 17.dp, 24.dp)
}
