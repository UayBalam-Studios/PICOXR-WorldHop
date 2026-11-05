package com.uaybalam.globehop.ui.windows.trips

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.max
import com.pico.spatial.ui.design.SegmentControlDefaults
import com.pico.spatial.ui.design.textStyle
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.destination.PlaceCategory
import com.uaybalam.globehop.core.destination.PlaceFilter
import com.uaybalam.globehop.core.destination.RankedCategory

/**
 * Things to do's filter segments: All, then [categories], each [itemWidth] wide. SegmentControl shares its width
 * equally among its items, whatever their own widths, so they're all as wide as the widest label needs.
 */
internal data class PlaceFilterRow(val categories: List<PlaceCategory>, val itemWidth: Dp) {
    val filters: List<PlaceFilter> get() = listOf(PlaceFilter.ALL) + categories.map(::PlaceFilter)

    companion object {
        val NONE = PlaceFilterRow(emptyList(), UiConfig.MIN_TARGET)
    }
}

/** The filter segments' text: SegmentControl's own, which their widths are measured in. */
@Composable
internal fun placeFilterStyle(): TextStyle = SegmentControlDefaults.Small.textStyle()

/**
 * Things to do's filter (UI-40): All, then the trip's [ranked] categories that fit in [available], the room beside the
 * tabs. Every segment is as wide as the widest of their labels plus PLACE_FILTER_PADDING_H a side, and at least
 * MIN_TARGET. The ones left out have the fewest places. Without a category, or without room for one, there's no filter.
 */
@Composable
internal fun rememberPlaceFilterRow(ranked: List<RankedCategory>, available: Dp): PlaceFilterRow {
    val measurer = rememberTextMeasurer()
    val style = placeFilterStyle()
    val density = LocalDensity.current
    val resources = LocalResources.current
    return remember(ranked, available, style, density, resources) {
        val labels = listOf(PlaceFilter.ALL.label()) + ranked.map { it.category.label() }
        val widths =
            labels.map { label ->
                val text = with(density) { measurer.measure(resources.getString(label), style).size.width.toDp() }
                max(UiConfig.MIN_TARGET, text + UiConfig.PLACE_FILTER_PADDING_H * 2)
            }
        val count =
            fittingCount(
                widths.map { it.value },
                gap = SegmentControlDefaults.ItemSpace.value,
                padding = SegmentControlDefaults.ContainerPadding.value,
                available = available.value,
            )
        if (count < 2) PlaceFilterRow.NONE else PlaceFilterRow(ranked.take(count - 1).map { it.category }, widths.take(count).maxOf { it })
    }
}

/**
 * How many of the items [widths] asks for, from the first, fit in [available] as one SegmentControl, each as wide as
 * the widest of them: those items, [gap] between each two and [padding] at both ends.
 */
internal fun fittingCount(widths: List<Float>, gap: Float, padding: Float, available: Float): Int {
    var widest = 0f
    var count = 0
    for (width in widths) {
        widest = maxOf(widest, width)
        val needed = 2 * padding + widest * (count + 1) + gap * count
        if (needed > available) break
        count++
    }
    return count
}

internal fun PlaceFilter.label(): Int = category?.label() ?: R.string.filter_all

internal fun PlaceCategory.label(): Int =
    when (this) {
        PlaceCategory.FOOD -> R.string.filter_food
        PlaceCategory.MUSEUMS -> R.string.filter_museums
        PlaceCategory.LANDMARKS -> R.string.filter_landmarks
        PlaceCategory.PARKS -> R.string.filter_parks
        PlaceCategory.BEACHES -> R.string.filter_beaches
        PlaceCategory.TOURS -> R.string.filter_tours
        PlaceCategory.SHOPPING -> R.string.filter_shopping
        PlaceCategory.NIGHTLIFE -> R.string.filter_nightlife
        PlaceCategory.ENTERTAINMENT -> R.string.filter_entertainment
        PlaceCategory.HOTELS -> R.string.filter_hotels
        PlaceCategory.TRANSIT -> R.string.filter_transit
    }
