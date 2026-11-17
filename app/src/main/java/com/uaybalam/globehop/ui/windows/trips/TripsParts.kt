package com.uaybalam.globehop.ui.windows.trips

import android.text.format.DateFormat
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.uaybalam.globehop.R
import com.uaybalam.globehop.core.airports.Airport
import com.uaybalam.globehop.core.destination.Place
import com.uaybalam.globehop.core.math.DistanceUnit
import com.uaybalam.globehop.core.math.Geo
import com.uaybalam.globehop.core.math.LatLon
import com.uaybalam.globehop.data.destination.PhotoLoader
import java.time.format.DateTimeFormatter
import java.util.Locale

// The Trips window's parts its tabs share (TripsWindow, PlanTab).

/**
 * A destination photo (FR-45), cropped to fill [modifier]'s box, which shows a blank fill until it loads. The shelf's
 * landmark pictures (D43) pass [ContentScale.Fit] and no [placeholder]: they're cut out, on a transparent background.
 */
@Composable
internal fun Photo(
    url: String,
    photos: PhotoLoader,
    modifier: Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    placeholder: Boolean = true,
) {
    // The state is the url's own: a grid cell that gets another place (a filter, another trip) mustn't keep the last
    // photo, which produceState's single state would, since it loads only while it has none.
    val photo = remember(url, photos) { mutableStateOf(photos.cached(url)) }
    LaunchedEffect(url, photos) { if (photo.value == null) photo.value = photos.load(url) }
    val bitmap = photo.value
    Box(modifier = if (placeholder) modifier.background(PicoTheme.colorScheme.fillSecondary) else modifier) {
        bitmap?.let {
            Image(bitmap = it, contentDescription = null, modifier = Modifier.matchParentSize(), contentScale = contentScale)
        }
    }
}

/** Why a tab shows nothing: no places, no plan. */
@Composable
internal fun Notice(text: String, modifier: Modifier = Modifier) {
    Text(text = text, style = PicoTheme.typography.bodyLarge, color = PicoTheme.colorScheme.labelSecondary, modifier = modifier)
}

/** "36 km": [place]'s distance from [airport] in [units], or null when either has no coordinates. */
internal fun placeDistance(place: Place, airport: Airport?, units: DistanceUnit, locale: Locale): String? {
    val location = place.location ?: return null
    val from = airport ?: return null
    return Geo.format(Geo.distanceKm(LatLon(from.lat, from.lon), location), units, locale)
}

/** "Landmark · 36 km", or whichever part is known; blank with neither. */
@Composable
internal fun joinMeta(first: String?, second: String?): String =
    if (first != null && second != null) stringResource(R.string.place_meta, first, second) else first ?: second.orEmpty()

/** A date pattern for [locale] from its skeleton ("EEEMMMd" gives "Wed, Dec 9"). */
@Composable
internal fun rememberDatePattern(locale: Locale, skeleton: String): DateTimeFormatter =
    remember(locale, skeleton) { DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale) }

internal const val PATTERN_DAY = "EEEMMMd"
internal const val PATTERN_SHORT_DAY = "MMMd"
