package com.uaybalam.globehop.core.config

/** The bundled imagery (FR-18, DATA-02) and, since D48, the sharp globe's textures. */
object BasemapConfig {
    /** The basemap in the APK's assets (DATA-02, §6.4): manifest.json, t0/{west,east}.jpg, terrain/t0.png and sharp/. */
    const val ASSET_DIR = "basemap"
    const val MANIFEST_FILE = "manifest.json"

    /**
     * The sharp globe (D48): the whole globe's imagery at 16384 × 8192 (45.5 px a degree, the SDK's single-texture
     * limit) in sRGB ASTC 6×6, and its relief at 8192 × 4096 (the t1 terrain's 22.76 px a degree) in ASTC 4×4, each with
     * a full mip chain, as tools/build_basemap.py --sharp-ktx writes them. A manifest entry that differs is ignored.
     */
    const val SHARP_IMAGERY_FORMAT = "ASTC6x6_SRGB"

    /**
     * The imagery's colours are Display P3's (D48): the SDK turns a Bitmap texture from sRGB into P3, its working
     * colour space, when it's sampled, but not a KTX texture in the Shader Graph, where sRGB values would show a little
     * too saturated. So tools/build_basemap.py encodes the imagery in P3 and the app tags it DISPLAY_P3.
     */
    const val SHARP_IMAGERY_GAMUT = "DisplayP3"
    const val SHARP_IMAGERY_WIDTH = 16384
    const val SHARP_IMAGERY_HEIGHT = 8192
    const val SHARP_RELIEF_FORMAT = "ASTC4x4"
    const val SHARP_RELIEF_WIDTH = 8192
    const val SHARP_RELIEF_HEIGHT = 4096

    /**
     * Loading them (D48): right after launch the SDK's native loader may not be registered yet (D42's AssetBundle
     * finding), so a failed load is retried after SHARP_RETRY_MS, up to SHARP_LOAD_ATTEMPTS times in all.
     */
    const val SHARP_LOAD_ATTEMPTS = 4
    const val SHARP_RETRY_MS = 500L

    /**
     * The globe waits this long for them before it falls back to t0 (D48): showing t0 and then swapping in the sharp
     * textures would be the very change the human doesn't want to see.
     */
    const val SHARP_WAIT_MS = 8000L
}
