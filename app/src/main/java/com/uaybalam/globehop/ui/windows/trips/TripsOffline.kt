package com.uaybalam.globehop.ui.windows.trips

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.HorizontalDivider
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.airports.AirportIndex
import com.uaybalam.globehop.core.finder.GuidePlace
import com.uaybalam.globehop.core.finder.GuideWeather
import com.uaybalam.globehop.core.landmarks.ShelfCatalog
import com.uaybalam.globehop.core.math.DistanceUnit
import com.uaybalam.globehop.core.saved.SavedTrip
import com.uaybalam.globehop.core.trip.TripType
import com.uaybalam.globehop.data.destination.PhotoLoader
import com.uaybalam.globehop.data.landmarks.LandmarkThumbnails
import com.uaybalam.globehop.platform.LocalAppLocale
import com.uaybalam.globehop.ui.common.BestTimeLine
import com.uaybalam.globehop.ui.common.MonthBars
import com.uaybalam.globehop.ui.theme.GlobeHopColors
import java.time.LocalDate
import java.time.Month
import java.util.Locale
import kotlin.math.roundToInt

/**
 * A plan's sidebar chip (D57, board 53): the bookmark and "Plan", where a saved flight shows its price, in the price's
 * primary label color (a trailing slot's own default text color is dark on the selected card).
 */
@Composable
internal fun PlanChip() {
    val color = PicoTheme.colorScheme.labelPrimary
    Row(
        modifier =
            Modifier.clip(RoundedCornerShape(UiConfig.NEW_BADGE_CORNER))
                .background(PicoTheme.colorScheme.fillSecondary)
                .padding(horizontal = UiConfig.NEW_BADGE_PADDING),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(UiConfig.TRIP_CARD_LINE_GAP),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_gh_bookmark),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(UiConfig.DOCK_HINT_ICON),
        )
        Text(text = stringResource(R.string.trip_plan_chip), style = PicoTheme.typography.labelMedium, color = color)
    }
}

/**
 * A plan's Flights card (D57, board 53): no flight is picked, so it lists the legs, each with its date, its airports and
 * "any flight that day", over Book on Google Flights, which opens Google's search for the trip's dates.
 */
@Composable
internal fun PlanFlightsCard(trip: SavedTrip, index: AirportIndex?, canBook: Boolean, locale: Locale, onBook: () -> Unit) {
    val link = trip.query.link
    val day = rememberDatePattern(locale, PATTERN_DAY)
    val language = LocalAppLocale.current.ui
    val fromCity = index?.get(link.from)?.cityIn(language) ?: link.from
    val toCity = index?.get(link.to)?.cityIn(language) ?: link.to
    Section(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.plan_flights),
                style = PicoTheme.typography.labelLarge,
                color = PicoTheme.colorScheme.labelSecondary,
                modifier = Modifier.weight(1f),
            )
            Text(text = stringResource(R.string.plan_flights_not_picked), style = PicoTheme.typography.bodySmall, color = PicoTheme.colorScheme.labelSecondary)
        }
        Leg(
            title = stringResource(R.string.plan_leg_going, link.departure.format(day), link.from, link.to),
            detail = stringResource(R.string.plan_leg_detail, fromCity, toCity),
            back = false,
        )
        val returnDate = link.returnDate
        if (link.tripType == TripType.ROUND_TRIP && returnDate != null) {
            HorizontalDivider()
            Leg(
                title = stringResource(R.string.plan_leg_back, returnDate.format(day), link.to, link.from),
                detail = stringResource(R.string.plan_leg_detail, toCity, fromCity),
                back = true,
            )
        }
        Button(
            onClick = onBook,
            modifier = Modifier.fillMaxWidth(),
            enabled = canBook,
            size = ButtonDefaults.buttonSize(height = UiConfig.MIN_TARGET),
            shape = RoundedCornerShape(UiConfig.MIN_TARGET / 2),
            colors = ButtonDefaults.buttonColors(containerColor = GlobeHopColors.action, contentColor = PicoTheme.colorScheme.labelPrimaryLight),
            trailingIcon = {
                Icon(painter = painterResource(R.drawable.ic_gh_arrow_up_right), contentDescription = null, modifier = Modifier.size(UiConfig.SMALL_ICON))
            },
        ) {
            Text(text = stringResource(R.string.plan_book))
        }
        Text(text = stringResource(R.string.plan_book_note), style = PicoTheme.typography.bodySmall, color = PicoTheme.colorScheme.labelSecondary)
    }
}

