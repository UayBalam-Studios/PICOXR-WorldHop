package com.uaybalam.globehop.ecs

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withClip
import com.pico.spatial.core.ecs.resource.TextureResource
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.GlobeVisualConfig
import com.uaybalam.globehop.core.airports.Tier
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.config.LabelConfig
import com.uaybalam.globehop.core.l10n.UiLanguage
import com.uaybalam.globehop.core.mesh.AtlasCell
import com.uaybalam.globehop.core.mesh.GlyphCell
import com.uaybalam.globehop.core.mesh.GlyphCells
import com.uaybalam.globehop.core.mesh.GlyphLabelBuilder
import com.uaybalam.globehop.core.mesh.GlyphPosition
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * The marker layers' atlas (D42), drawn once off the main thread: the three tier dot sprites (antialiased discs in
 * UI-11's colors, filling DOT_SPRITE_FILL of their 64 px cell), then, for every character of every IATA code, Inter
 * Bold 40 px letter cells in three plate variants: FIRST with the 55% plate's rounded left end and CELL_PAD_PX,
 * MIDDLE, and LAST with the right end and its padding, so a label's letter quads join into today's label. Each cell's
 * edge pixels repeat into a GUTTER_PX gutter, so the abutting quads don't seam. [texture] is made global: every level's
 * layer and the fade material share it. Thread-safe once built.
 */
