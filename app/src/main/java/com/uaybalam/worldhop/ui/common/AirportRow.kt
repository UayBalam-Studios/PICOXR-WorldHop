package com.uaybalam.worldhop.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import com.pico.spatial.ui.design.ListItem
import com.pico.spatial.ui.design.Text
import com.uaybalam.worldhop.R
import com.uaybalam.worldhop.core.airports.Airport
import com.uaybalam.worldhop.platform.LocalAppLocale
import com.uaybalam.worldhop.ui.theme.GlobeHopFonts

/**
 * One airport as a list row, for the suggestions (UI-02) and the candidate list (UI-08): "{IATA} · {name}", the code
 * in DM Mono (D3), over "{displayCity}, {countryName}".
 */
@Composable
fun AirportRow(airport: Airport, modifier: Modifier = Modifier) {
    val language = LocalAppLocale.current.ui
    val name = stringResource(R.string.suggestion_headline, airport.iata, airport.nameIn(language))
    val headline =
        buildAnnotatedString {
            withStyle(SpanStyle(fontFamily = GlobeHopFonts.mono)) { append(airport.iata) }
            append(name.removePrefix(airport.iata))
        }
    ListItem(
        headlineContent = { Text(text = headline, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        modifier = modifier,
        supportingContent = {
            Text(
                text = stringResource(R.string.suggestion_supporting, airport.cityIn(language), airport.countryIn(language)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
    )
}
