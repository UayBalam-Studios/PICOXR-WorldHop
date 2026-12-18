package com.uaybalam.worldhop.data.basemap

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import com.uaybalam.worldhop.config.GlobeVisualConfig
import com.uaybalam.worldhop.core.mesh.Hemisphere
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * The Phase 1 basemap (FR-18): ocean color, a graticule every 15° with the equator, the prime meridian and ±180°
 * drawn heavier, and a "30N 60W"-style label at every 30° intersection. Labels read correctly only when the
 * texture's orientation is right, which is what the Phase 1 orientation check looks for. DBG `basemap placeholder`
 * draws the globe with it (D48: the regions it drew for the detail patches went with them). Off the main thread.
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
    }
}
