package com.uaybalam.globehop.core.basemap

import com.uaybalam.globehop.core.config.BasemapConfig

/** The basemap's asset paths (FR-18, D45, D48, pure). */
object TileMath {
    /** The terrain's world grid (D45): `basemap/terrain/t0.png`. */
    fun terrainWorldPath(): String = "${BasemapConfig.ASSET_DIR}/terrain/t0.png"

    /** A t0 hemisphere's asset path: `basemap/t0/west.jpg` or `east.jpg`. */
    fun hemispherePath(name: String): String = "${BasemapConfig.ASSET_DIR}/${BasemapManifest.HEMISPHERES}/$name.jpg"

    /** A sharp texture's asset path (D48): its manifest [file] under basemap/, e.g. `basemap/sharp/earth.ktx`. */
    fun sharpPath(file: String): String = "${BasemapConfig.ASSET_DIR}/$file"
}