class MarkerAtlas private constructor(
    val bitmap: Bitmap,
    val sprites: Map<Tier, AtlasCell>,
    private val glyphs: Map<Pair<Char, GlyphPosition>, GlyphCell>,
    private val text: Paint,
) : GlyphCells {
    var texture: TextureResource? = null
        private set

    override fun cell(char: Char, position: GlyphPosition): GlyphCell? = glyphs[char to position]

    /** An IATA code's width in ems as LabelPlanner wants it, or null when the atlas can't draw it. */
    fun widthEm(iata: String): Double? = GlyphLabelBuilder.widthEm(iata, this)

    /** Any text's width in ems with the trip labels' paint (LabelAtlas draws them with the same one). */
    fun textWidthEm(label: String): Double = synchronized(text) { text.measureText(label).toDouble() / LabelConfig.TEXT_PX }

    /** The atlas as a global texture, made once. Off the main thread is fine (MeshFactory.offMain). */
    fun createTexture(): TextureResource = texture ?: TextureResource.create(bitmap).also {
        it.toGlobal()
        texture = it
    }

    fun dispose() {
        texture?.let { runCatching { it.close() } }
        texture = null
        bitmap.recycle()
    }

    companion object {
        private const val ATLAS_W = 1024
        private const val GUTTER_PX = 4
        private const val OPAQUE = 255

        /** Draws the atlas for [chars], every character of the airports' IATA codes. Off the main thread. */
        fun build(context: Context, chars: Set<Char>, language: UiLanguage = UiLanguage.EN): MarkerAtlas {
            val text =
                Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = LabelTypeface.of(context, language)
                    textSize = LabelConfig.TEXT_PX.toFloat()
                    color = Color.WHITE
                }
            val cell = LabelConfig.CELL_HEIGHT_PX
            val pad = LabelConfig.CELL_PAD_PX
            val sorted = chars.sorted()
            // Every cell's pixel width: a sprite is square; a letter is its advance, plus the plate's end on a first or last.
            val widths = ArrayList<Int>()
            repeat(Tier.entries.size) { widths += cell }
            for (char in sorted) {
                val advance = ceil(text.measureText(char.toString())).toInt()
                for (position in GlyphPosition.entries) widths += advance + if (position == GlyphPosition.MIDDLE) 0 else pad
            }
            val slots = pack(widths, cell)
            val height = nextPowerOfTwo(slots.maxOf { it.second } + cell + GUTTER_PX)
            val bitmap = createBitmap(ATLAS_W, height)
            val canvas = Canvas(bitmap)
            val plate = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK; alpha = (LabelConfig.PLATE_ALPHA * OPAQUE).roundToInt() }
            val baseline = cell / 2f - (text.descent() + text.ascent()) / 2f

            fun uv(x: Int, y: Int, w: Int) = floatArrayOf(x / ATLAS_W.toFloat(), y / height.toFloat(), (x + w) / ATLAS_W.toFloat(), (y + cell) / height.toFloat())

            val sprites = LinkedHashMap<Tier, AtlasCell>()
            for ((i, tier) in Tier.entries.withIndex()) {
                val (x, y) = slots[i]
                val disc = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorOf(tier) }
                canvas.drawCircle(x + cell / 2f, y + cell / 2f, (cell / 2f * GlobeConfig.DOT_SPRITE_FILL).toFloat(), disc)
                val r = uv(x, y, cell)
                sprites[tier] = AtlasCell(r[0], r[1], r[2], r[3])
            }
            val glyphs = HashMap<Pair<Char, GlyphPosition>, GlyphCell>()
            var slot = Tier.entries.size
            for (char in sorted) {
                for (position in GlyphPosition.entries) {
                    val (x, y) = slots[slot]
                    val w = widths[slot]
                    slot++
                    canvas.withClip(x, y, x + w, y + cell) {
                        val radius = cell / 2f
                        when (position) {
                            GlyphPosition.FIRST -> drawRoundRect(RectF(x.toFloat(), y.toFloat(), (x + w + cell).toFloat(), (y + cell).toFloat()), radius, radius, plate)
                            GlyphPosition.MIDDLE -> drawRect(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + cell).toFloat(), plate)
                            GlyphPosition.LAST -> drawRoundRect(RectF((x - cell).toFloat(), y.toFloat(), (x + w).toFloat(), (y + cell).toFloat()), radius, radius, plate)
                        }
                        val left = x + if (position == GlyphPosition.FIRST) pad else 0
                        drawText(char.toString(), left.toFloat(), y + baseline, text)
                    }
                    val r = uv(x, y, w)
                    glyphs[char to position] = GlyphCell(r[0], r[1], r[2], r[3], w.toDouble() / LabelConfig.TEXT_PX)
                }
            }
            for ((i, origin) in slots.withIndex()) repeatEdges(bitmap, origin.first, origin.second, widths[i], cell)
            return MarkerAtlas(bitmap, sprites, glyphs, text)
        }

        /** Shelf-packs cells of [widths] (each [cell] tall, GUTTER_PX apart) into ATLAS_W rows; their top-left corners. */
        private fun pack(widths: List<Int>, cell: Int): List<Pair<Int, Int>> {
            val slots = ArrayList<Pair<Int, Int>>(widths.size)
            var x = GUTTER_PX
            var y = GUTTER_PX
            for (w in widths) {
                if (x + w + GUTTER_PX > ATLAS_W) {
                    x = GUTTER_PX
                    y += cell + 2 * GUTTER_PX
                }
                slots += x to y
                x += w + 2 * GUTTER_PX
            }
            return slots
        }

        /** Copies a cell's edge columns, then its edge rows, into the GUTTER_PX around it. */
        private fun repeatEdges(bitmap: Bitmap, x: Int, y: Int, w: Int, h: Int) {
            val column = IntArray(h)
            bitmap.getPixels(column, 0, 1, x, y, 1, h)
            for (g in 1..GUTTER_PX) bitmap.setPixels(column, 0, 1, x - g, y, 1, h)
            bitmap.getPixels(column, 0, 1, x + w - 1, y, 1, h)
            for (g in 0 until GUTTER_PX) bitmap.setPixels(column, 0, 1, x + w + g, y, 1, h)
            val rowWidth = w + 2 * GUTTER_PX
            val row = IntArray(rowWidth)
            bitmap.getPixels(row, 0, rowWidth, x - GUTTER_PX, y, rowWidth, 1)
            for (g in 1..GUTTER_PX) bitmap.setPixels(row, 0, rowWidth, x - GUTTER_PX, y - g, rowWidth, 1)
            bitmap.getPixels(row, 0, rowWidth, x - GUTTER_PX, y + h - 1, rowWidth, 1)
            for (g in 0 until GUTTER_PX) bitmap.setPixels(row, 0, rowWidth, x - GUTTER_PX, y + h + g, rowWidth, 1)
        }

        private fun nextPowerOfTwo(n: Int): Int {
            var size = 1
            while (size < n) size = size shl 1
            return size
        }

        private fun colorOf(tier: Tier): Int =
            when (tier) {
                Tier.T1 -> GlobeVisualConfig.DOT_T1
                Tier.T2 -> GlobeVisualConfig.DOT_T2
                Tier.T3 -> GlobeVisualConfig.DOT_T3
            }
    }
}
