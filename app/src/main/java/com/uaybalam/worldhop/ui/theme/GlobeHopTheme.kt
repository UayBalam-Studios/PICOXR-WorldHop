package com.uaybalam.worldhop.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.ColorScheme
import com.pico.spatial.ui.design.LocalContentColor
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Typography
import com.pico.spatial.ui.foundation.vibrant.Vibrant
import com.pico.spatial.ui.foundation.vibrant.withVibrant
import com.uaybalam.worldhop.R
import com.uaybalam.worldhop.config.UiConfig
import com.uaybalam.worldhop.platform.LocalAppLocale

/**
 * PicoTheme with the mockups' typefaces (D3, the human's decision of 2026-10-25): every type role uses Inter and
 * keeps PICO's sizes and weights. The mockups' accents are the app-owned tokens in [GlobeHopColors].
 *
 * [dark] (D34, the human's decision of 2026-10-29): the windows draw the mockups' dark panels instead of PICO's glass,
 * and PICO 6.1.9 has no dark palette (its vibrant labels stay dark there), so the color scheme is PICO's with the
 * mockups' light text and translucent-white fills. The status colors (error, alert, passable, interaction) stay
 * native. This overrides the native ColorScheme, which the design-style verifier's R1b reports; the human accepted
 * that. Content on PICO's own glass, which can't be darkened, uses [OnSystemGlass].
 *
 * PicoTheme leaves LocalContentColor at its black default, which only components' slots replace, so a Text outside
 * them drew black on the dark panels. The theme provides its own primary label instead.
 */
@Composable
fun GlobeHopTheme(dark: Boolean = true, content: @Composable () -> Unit) {
    // PICO's default Typography is only reachable through composition (its factory is internal in 6.1.9).
    val cjk = LocalAppLocale.current.ui.cjk
    PicoTheme {
        val pico = PicoTheme.typography
        val typography = remember(pico, cjk) { pico.withFontFamily(GlobeHopFonts.sans).let { if (cjk) it.forCjk() else it } }
        val native = PicoTheme.colorScheme
        val colors = if (dark) remember(native) { native.onDarkPanels() } else native
        PicoTheme(colorScheme = colors, typography = typography) {
            CompositionLocalProvider(LocalContentColor provides colors.labelPrimary, content = content)
        }
    }
}

/**
 * Content drawn on PICO's own glass, which stays light where the app can't turn it off: menus, the suggestion and
 * candidate lists, dialogs and the globe toolbar. It keeps the native colors, so its text stays readable (D34).
 */
@Composable
fun OnSystemGlass(content: @Composable () -> Unit) = GlobeHopTheme(dark = false, content = content)

/**
 * A window's dark panel in place of PICO's glass, which the window turns off (D34): the mockups' tint, clipped to the
 * window's corners.
 */
fun Modifier.darkPanel(corner: Dp = UiConfig.WINDOW_CORNER, color: Color = GlobeHopColors.panel): Modifier =
    // design-style: opaque-root — the human chose the mockups' dark panels over PICO's glass (D34)
    clip(RoundedCornerShape(corner)).background(color)

/**
 * The mockups' dark-panel roles. Each is pinned with Vibrant.None, so PICO's vibrant blending doesn't shift it toward
 * the light glass it's tuned for.
 */
private fun ColorScheme.onDarkPanels(): ColorScheme =
    copy(
        fillPrimary = GlobeHopColors.panelFillStrong.pinned(),
        fillSecondary = GlobeHopColors.panelFill.pinned(),
        fillTertiary = GlobeHopColors.panelCard.pinned(),
        fillLight = GlobeHopColors.panelFillLight.pinned(),
        labelPrimary = GlobeHopColors.onPanel.pinned(),
        labelSecondary = GlobeHopColors.onPanelSecondary.pinned(),
        labelTertiary = GlobeHopColors.onPanelTertiary.pinned(),
        labelQuaternary = GlobeHopColors.onPanelQuaternary.pinned(),
        lightenHover = GlobeHopColors.panelFill.pinned(),
        lightenPressed = GlobeHopColors.panelPressed.pinned(),
        dividerLine = GlobeHopColors.panelDivider.pinned(),
    )

private fun Color.pinned(): Color = withVibrant(Vibrant.None)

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

/**
 * The type roles for Chinese (D59): Han draws in the system's PICO Sans SC behind Inter, Medium up to
 * CJK_MEDIUM_MAX_SP (PICO's typesetting guide: no bold at small sizes), Bold for larger SemiBold, never under
 * CJK_MIN_SP, and the body roles take their multiline line heights, which Han needs.
 */
internal fun Typography.forCjk(): Typography =
    copy(
        displayLarge = displayLarge.cjk(),
        displayMedium = displayMedium.cjk(),
        displaySmall = displaySmall.cjk(),
        headlineLarge = headlineLarge.cjk(),
        headlineMedium = headlineMedium.cjk(),
        headlineSmall = headlineSmall.cjk(),
        titleLarge = titleLarge.cjk(),
        titleMedium = titleMedium.cjk(),
        titleSmall = titleSmall.cjk(),
        bodyLarge = bodyLarge.cjk(lineHeightOf = bodyLargeMultiline),
        bodyLargeMultiline = bodyLargeMultiline.cjk(),
        bodyMedium = bodyMedium.cjk(lineHeightOf = bodyMediumMultiline),
        bodyMediumMultiline = bodyMediumMultiline.cjk(),
        bodySmall = bodySmall.cjk(),
        bodyTiny = bodyTiny.cjk(),
        labelLarge = labelLarge.cjk(),
        labelMedium = labelMedium.cjk(),
        labelSmall = labelSmall.cjk(),
    )

private fun TextStyle.cjk(lineHeightOf: TextStyle? = null): TextStyle {
    if (!fontSize.isSp) return this
    val size = fontSize.value
    val weight =
        when {
            size <= UiConfig.CJK_MEDIUM_MAX_SP -> FontWeight.Medium
            fontWeight == FontWeight.SemiBold -> FontWeight.Bold
            else -> fontWeight
        }
    return copy(
        fontWeight = weight,
        fontSize = maxOf(size, UiConfig.CJK_MIN_SP).sp,
        lineHeight = lineHeightOf?.lineHeight ?: lineHeight,
    )
}
