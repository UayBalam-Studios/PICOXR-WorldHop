package com.uaybalam.globehop.core.config

/**
 * Chupi, the hummingbird companion (D50): its size, where it waits in the room, how it flies and when it rests. C3
 * flies it in the room Stage without AI. Angles are seen from the user's head; a window always draws over Stage
 * content, so every spot and flight keeps Chupi's whole body outside the globe's silhouette and its attachments.
 */
object CompanionConfig {
    /** The model (`assets/models/chupi.glb`) is 1 unit across its wings; in the room it's this wide. */
    const val MODEL_URI = "asset://models/chupi.glb"
    const val SPAN_M = 0.25
    const val MODEL_SPAN = 1.0

    /** Its pinch target, a sphere round its body. */
    const val COLLIDER_RADIUS_M = 0.12

    /** The sound bank and its manifest, under the app's assets. */
    const val SOUND_DIR = "audio/chupi"
    const val SOUND_MANIFEST = "audio/chupi/sounds.json"
    const val SOUND_MANIFEST_VERSION = 1

    // ---------------------------------------------------------------- the room
    /** The head's height above the Stage floor until the headset reports one (C0 read 1.55 m sitting). */
    const val DEFAULT_HEAD_Y_M = 1.55

    /** A head reported lower than this isn't one: right after it starts, the tracker reports all zeros. */
    const val MIN_HEAD_Y_M = 0.4

    /** How far from the head Chupi waits: nearer than the globe, so it looks its size and stays clear. */
    const val HOME_DISTANCE_M = 1.30

    /** Clear sky between Chupi's body and the globe's silhouette (3° let the globe clip it on the headset, C3). */
    const val CLEAR_DEG = 5.0

    /**
     * Where round the globe Chupi waits, as a clock angle seen from the head (0° right, 90° above, 180° left). Right of
     * the globe when nothing holds the right side (board 30); the shelf, results, Trips and the preview open there, and
     * windows draw over Chupi, so with any of them up it waits upper left.
     */
    const val HOME_RIGHT_CLOCK_DEG = 12.0
    const val HOME_LEFT_CLOCK_DEG = 138.0

    /** The clock angles Chupi may use: above the controls column (left) and the dock (below); right only when free. */
    const val ARC_LEFT_LIMIT_DEG = 145.0
    const val ARC_RIGHT_LIMIT_FREE_DEG = -20.0
    const val ARC_RIGHT_LIMIT_BUSY_DEG = 40.0

    /** Near you, when there's no perch: upper left of the globe, well above the controls column, seen from the head. */
    const val NEAR_DISTANCE_M = 1.0
    const val NEAR_CLOCK_DEG = 120.0

    /** Off, it flies up and away to the left, out of view, before it goes. */
    const val AWAY_DISTANCE_M = 2.4
    const val AWAY_CLOCK_DEG = 125.0
    const val AWAY_EXTRA_DEG = 38.0

    // ---------------------------------------------------------------- the perch window
    /**
     * Chupi rests in its own window (the human's idea, 2026-11-22): a small fixed-scale volume like the landmark preview,
     * hidden until Chupi first goes to rest, left of the globe, holding a branch. While it rests, Chupi is drawn inside
     * that window, so nothing draws over it and it moves with the branch when you drag the window. Sizes in meters.
     */
    const val PERCH_VOLUME_W_M = 0.44f
    const val PERCH_VOLUME_H_M = 0.50f
    const val PERCH_VOLUME_D_M = 0.38f

    /** The branch (`tools/companion_model/build_perch.py`), its base this far above the volume's floor. */
    const val PERCH_MODEL_URI = "asset://models/PH_chupi_perch.glb"
    const val PERCH_FLOOR_CLEAR_M = 0.02

    /** Where Chupi's feet go on the branch, in its own frame: its node `perch_point`, else this copy of it. */
    const val PERCH_POINT_NODE = "perch_point"
    const val PERCH_POINT_X_M = 0.0
    const val PERCH_POINT_Y_M = 0.1935
    const val PERCH_POINT_Z_M = 0.0

    /**
     * Perched, Chupi's body's center (the model's origin) is this far above the twig's top: its belly's lowest point is
     * 0.165 model units under the center at 0.25 m across (measured in Blender, perch_idle), so it sits on the twig,
     * its tail hanging behind it.
     */
    const val PERCH_LIFT_M = 0.042

