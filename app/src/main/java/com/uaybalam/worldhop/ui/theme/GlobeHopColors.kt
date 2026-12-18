package com.uaybalam.worldhop.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * The mockups' colors as app-owned tokens: the brand accents (docs/ui/mockups/BrandColors, from the Uay Balam logo;
 * D3, D33) and, since D34, the dark panels the boards are drawn on. GlobeHopTheme builds the dark color scheme from
 * the panel tokens; content on PICO's own glass (menus, popups, dialogs, the globe toolbar) keeps the native roles.
 */
object GlobeHopColors {
    /** Jaguar Cobalt: actions, under white text (8.1:1). */
    val jaguarCobalt = Color(0xFF094BAB) // design-style: fixed-figma-color brand Jaguar Cobalt

    /** Eye Indigo: selected cards, rows and filters, and the date range, at 55–85%. */
    val eyeIndigo = Color(0xFF1D3E8E) // design-style: fixed-figma-color brand Eye Indigo

    /** Cobalt Light: accents on the glass. */
    val cobaltLight = Color(0xFF5A98F2) // design-style: fixed-figma-color brand Cobalt Light

    /** Bone: the light ground of selected segments, badges and the toast, under [jaguarCobalt]. */
    val bone = Color(0xFFFFFFFF) // design-style: fixed-figma-color brand Bone

    /** The toast's text on [bone] (12_trips_saved). */
    val ink = Color(0xFF000000) // design-style: fixed-figma-color mockup toast text

    /**
     * Search flights when the trip is ready (05_search_ready), the date panel's OK and chosen dates (04_search_dates),
     * the failure dialog's Copy link, and a switch that's on (10_settings).
     */
    val action = jaguarCobalt

    /**
     * The active airport field's "on globe" icon (02_search_start), a saved fare's bookmark (PickFlights) and the armed
     * Delete icon (12_trips_saved).
     */
    val activeField = cobaltLight

    /** The selected saved trip's card (12_trips_saved) and the armed "Clear recent searches" row (11_settings_end). */
    val selectedFill = eyeIndigo.copy(alpha = SELECTED_FILL_ALPHA)

    /** The days between the chosen departure and return in the date panel (04_search_dates). */
    val dateRange = eyeIndigo.copy(alpha = DATE_RANGE_ALPHA)

    /** The selected Things to do filter (13_trips_things), under PicoTheme's light label. */
    val filterSelected = eyeIndigo.copy(alpha = FILTER_SELECTED_ALPHA)

    /** The selected segment: the globe toolbar's Pick control (07_globe_pick), Settings and the Trips tabs. */
    val segmentSelected = bone

    /** Text on [segmentSelected]. */
    val onSegmentSelected = jaguarCobalt

    /** The Trips pill's count and a new trip's "New" (12_trips_saved). */
    val badge = bone

    /** Text on [badge]. */
    val onBadge = jaguarCobalt

    /** Every snack (12_trips_saved's toast): opaque, without the glass. */
    val toast = bone

    /** A snack's message. */
    val onToast = ink

    /** A snack's icon and action. */
    val toastAccent = jaguarCobalt

    /** Plan my trip's pinned flight stops (board 4b): the card, under PicoTheme's labels. */
    val pinnedStop = eyeIndigo.copy(alpha = PINNED_STOP_ALPHA)

    /** The pinned stops' plane, and the ask card's calendar. */
    val planAccent = cobaltLight

    /** The circle behind a pinned stop's plane. */
    val pinnedStopIconFill = cobaltLight.copy(alpha = PINNED_ICON_FILL_ALPHA)

    /** The circle behind the ask card's calendar. */
    val planIconFill = eyeIndigo.copy(alpha = SELECTED_FILL_ALPHA)

    /** Moving a stop (D39, board 4b): the day column under the lifted stop. */
    val dropColumn = eyeIndigo.copy(alpha = DROP_COLUMN_ALPHA)

    /** The "Drop here" slot, and the remove area while the stop is over it, under [onDropSlot]. */
    val dropSlot = eyeIndigo.copy(alpha = DROP_SLOT_ALPHA)

    /** The text and icon on [dropSlot]: board 4b's Cobalt Light. */
    val onDropSlot = cobaltLight

    /** The lifted stop: board 4b's opaque floating card, under PicoTheme's labels. */
    val draggedStop = Color(0xFF30343D).copy(alpha = DRAGGED_STOP_ALPHA) // design-style: fixed-figma-color mockup lifted stop card

    /** A window's dark panel in place of PICO's glass (D34): the mockups' window tint. */
    val panel = Color(0xFF1A1C21).copy(alpha = PANEL_ALPHA) // design-style: fixed-figma-color mockup window tint

    /** The date panel's tint, as the mockups' popups (03_search_typing, 04_search_dates). */
    val popupPanel = Color(0xFF22242A).copy(alpha = POPUP_PANEL_ALPHA) // design-style: fixed-figma-color mockup popup tint

    /** Text on the panels. */
    val onPanel = Color(0xFFF5F5F7) // design-style: fixed-figma-color mockup text on dark glass

