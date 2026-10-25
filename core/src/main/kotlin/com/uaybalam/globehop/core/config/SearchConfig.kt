package com.uaybalam.globehop.core.config

/** Where suggestions show (SP-07): a popup under the field, or an inline list in a taller SearchWindow. */
enum class SuggestMode { POPUP, INLINE }

/** Airport search and suggestions (FR-02, UI-02). */
object SearchConfig {
    const val MAX_SUGGESTIONS = 6
    const val DEBOUNCE_MS = 120L

    /** POPUP, the human's Phase 2 decision (2026-10-25); its list scrolls, because the popup's height is capped. */
    val SUGGEST_MODE = SuggestMode.POPUP
}
