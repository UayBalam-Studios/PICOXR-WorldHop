package com.uaybalam.globehop.ecs

import android.content.Context
import android.graphics.Typeface
import com.uaybalam.globehop.R
import com.uaybalam.globehop.core.l10n.UiLanguage

/**
 * The globe's labels' typeface (D59): Inter Bold, and Inter Medium in Chinese, where Han falls back to the system's
 * PICO Sans SC at the same weight (bold Han blurs at the labels' size). LabelAtlas and MarkerAtlas both measure and draw
 * with it, so a planned label's width is its drawn one.
 */
object LabelTypeface {
    fun of(context: Context, language: UiLanguage): Typeface = context.resources.getFont(if (language.cjk) R.font.inter_medium else R.font.inter_bold)
}
