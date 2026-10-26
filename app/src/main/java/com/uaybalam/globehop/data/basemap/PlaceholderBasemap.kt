package com.uaybalam.globehop.data.basemap

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import com.uaybalam.globehop.config.GlobeVisualConfig
import com.uaybalam.globehop.core.basemap.RegionBox
import com.uaybalam.globehop.core.config.BasemapConfig
import com.uaybalam.globehop.core.math.GlobeMath
import com.uaybalam.globehop.core.mesh.Hemisphere
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * The Phase 1 basemap (FR-18): ocean color, a graticule every 15° with the equator, the prime meridian and ±180°
 * drawn heavier, and a "30N 60W"-style label at every 30° intersection. Labels read correctly only when the
 * texture's orientation is right, which is what the Phase 1 orientation check looks for. Regions (Phase 4) draw the
 * same graticule every 10°, 5° or 1° by the box's latitude span, with a label at every intersection. Off the main
 * thread.
 */
class PlaceholderBasemap : BasemapSource {
    override val sourceName = "placeholder"

    override fun hemisphere(hemisphere: Hemisphere): Bitmap {
        val size = GlobeVisualConfig.HEMISPHERE_PX
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(GlobeVisualConfig.PLACEHOLDER_OCEAN)
        val minor = linePaint(GlobeVisualConfig.GRID_LINE_ALPHA, GlobeVisualConfig.GRID_LINE_PX)
        val major = linePaint(GlobeVisualConfig.MAJOR_LINE_ALPHA, GlobeVisualConfig.MAJOR_LINE_PX)
        val text = textPaint()
        val lonMin = hemisphere.lonMinDeg.roundToInt()
        fun x(lon: Int) = (lon - lonMin) / HEMISPHERE_DEG * size
        fun y(lat: Int) = (QUARTER_TURN - lat) / HEMISPHERE_DEG * size

        val step = GlobeVisualConfig.GRID_STEP_DEG
        for (lon in lonMin..lonMin + HEMISPHERE_DEG.toInt() step step) {
            val paint = if (lon == 0 || abs(lon) == HALF_TURN) major else minor
            canvas.drawLine(x(lon), 0f, x(lon), size.toFloat(), paint)
        }
        for (lat in -QUARTER_TURN + step until QUARTER_TURN step step) {
            canvas.drawLine(0f, y(lat), size.toFloat(), y(lat), if (lat == 0) major else minor)
        }

        val labelStep = GlobeVisualConfig.LABEL_STEP_DEG
        val offset = GlobeVisualConfig.LABEL_OFFSET_PX
        for (lat in -QUARTER_TURN + labelStep until QUARTER_TURN step labelStep) {
            // The hemisphere's east edge belongs to the next hemisphere's west edge, so it isn't labeled twice.
            for (lon in lonMin until lonMin + HEMISPHERE_DEG.toInt() step labelStep) {
                canvas.drawText("${latLabel(lat)} ${lonLabel(lon)}", x(lon) + offset, y(lat) - offset, text)
            }
        }
        return bitmap
    }

    override fun region(box: RegionBox, level: Int): RegionImage {
        val (width, height) = box.bitmapSize(level)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(GlobeVisualConfig.PLACEHOLDER_OCEAN)
        val minor = linePaint(GlobeVisualConfig.GRID_LINE_ALPHA, GlobeVisualConfig.GRID_LINE_PX)
        val major = linePaint(GlobeVisualConfig.MAJOR_LINE_ALPHA, GlobeVisualConfig.MAJOR_LINE_PX)
        val text = textPaint()
        // Meridians are counted from the box's west edge without wrapping; their labels wrap.
        val west = box.focus.lon - box.lonHalfDeg
        fun x(lon: Int) = ((lon - west) / box.lonSpan * width).toFloat()
        fun y(lat: Int) = (box.v(lat.toDouble()) * height).toFloat()

        val step = BasemapConfig.gridStepDeg(box.latSpan)
        val lons = multiples(west, west + box.lonSpan, step)
        val lats = multiples(box.latMin, box.latMax, step)
        for (lon in lons) {
            val wrapped = wrap(lon)
            val paint = if (wrapped == 0 || abs(wrapped) == HALF_TURN) major else minor
            canvas.drawLine(x(lon), 0f, x(lon), height.toFloat(), paint)
        }
        for (lat in lats) canvas.drawLine(0f, y(lat), width.toFloat(), y(lat), if (lat == 0) major else minor)

        // Labels go on every line where the 36 px text fits between lines, otherwise on every second, third, … line:
        // Close-up's 1° lines are only 60 px apart.
        val offset = GlobeVisualConfig.LABEL_OFFSET_PX
        val lonEvery = step * ceil((text.measureText(WIDEST_LABEL) + 2 * offset) / (step * width / box.lonSpan)).toInt().coerceAtLeast(1)
        val latEvery = step * ceil((GlobeVisualConfig.LABEL_TEXT_PX + 2 * offset) / (step * height / box.latSpan)).toInt().coerceAtLeast(1)
        for (lat in lats) {
            if (lat % latEvery != 0) continue
            for (lon in lons) {
                if (wrap(lon) % lonEvery == 0) canvas.drawText("${latLabel(lat)} ${lonLabel(wrap(lon))}", x(lon) + offset, y(lat) - offset, text)
            }
        }
        return RegionImage(bitmap, box)
    }

    /** The multiples of [step] from [from] to [to]. */
    private fun multiples(from: Double, to: Double, step: Int): IntProgression =
        ceil(from / step).toInt() * step..floor(to / step).toInt() * step step step

    private fun wrap(lon: Int): Int = GlobeMath.wrap180(lon.toDouble()).roundToInt()

    private fun linePaint(alpha: Float, width: Float) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            this.alpha = (alpha * OPAQUE).roundToInt()
            strokeWidth = width
            style = Paint.Style.STROKE
        }

    private fun textPaint() =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            alpha = (GlobeVisualConfig.LABEL_ALPHA * OPAQUE).roundToInt()
            textSize = GlobeVisualConfig.LABEL_TEXT_PX
            typeface = Typeface.DEFAULT_BOLD
        }

    private fun latLabel(lat: Int) =
        when {
            lat == 0 -> "0"
            lat > 0 -> "${lat}N"
            else -> "${-lat}S"
        }

    private fun lonLabel(lon: Int) =
        when {
            lon == 0 -> "0"
            abs(lon) == HALF_TURN -> "180"
            lon > 0 -> "${lon}E"
            else -> "${-lon}W"
        }

    private companion object {
        const val OPAQUE = 255
        const val HEMISPHERE_DEG = 180f
        const val QUARTER_TURN = 90
        const val HALF_TURN = 180

        /** The longest graticule label, which sets how far apart labels must be. */
        const val WIDEST_LABEL = "89S 179W"
    }
}
