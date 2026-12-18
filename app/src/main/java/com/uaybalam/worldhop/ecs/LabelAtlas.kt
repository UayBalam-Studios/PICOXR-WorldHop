package com.uaybalam.worldhop.ecs

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import com.uaybalam.worldhop.R
import com.uaybalam.worldhop.core.config.LabelConfig
import com.uaybalam.worldhop.core.l10n.UiLanguage
import com.uaybalam.worldhop.core.mesh.AtlasCell
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * The trip labels' atlas (FR-14, D-17): each label's text in Inter Bold (D3) at 40 px, white on a rounded #000000
 * plate at 55%, in a cell 64 px tall and (text + 24 px) wide, shelf-packed in rows of an ATLAS_PX × [heightPx] bitmap.
 * Since D42 it holds only From, To, the route, the fare and the ring's chip (the IATA labels are MarkerAtlas letters),
 * so it's TRIP_ATLAS_HEIGHT_PX tall. [widthEm] measures with the same paint, so LabelPlanner's quad and the drawn cell
 * share one aspect ratio. Thread-safe use: one atlas per caller; it runs on Dispatchers.Default.
 */
class LabelAtlas(context: Context, language: UiLanguage, private val heightPx: Int = LabelConfig.TRIP_ATLAS_HEIGHT_PX) {
    private val text =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = LabelTypeface.of(context, language)
            textSize = LabelConfig.TEXT_PX.toFloat()
            color = Color.WHITE
        }
    private val plate =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            alpha = (LabelConfig.PLATE_ALPHA * OPAQUE).roundToInt()
        }

    /** The text's width in ems at the atlas text size (FR-14's widthEm). */
    fun widthEm(label: String): Double = text.measureText(label).toDouble() / LabelConfig.TEXT_PX

    class Drawn(val bitmap: Bitmap, val cells: Map<String, AtlasCell>)

    /** Draws each key's text into a fresh atlas; labels that don't fit are left out of [Drawn.cells]. */
    fun draw(labels: Map<String, String>): Drawn {
        val size = LabelConfig.ATLAS_PX
        val rowHeight = LabelConfig.CELL_HEIGHT_PX
        val bitmap = Bitmap.createBitmap(size, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val baseline = rowHeight / 2f - (text.descent() + text.ascent()) / 2f
        val cells = LinkedHashMap<String, AtlasCell>()
        var x = 0
        var y = 0
        for ((key, label) in labels) {
            val width = ceil(text.measureText(label)).toInt() + 2 * LabelConfig.CELL_PAD_PX
            if (x + width > size) {
                x = 0
                y += rowHeight
            }
            if (y + rowHeight > heightPx || width > size) continue
            val radius = rowHeight / 2f
            canvas.drawRoundRect(RectF(x.toFloat(), y.toFloat(), (x + width).toFloat(), (y + rowHeight).toFloat()), radius, radius, plate)
            canvas.drawText(label, (x + LabelConfig.CELL_PAD_PX).toFloat(), y + baseline, text)
            cells[key] = AtlasCell(x / size.toFloat(), y / heightPx.toFloat(), (x + width) / size.toFloat(), (y + rowHeight) / heightPx.toFloat())
            x += width
        }
        return Drawn(bitmap, cells)
    }

    private companion object {
        const val OPAQUE = 255
    }
}