    /** Secondary text on the panels: captions, supporting lines and the status line. */
    val onPanelSecondary = Color(0xFFEBEBF5).copy(alpha = SECONDARY_ALPHA) // design-style: fixed-figma-color mockup secondary text on dark glass

    /** Disabled text on the panels. */
    val onPanelTertiary = onPanelSecondary.copy(alpha = TERTIARY_ALPHA)

    /** The faintest text on the panels. */
    val onPanelQuaternary = onPanelSecondary.copy(alpha = QUATERNARY_ALPHA)

    /** A strong fill on the panels, for PICO's primary fills. */
    val panelFillStrong = bone.copy(alpha = FILL_STRONG_ALPHA)

    /** The panels' neutral fill: buttons, chips and fields. */
    val panelFill = bone.copy(alpha = FILL_ALPHA)

    /** The panels' card fill: cards, groups and sections. */
    val panelCard = bone.copy(alpha = CARD_ALPHA)

    /** The panels' light fill: selected and hovered rows. */
    val panelFillLight = bone.copy(alpha = FILL_LIGHT_ALPHA)

    /** Dividers on the panels. */
    val panelDivider = bone.copy(alpha = DIVIDER_ALPHA)

    /** The pressed overlay on the panels; hover uses [panelFill]. */
    val panelPressed = bone.copy(alpha = PRESSED_ALPHA)

    /** The grips on movable stops and beside "Pinch and hold a stop to move it" (D39, board 4b); after [onPanelSecondary]. */
    val planGrip = onPanelSecondary.copy(alpha = GRIP_ALPHA)

    /**
     * The first-flight tour's highlighted dock control (D44, boards 26–28): a Cobalt Light halo behind it, in place of
     * the boards' outline and glow (verifier R10).
     */
    val tourHalo = cobaltLight.copy(alpha = TOUR_HALO_ALPHA)

    /** "Step 1 of 4" and "Tour complete" (boards 26–29): the boards' lighter cobalt is Cobalt Light here (D33). */
    val tourLabel = cobaltLight

    /** The chat box's "CHUPI" label and chirp mark (boards 30, 32; D50 C4). */
    val chatLabel = cobaltLight

    /** Your question in the chat box, a pill on the right (board 32). */
    val chatYou = panelFillStrong

    /** Chupi's daily questions (board 40, D53): a free one's dot, and a used one's. */
    val quotaFree = cobaltLight
    val quotaUsed = panelFillStrong

    /** The circles behind the last card's tip icons (board 29). */
    val tourIconFill = cobaltLight.copy(alpha = PINNED_ICON_FILL_ALPHA)

    /** A pick's months as bars (D56, boards 6–7): great, good, okay and not great, in that order of strength. */
    val monthBars = listOf(onPanelSecondary.copy(alpha = MONTH_POOR_ALPHA), onPanelSecondary.copy(alpha = MONTH_OKAY_ALPHA), cobaltLight.copy(alpha = MONTH_GOOD_ALPHA), cobaltLight)

    /** Your months behind their bars. */
    val monthYours = cobaltLight.copy(alpha = PINNED_ICON_FILL_ALPHA)

    /** The best match's card and the chosen dates (boards 6–7): Eye Indigo's fill. */
    val bestMatch = eyeIndigo.copy(alpha = BEST_MATCH_ALPHA)

    /** A place without a landmark's tile (board 6): Cobalt Light, faint. */
    val globeTile = cobaltLight.copy(alpha = GLOBE_TILE_ALPHA)

    private const val SELECTED_FILL_ALPHA = 0.55f
    private const val PINNED_STOP_ALPHA = 0.45f
    private const val PINNED_ICON_FILL_ALPHA = 0.18f
    private const val DROP_COLUMN_ALPHA = 0.18f
    private const val DROP_SLOT_ALPHA = 0.30f
    private const val DRAGGED_STOP_ALPHA = 0.98f
    private const val GRIP_ALPHA = 0.50f
    private const val TOUR_HALO_ALPHA = 0.22f
    private const val DATE_RANGE_ALPHA = 0.85f
    private const val FILTER_SELECTED_ALPHA = 0.80f
    private const val PANEL_ALPHA = 0.78f
    private const val POPUP_PANEL_ALPHA = 0.92f
    private const val SECONDARY_ALPHA = 0.72f
    private const val TERTIARY_ALPHA = 0.38f
    private const val QUATERNARY_ALPHA = 0.18f
    private const val FILL_STRONG_ALPHA = 0.22f
    private const val FILL_ALPHA = 0.08f
    private const val CARD_ALPHA = 0.06f
    private const val FILL_LIGHT_ALPHA = 0.13f
    private const val DIVIDER_ALPHA = 0.08f
    private const val PRESSED_ALPHA = 0.14f
    private const val MONTH_POOR_ALPHA = 0.25f
    private const val MONTH_OKAY_ALPHA = 0.47f
    private const val MONTH_GOOD_ALPHA = 0.62f
    private const val BEST_MATCH_ALPHA = 0.30f
    private const val GLOBE_TILE_ALPHA = 0.16f
}
