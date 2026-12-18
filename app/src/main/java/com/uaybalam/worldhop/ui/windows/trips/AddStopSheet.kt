package com.uaybalam.worldhop.ui.windows.trips

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.CircularProgressIndicator
import com.pico.spatial.ui.design.ListItem
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.ScrollIndicator
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.TextField
import com.pico.spatial.ui.design.windows.Sheet
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect
import com.uaybalam.worldhop.R
import com.uaybalam.worldhop.config.UiConfig
import com.uaybalam.worldhop.core.airports.Airport
import com.uaybalam.worldhop.core.config.ItineraryConfig
import com.uaybalam.worldhop.core.destination.Place
import com.uaybalam.worldhop.core.finder.Idea
import com.uaybalam.worldhop.core.itinerary.Itinerary
import com.uaybalam.worldhop.core.math.DistanceUnit
import com.uaybalam.worldhop.core.saved.SavedTrip
import com.uaybalam.worldhop.ui.theme.GlobeHopColors
import com.uaybalam.worldhop.ui.theme.OnSystemGlass
import java.util.Locale

/**
 * Add a stop (D39, board 4b's "Add a stop"): PICO's Sheet, "Add a stop to Day 2", with a text field for the human's own
 * words and Things to do's places, those already in the plan marked with their day. Choosing a place, or Add, puts the
 * stop at the end of the day, before the trip home, and closes the sheet. A Sheet, not an AlertDialog: PICO's Dialog
 * Alert guideline keeps input fields out of dialogs. Its glass can't be turned off, so it stays light (OnSystemGlass, D34).
 */
@Composable
internal fun AddStopSheet(
    trip: SavedTrip,
    sheet: AddSheet,
    plan: Itinerary,
    airport: Airport?,
    units: DistanceUnit,
    locale: Locale,
    viewModel: TripsViewModel,
) {
    val editor = viewModel.planEditor
    val live by viewModel.live.collectAsStateWithLifecycle()
    val placesOff by viewModel.placesOff.collectAsStateWithLifecycle()
    val guide by viewModel.guide.collectAsStateWithLifecycle()
    // Offline (D57): Chupi's ideas for the place take Things to do's places' place.
    val ideas = remember(guide, trip.query.link.to) { guide?.let { g -> g.placeAt(trip.query.link.to)?.let(g::ideasFor) }.orEmpty() }
    val destinations by viewModel.destinations.collectAsStateWithLifecycle()
    val state = destinations[viewModel.destinationKey(trip)]
    var words by rememberSaveable(sheet.tripId, sheet.day) { mutableStateOf("") }
    val add = {
        if (editor.onAddText(trip, words)) words = ""
    }
    // A place already in the plan shows the first day it's on.
    val planned =
        remember(plan) {
            buildMap {
                plan.days.forEach { day -> day.stops.forEach { stop -> stop.place?.let { putIfAbsent(it.placeId ?: it.title, day.number) } } }
            }
        }
    OnSystemGlass {
        Sheet(
            onDismissRequest = { editor.onAddDismiss() },
            title = { Text(text = stringResource(R.string.plan_add_stop_to, sheet.day + 1)) },
        ) {
            Column(modifier = Modifier.width(UiConfig.PLAN_SHEET_WIDTH), verticalArrangement = Arrangement.spacedBy(UiConfig.PLAN_SHEET_GAP)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
                    TextField(
                        value = words,
                        onValueChange = { words = it.take(ItineraryConfig.MAX_TITLE) },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text(text = stringResource(R.string.plan_add_field)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { add() }),
                    )
                    Button(
                        onClick = add,
                        enabled = words.isNotBlank(),
                        size = ButtonDefaults.buttonSize(height = UiConfig.MIN_TARGET),
                        shape = RoundedCornerShape(UiConfig.MIN_TARGET / 2),
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor = GlobeHopColors.action,
                                contentColor = PicoTheme.colorScheme.labelPrimaryLight,
                            ),
                    ) {
                        Text(text = stringResource(R.string.plan_add_button))
                    }
                }
                Text(text = stringResource(if (live) R.string.plan_add_places else R.string.plan_add_ideas), style = PicoTheme.typography.labelLarge)
                Box(modifier = Modifier.fillMaxWidth().heightIn(max = UiConfig.PLAN_SHEET_LIST)) {
                    val places = state?.places.orEmpty()
                    when {
                        !live && ideas.isNotEmpty() -> IdeaRows(ideas, plan) { editor.onAddIdea(trip, it) }
                        !live -> Notice(stringResource(R.string.plan_add_no_ideas))
                        places.isNotEmpty() ->
                            PlaceRows(places, planned, airport, units, locale, viewModel) { editor.onAddPlace(trip, it) }
                        placesOff -> Notice(stringResource(R.string.places_off))
                        state?.placesFailed == true -> Notice(stringResource(R.string.places_failed))
                        state?.placesLoaded == true -> Notice(stringResource(R.string.places_none, trip.query.link.to))
                        else ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(UiConfig.ITEM_GAP)) {
                                CircularProgressIndicator()
                                Notice(stringResource(R.string.plan_add_places_loading))
                            }
                    }
                }
            }
        }
    }
}

