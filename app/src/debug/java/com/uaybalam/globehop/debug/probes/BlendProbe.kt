package com.uaybalam.globehop.debug.probes

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelComponent
import com.pico.spatial.core.ecs.resource.BlendingMode
import com.pico.spatial.core.ecs.resource.Resource
import com.pico.spatial.core.ecs.resource.TextureResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Vector3
import com.uaybalam.globehop.config.GlobeVisualConfig
import com.uaybalam.globehop.core.config.GlobeConfig
import com.uaybalam.globehop.core.mesh.MeshData
import com.uaybalam.globehop.ecs.GlobeHandle
import com.uaybalam.globehop.ecs.MeshFactory
import com.uaybalam.globehop.ecs.transform
import com.uaybalam.globehop.log.GhLog
import kotlin.math.roundToInt

/**
 * Phase 1 blend probe (task 9): a 0.10 × 0.03 m quad in front of the globe, textured with a runtime bitmap of
 * white "FROM · TIJ" on a 55% black plate, drawn with BlendingMode.TRANSPARENT. The human checks that the plate is
 * see-through around the text (R-05) and that the text reads upright (texture V orientation). Main thread.
 */
class BlendProbe(private val label: String) {
    private var entity: Entity? = null
    private val resources = mutableListOf<Resource>()
    private var bitmap: Bitmap? = null

    val isOn: Boolean get() = entity != null

    fun toggle(globe: GlobeHandle?) {
        if (entity != null) remove() else if (globe != null) add(globe)
    }

    fun remove() {
        entity?.destroy() ?: return
        entity = null
        resources.forEach { runCatching { it.close() } }
        resources.clear()
        bitmap?.recycle()
        bitmap = null
        GhLog.evt("probe_blend", "state" to "off")
    }

    private fun add(globe: GlobeHandle) {
        val scale = globe.geometry.scale
        val width = GlobeVisualConfig.BLEND_QUAD_WIDTH_M * scale
        val height = GlobeVisualConfig.BLEND_QUAD_HEIGHT_M * scale
        val z = globe.geometry.r0M + GlobeVisualConfig.BLEND_QUAD_GAP_M * scale
        val labelBitmap = labelBitmap().also { bitmap = it }
        val texture = TextureResource.create(labelBitmap).also { resources += it }
        val mesh = MeshFactory.resource(MeshFactory.model(quad(width.toFloat(), height.toFloat())), "probe_blend").also { resources += it }
        val material =
            UnlitMaterial.create(BlendingMode.TRANSPARENT).apply { setBaseColorTexture(texture) }
        val quadEntity =
            Entity().apply {
                transform.setPosition(Vector3(0f, 0f, z.toFloat()))
                components.set(ModelComponent(mesh, material))
            }
        globe.root.addChild(quadEntity)
        entity = quadEntity
        GhLog.evt("probe_blend", "state" to "on", "blending" to "TRANSPARENT", "z_m" to z)
    }

    private fun labelBitmap(): Bitmap {
        val w = GlobeVisualConfig.BLEND_BITMAP_WIDTH_PX
        val h = GlobeVisualConfig.BLEND_BITMAP_HEIGHT_PX
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val plate =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                alpha = (GlobeVisualConfig.LABEL_PLATE_ALPHA * OPAQUE).roundToInt()
            }
        val radius = h / 2f
        canvas.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), radius, radius, plate)
        val text =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = GlobeVisualConfig.BLEND_TEXT_PX
                typeface = Typeface.DEFAULT_BOLD
                textAlign = Paint.Align.CENTER
            }
        val baseline = h / 2f - (text.descent() + text.ascent()) / 2f
        canvas.drawText(label, w / 2f, baseline, text)
        return bmp
    }

    /**
     * An XY quad facing +z, centered on its origin, with the bitmap's top-left at its top-left corner (v flipped per
     * GlobeConfig.FLIP_V, as the globe's meshes are). CCW from the front.
     */
    private fun quad(width: Float, height: Float): MeshData {
        val x = width / 2
        val y = height / 2
        val top = if (GlobeConfig.FLIP_V) 1f else 0f
        val bottom = 1f - top
        return MeshData(
            positions = floatArrayOf(-x, y, 0f, x, y, 0f, -x, -y, 0f, x, -y, 0f),
            normals = floatArrayOf(0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f),
            uvs = floatArrayOf(0f, top, 1f, top, 0f, bottom, 1f, bottom),
            indices = intArrayOf(0, 2, 3, 0, 3, 1),
        )
    }

    private companion object {
        const val OPAQUE = 255
    }
}
