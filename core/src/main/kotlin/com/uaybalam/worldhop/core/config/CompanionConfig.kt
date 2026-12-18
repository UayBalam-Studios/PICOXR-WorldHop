package com.uaybalam.worldhop.core.config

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

    /**
     * The faint ring round its body that the system's look-at highlight lights up instead of the bird (2026-11-23):
     * just outside the spread wings (BODY_RADIUS_M), in the plane Chupi faces.
     */
    const val HALO_INNER_M = 0.140
    const val HALO_OUTER_M = 0.147
    const val HALO_SEGMENTS = 64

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

    /**
     * Clear sky between Chupi's body and the globe's silhouette or the UI beside it (3° let the globe clip it on the
     * headset, C3).
     */
    const val CLEAR_DEG = 5.0

    /**
     * Where round the globe Chupi waits, as a clock angle seen from the head (0° right, 90° above, 180° left). Chupi
     * keeps clear of the globe as the deepest level shows it (CompanionPlan), about 38° off its middle, so these lean
     * up a little to keep it in comfortable view. Right of the globe when nothing holds the right side (board 30); the
     * shelf, results, Trips and the preview open there, and windows draw over Chupi, so with any of them up it waits
     * upper left, and above the globe while Settings also holds the left. The tour's cards sit below the right spot.
     */
    const val HOME_RIGHT_CLOCK_DEG = 30.0

    /**
     * Right of the globe while a tour card shows: lower, so Chupi waits beside the welcome's right edge rather than
     * over its text (the human's feedback, 2026-11-23: "move Chupi a bit to the right"). The card is a panel Chupi
     * keeps clear of, so it's pushed out past the card's far edge. 24°, not 20°, since D51 keeps the welcome off the
     * globe (its far edge at 39.8°, not 38°): at 20° Chupi waited 42.2° right, past PICO's 42°.
     */
    const val HOME_RIGHT_TOUR_CLOCK_DEG = 24.0
    const val HOME_LEFT_CLOCK_DEG = 140.0
    const val HOME_TOP_CLOCK_DEG = 90.0

    /** The clock angles Chupi may use: clear of the dock (below), right and left only when free. */
    const val ARC_LEFT_LIMIT_DEG = 150.0
    const val ARC_LEFT_LIMIT_BUSY_DEG = 100.0
    const val ARC_RIGHT_LIMIT_FREE_DEG = -20.0
    const val ARC_RIGHT_LIMIT_BUSY_DEG = 40.0

    /** Near you, when there's no perch: upper left of the globe (upper right while Settings holds the left). */
    const val NEAR_DISTANCE_M = 1.0
    const val NEAR_CLOCK_DEG = 140.0

    /**
     * The controls column's footprint, in meters in the globe's volume (CompanionPlan.column): its width
     * (UiConfig.COLUMN_WIDTH × DOCK_SCALE at 0.8 mm a dp), and a generous height. It's about 0.50 m tall since Talk to
     * Chupi joined it (2026-11-28; 0.44 m before), but it turns to face you and on the headset its edges sat higher than
     * the layout said, so Chupi gives it room. Kept at 0.6 m then: 0.66 m moved the perch 0.4° nearer the globe
     * (RoomSpotsTest), from the outline's sparser samples, not from the column.
     */
    const val COLUMN_WIDTH_M = 0.075
    const val COLUMN_FOOTPRINT_HEIGHT_M = 0.6

    /** Off, it flies up and away, out of view, beyond home's side (this clock on the left, mirrored on the right); it comes in from there too. */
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

    /**
     * The perch window opens far enough left that Chupi on its twig clears the globe and column at the level shown by
     * this much, seen from where PICO opens windows (CompanionPlan.perchCenterXM). Until 2026-11-26 it was planned for
     * the deepest level, so no zoom covered it, and stood far from the Globe level's globe.
     */
    const val PERCH_CLEAR_DEG = 3.0

    /** A perch window that hasn't shown with its branch and Chupi loaded after this long isn't waited for. */
    const val PERCH_OPEN_TIMEOUT_MS = 8_000L

    /** The head the spots are planned from moves only when the user moves this far, so head turns don't move Chupi. */
    const val HEAD_MOVE_M = 0.25

    /**
     * A spot that moved this far (you moved, or the globe was moved) sends a resting Chupi there again, as does one
     * where it's now closer than CLEAR_DEG / 2 to the globe or the column. 5 cm re-flew it every time the globe grew a
     * little or you leaned (the headset, 2026-11-23).
     */
    const val DRIFT_M = 0.20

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

    /**
     * A pinch on Chupi is a tap when its release follows its press within this (the headset's gaze pinches took 166 ms).
     * The SDK's tap detector never fired on Chupi, though both events reached it (2026-11-23).
     */
    const val TAP_MAX_MS = 600L

    /**
     * The controls column's Talk to Chupi (2026-11-28, board 30's column) while Chupi isn't in the room yet (switched
     * off, the room opening, the model loading): it's called to its perch once it has flown in, within this. The room
     * opens ROOM_OPEN_DELAY_MS after the switch, then the model loads and the head tracker wakes (HEAD_WAIT_MS).
     */
    const val SUMMON_WAIT_MS = 30_000L

    // ---------------------------------------------------------------- is Chupi on the scene (2026-11-29)
    /**
     * How long Chupi may take to arrive (the launch, the switch, a call) before it counts as missing: the room opens
     * ROOM_OPEN_DELAY_MS after the globe, the model loads, the head tracker wakes; a refused room is asked for again
     * after ROOM_RETRY_MS.
     */
    const val COMING_GRACE_MS = 20_000L

    /** How long a Chupi that was here may be gone before it counts as missing. */
    const val LOST_GRACE_MS = 5_000L

    /** The room's frames have stopped when none came for this long. */
    const val FRAME_STALE_MS = 2_500L

    /** Drawn smaller than this across, Chupi (SPAN_M wide) isn't there. */
    const val MIN_DRAWN_M = 0.02

    /** Farther than this from the globe's center, Chupi has gone astray. */
    const val ASTRAY_M = 5.0

    /** A room asked to close that never says it went counts as gone after this. */
    const val ROOM_CLOSE_TIMEOUT_MS = 3_000L

    /** The wings hum while Chupi flies and this long after it lands, then fall quiet while it hovers still. */
    const val HUM_TAIL_MS = 1_500L

    /** After the model loads, Chupi waits this long at most for the head tracker before it appears. */
    const val HEAD_WAIT_MS = 3_000L
    const val HEAD_POLL_MS = 100L

    /**
     * A model that came without its clips (loaded while the app was paused, the headset asleep, at a first launch on
     * 2026-11-26: Chupi never moved) is loaded again this many times at most, this long after the globe is in front.
     */
    const val CLIP_RELOAD_TRIES = 2
    const val CLIP_RELOAD_DELAY_MS = 500L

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
    const val IDLE_PERCH_MS = 60_000L
    const val IDLE_NAP_MS = 300_000L

    /** How long clips cross-fade. */
    const val CROSSFADE_S = 0.25f
}