/** One leg of a plan: the plane (turned round for the way back), "Going · Sat, Mar 27 · TIJ → HND" and its line. */
@Composable
private fun Leg(title: String, detail: String, back: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiConfig.TRIPS_CARD_GAP)) {
        Box(
            modifier = Modifier.size(UiConfig.PLAN_LEG_ICON).clip(CircleShape).background(PicoTheme.colorScheme.fillSecondary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_gh_plane),
                contentDescription = null,
                modifier = Modifier.size(UiConfig.SMALL_ICON).graphicsLayer { if (back) scaleX = -1f },
            )
        }
        Column {
            Text(text = title, style = PicoTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(text = detail, style = PicoTheme.typography.bodySmall, color = PicoTheme.colorScheme.labelSecondary)
        }
    }
}

/**
 * Chupi's guide card (D57, board 53), in About's place offline: the city's landmark picture when it has one, the name,
 * the country, the pitch, Best time and the twelve bars with the trip's months lit, and where it comes from.
 */
@Composable
internal fun GuideCard(place: GuidePlace, shelf: ShelfCatalog?, thumbnails: PhotoLoader, yours: Set<Month>, locale: Locale) {
    val landmark = place.shelf?.let { shelf?.city(it)?.lead }
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(UiConfig.TRIPS_CARD_CORNER))
                .background(PicoTheme.colorScheme.fillTertiary),
    ) {
        if (landmark != null) {
            Photo(
                url = LandmarkThumbnails.urlFor(landmark.model),
                photos = thumbnails,
                modifier = Modifier.fillMaxWidth().height(UiConfig.TRIPS_BANNER_HEIGHT),
                contentScale = ContentScale.Fit,
                placeholder = false,
            )
        }
        Column(
            modifier = Modifier.padding(horizontal = UiConfig.TRIPS_CARD_PADDING_H, vertical = UiConfig.TRIPS_CARD_PADDING_V),
            verticalArrangement = Arrangement.spacedBy(UiConfig.TRIPS_ROW_GAP),
        ) {
            Column {
                Text(text = place.name, style = PicoTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(text = place.country, style = PicoTheme.typography.bodySmall, color = PicoTheme.colorScheme.labelSecondary)
            }
            Text(text = place.pitch, style = PicoTheme.typography.bodyMedium)
            BestTimeLine(place.months, locale)
            MonthBars(place.months, yours, place.name, locale)
            Text(text = stringResource(R.string.guide_credit), style = PicoTheme.typography.bodySmall, color = PicoTheme.colorScheme.labelSecondary)
        }
    }
}

/**
 * When you land's weather from the guide (D57): "Highs of 14–19° C · cherry blossoms peak Mar 25 – Apr 5", for the
 * stay from [start] to [end], in °F where distances are in miles.
 */
@Composable
internal fun guideWeather(place: GuidePlace, start: LocalDate, end: LocalDate, units: DistanceUnit, locale: Locale): String {
    val highs = GuideWeather.highs(place, start, end)
    val fahrenheit = units == DistanceUnit.MI
    val unit = stringResource(if (fahrenheit) R.string.guide_unit_f else R.string.guide_unit_c)
    fun degrees(celsius: Double): Int = (if (fahrenheit) celsius * F_PER_C + F_ZERO else celsius).roundToInt()
    val low = degrees(highs.start)
    val high = degrees(highs.endInclusive)
    val temperature = if (low == high) stringResource(R.string.guide_temp, low, unit) else stringResource(R.string.guide_temp_range, low, high, unit)
    val short = rememberDatePattern(locale, PATTERN_SHORT_DAY)
    val peaks =
        GuideWeather.peaks(place, start, end).map { peak ->
            stringResource(
                R.string.guide_peak,
                peak.what,
                stringResource(R.string.finder_dates_range, peak.from.atYear(start.year).format(short), peak.to.atYear(start.year).format(short)),
            )
        }
    return (listOf(stringResource(R.string.guide_highs, temperature)) + peaks).joinToString(dotSeparator())
}

private const val F_PER_C = 9.0 / 5.0
private const val F_ZERO = 32.0
