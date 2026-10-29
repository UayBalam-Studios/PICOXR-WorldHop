package com.uaybalam.globehop.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * The mockups' accent colors (docs/ui/mockups, D3) as app-owned tokens. Text and fills on the window glass keep
 * PicoTheme's native roles; only these accents come from the mockups.
 */
object GlobeHopColors {
    /** "Search flights" when the trip is ready (05_search_ready). */
    val searchPrimary = Color(0xFF2563EB) // design-style: fixed-figma-color mockup primary button

    /**
     * The active airport field's outline and "on globe" icon (02_search_start); in Settings, the armed "Clear recent
     * searches" icon (11_settings_end).
     */
    val activeField = Color(0xFF7CB0FF) // design-style: fixed-figma-color mockup active field outline

    /** The armed "Clear recent searches" row: [activeField] at 16% (11_settings_end). */
    val armedFill = activeField.copy(alpha = ARMED_FILL_ALPHA)

    /** The days between the chosen departure and return in the date panel: [searchPrimary] at 30% (04_search_dates). */
    val dateRange = searchPrimary.copy(alpha = DATE_RANGE_ALPHA)

    /** The selected saved trip's card in the Trips window: [activeField] at 14% (12_trips_saved). */
    val selectedTripFill = activeField.copy(alpha = SELECTED_TRIP_ALPHA)

    /** The selected segment in the globe toolbar's Pick control (07_globe_pick). */
    val segmentSelected = Color(0xFFF5F5F7) // design-style: fixed-figma-color mockup selected segment

    /** Text on [segmentSelected]. */
    val onSegmentSelected = Color(0xFF16181D) // design-style: fixed-figma-color mockup selected segment text

    private const val ARMED_FILL_ALPHA = 0.16f
    private const val DATE_RANGE_ALPHA = 0.30f
    private const val SELECTED_TRIP_ALPHA = 0.14f
}