/** Chupi's ideas as rows (D57, offline): the title, "Morning · its note", and the day it's already on, if it is. */
@Composable
private fun BoxScope.IdeaRows(ideas: List<Idea>, plan: Itinerary, onAdd: (Idea) -> Unit) {
    val planned = remember(plan) { buildMap { plan.days.forEach { day -> day.stops.forEach { putIfAbsent(it.title, day.number) } } } }
    val scroll = rememberScrollState()
    val shape = RoundedCornerShape(UiConfig.PLAN_STOP_CORNER)
    Column(modifier = Modifier.verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(UiConfig.PLAN_STOP_GAP)) {
        for (idea in ideas) {
            // A plan made in the other language holds the idea under its English title, its key (D59).
            val day = planned[idea.title] ?: planned[idea.key]
            // "Lunch · Alfama · Order the bifana · In your plan · Day 2" (D58: a meal pick names its meal, and every idea its area).
            val time = idea.meal?.let { mealLabel(it) } ?: timeLabel(idea.slot)
            val line = joinMeta(joinMeta(joinMeta(time, idea.shownArea), idea.note), day?.let { stringResource(R.string.plan_add_in_plan, it) })
            ListItem(
                headlineContent = { Text(text = idea.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.fillMaxWidth().clip(shape).spatialHoverEffect().clickable(role = Role.Button) { onAdd(idea) },
                supportingContent = { Text(text = line, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                shape = shape,
            )
        }
    }
    ScrollIndicator(state = scroll, orientation = Orientation.Vertical)
}

/** Things to do's places as rows: the photo, the name, "kind · distance", and the day it's already on, if it is. */
@Composable
private fun BoxScope.PlaceRows(
    places: List<Place>,
    planned: Map<String, Int>,
    airport: Airport?,
    units: DistanceUnit,
    locale: Locale,
    viewModel: TripsViewModel,
    onAdd: (Place) -> Unit,
) {
    val scroll = rememberScrollState()
    val shape = RoundedCornerShape(UiConfig.PLAN_STOP_CORNER)
    Column(modifier = Modifier.verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(UiConfig.PLAN_STOP_GAP)) {
        for (place in places) {
            val day = planned[place.placeId ?: place.title]
            val detail = joinMeta(place.type, placeDistance(place, airport, units, locale))
            val line = day?.let { joinMeta(detail.ifEmpty { null }, stringResource(R.string.plan_add_in_plan, it)) } ?: detail
            val supporting: (@Composable () -> Unit)? =
                if (line.isNotEmpty()) ({ Text(text = line, maxLines = 1, overflow = TextOverflow.Ellipsis) }) else null
            val leading: (@Composable BoxScope.() -> Unit)? =
                place.photoUrl?.let { url ->
                    { Photo(url, viewModel.photos, Modifier.size(UiConfig.PLAN_STOP_PHOTO).clip(RoundedCornerShape(UiConfig.PLAN_STOP_PHOTO_CORNER))) }
                }
            ListItem(
                headlineContent = { Text(text = place.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.fillMaxWidth().clip(shape).spatialHoverEffect().clickable(role = Role.Button) { onAdd(place) },
                supportingContent = supporting,
                leadingContent = leading,
                shape = shape,
            )
        }
    }
    ScrollIndicator(state = scroll, orientation = Orientation.Vertical)
}