    /**
     * Chupi flies in the room to a hover this far above its resting spot, then lands in the window while perch_land
     * plays (PERCH_LAND_MS of it); to leave, it rises back there while take_off plays (0.6 s), then flies on in the
     * room. The hover stays inside the window, so the hand-over happens where both copies can be.
     */
    const val PERCH_APPROACH_UP_M = 0.10
    const val PERCH_LAND_MS = 500L
    const val PERCH_RISE_MS = 600L

    /** The branch fades in as Chupi heads for it, and out this long after Chupi leaves it. */
    const val PERCH_FADE_MS = 400L
    const val PERCH_HIDE_DELAY_MS = 700L

    /** A perch window that hasn't shown with its branch and Chupi loaded after this long isn't waited for. */
    const val PERCH_OPEN_TIMEOUT_MS = 8_000L

    /** The head the spots are planned from moves only when the user moves this far, so head turns don't move Chupi. */
    const val HEAD_MOVE_M = 0.25

    /** Where the globe's center is from the head until the room can measure it (C0: 0.37 m down, 2.03 m ahead). */
    const val DEFAULT_GLOBE_DOWN_M = 0.37
    const val DEFAULT_GLOBE_AHEAD_M = 2.03

    /** A spot that moved this far (the globe was moved or grew) sends a resting Chupi there again. */
    const val DRIFT_M = 0.05

    /** How often Chupi checks the clock (idle, holds) and the room. */
    const val TICK_MS = 1_000L

    /** The room was refused (the headset asleep): ask again this often while Chupi is on. */
    const val ROOM_RETRY_MS = 15_000L

    /** After the globe comes to the front, the room opens this much later, so the launch settles first. */
    const val ROOM_OPEN_DELAY_MS = 1_500L

    // ---------------------------------------------------------------- flight
    /** Darting speed, and the shortest and longest flight. */
    const val DART_SPEED_MPS = 1.1
    const val MIN_FLIGHT_MS = 550L
    const val MAX_FLIGHT_MS = 2_400L

    /** Mid-flight, the path bows out from the globe by this much, so flights curve. */
    const val FLIGHT_BOW_DEG = 6.0

    /** A flight this short is a glide: Chupi keeps hovering and doesn't lean into a dart. */
    const val GLIDE_MAX_M = 0.18

    /** How fast Chupi turns to face where it looks, in degrees a second. */
    const val TURN_DEG_PER_S = 360.0

    /**
     * Facing you up and down too (the human's request, 2026-11-22): Chupi tips its body toward your eyes, this share of
     * the way (less on a perch), never more than these limits, at this speed.
     */
    const val FACE_PITCH_SHARE = 0.75
    const val PERCH_PITCH_SHARE = 0.4
    const val FACE_UP_MAX_DEG = 25.0
    const val FACE_DOWN_MAX_DEG = 40.0
    const val PITCH_DEG_PER_S = 120.0

    /** The wings hum while Chupi flies and this long after it lands, then fall quiet while it hovers still. */
    const val HUM_TAIL_MS = 1_500L

    /** After the model loads, Chupi waits this long at most for the head tracker before it appears. */
    const val HEAD_WAIT_MS = 3_000L
    const val HEAD_POLL_MS = 100L

    /** Whole-body spins for happy and excited (the clips never turn a bone past 120°). */
    const val SPIN_MS = 700L

    // ---------------------------------------------------------------- hovering
    /** The hover bob: two slow sines up and down, one side to side (the clip beats the wings). */
    const val BOB_M = 0.012
    const val BOB_HZ = 0.55
    const val BOB2_M = 0.005
    const val BOB2_HZ = 1.3
    const val SWAY_M = 0.006
    const val SWAY_HZ = 0.35

    // ---------------------------------------------------------------- behaviour
    /** Pointing at the globe after From or To changes, near you after a pinch: then home. */
    const val POINT_HOLD_MS = 4_000L
    const val NEAR_HOLD_MS = 6_000L

    /** Idle at home this long, it perches and preens; perched this long, it naps. */
    const val IDLE_PERCH_MS = 120_000L
    const val IDLE_NAP_MS = 300_000L

    /** How long clips cross-fade. */
    const val CROSSFADE_S = 0.25f
}
