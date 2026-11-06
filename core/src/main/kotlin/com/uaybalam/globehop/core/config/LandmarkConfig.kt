package com.uaybalam.globehop.core.config

/**
 * Trip landmarks (D37, the human's request 2026-11-05): a destination's iconic landmarks as props in the room, in a
 * Mixed Stage (Full Space), from `assets/landmarks/landmarks.json`. The manifest's rules are mirrored in
 * `tools/landmark_editor`, so a change goes in both.
 */
object LandmarkConfig {
    /** The manifest and its models, under the app's assets. Models are named relative to the manifest's folder. */
    const val ASSET_DIR = "landmarks"
    const val MANIFEST_FILE = "landmarks.json"

    const val MANIFEST_VERSION = 1

    /** A destination is an airport's IATA code; a landmark id a lowercase slug, unique within its destination. */
    val IATA = Regex("^[A-Z]{3}$")
    val ID = Regex("^[a-z0-9-]+$")
    val MODEL = Regex("^models/[A-Za-z0-9_.-]+\\.glb$")

    const val MAX_PER_DESTINATION = 6

    /** A landmark's height in the room, and how far from the user's feet any coordinate may be (a life-size one sits far off). */
    const val MIN_HEIGHT_M = 0.05
    const val MAX_HEIGHT_M = 500.0
    const val MAX_DISTANCE_M = 300.0

    /** The Stage closes this long after the landmarks stop showing, so clicking through trips doesn't flicker in and out of Full Space. */
    const val CLOSE_DELAY_MS = 1_500L
}
