package com.uaybalam.globehop.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Typography
import com.uaybalam.globehop.R

/**
 * PicoTheme with the mockups' typefaces (D3, the human's decision of 2026-10-25): every type role uses Inter and
 * keeps PICO's sizes and weights. The native ColorScheme stays unchanged; the mockups' accents are the app-owned
 * tokens in [GlobeHopColors], used directly where they apply.
 */
@Composable
fun GlobeHopTheme(content: @Composable () -> Unit) {
    // PICO's default Typography is only reachable through composition (its factory is internal in 6.1.9).
    PicoTheme {
        val pico = PicoTheme.typography
        val typography = remember(pico) { pico.withFontFamily(GlobeHopFonts.sans) }
        PicoTheme(typography = typography, content = content)
    }
}

/** The mockups' typefaces, bundled under res/font (SIL OFL 1.1, licenses in assets/licenses). */
object GlobeHopFonts {
    val sans =
        FontFamily(
            Font(R.font.inter_regular, FontWeight.Normal),
            Font(R.font.inter_medium, FontWeight.Medium),
            Font(R.font.inter_semibold, FontWeight.SemiBold),
            Font(R.font.inter_bold, FontWeight.Bold),
        )

    /** IATA codes (suggestion and list rows, from Phase 2). */
    val mono =
        FontFamily(
            Font(R.font.dm_mono_regular, FontWeight.Normal),
            Font(R.font.dm_mono_medium, FontWeight.Medium),
        )
}

private fun Typography.withFontFamily(family: FontFamily): Typography =
    copy(
        displayLarge = displayLarge.copy(fontFamily = family),
        displayMedium = displayMedium.copy(fontFamily = family),
        displaySmall = displaySmall.copy(fontFamily = family),
        headlineLarge = headlineLarge.copy(fontFamily = family),
        headlineMedium = headlineMedium.copy(fontFamily = family),
        headlineSmall = headlineSmall.copy(fontFamily = family),
        titleLarge = titleLarge.copy(fontFamily = family),
        titleMedium = titleMedium.copy(fontFamily = family),
        titleSmall = titleSmall.copy(fontFamily = family),
        bodyLarge = bodyLarge.copy(fontFamily = family),
        bodyLargeMultiline = bodyLargeMultiline.copy(fontFamily = family),
        bodyMedium = bodyMedium.copy(fontFamily = family),
        bodyMediumMultiline = bodyMediumMultiline.copy(fontFamily = family),
        bodySmall = bodySmall.copy(fontFamily = family),
        bodyTiny = bodyTiny.copy(fontFamily = family),
        labelLarge = labelLarge.copy(fontFamily = family),
        labelMedium = labelMedium.copy(fontFamily = family),
        labelSmall = labelSmall.copy(fontFamily = family),
    )
