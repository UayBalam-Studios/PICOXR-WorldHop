package com.uaybalam.worldhop.core.landmarks

/** The landmarks the Stage shows: [iata]'s, for the trip that shows ([Source.TRIP]) or a debug command's destination. */
data class ShownLandmarks(val iata: String, val landmarks: List<Landmark>, val source: Source) {
    enum class Source(val code: String) {
        TRIP("trip"),
        DEBUG("debug"),
    }
}

/** Why no landmarks show; [code] goes in `landmarks_hidden reason` and `landmarks_stage … reason`. */
enum class LandmarksHidden(val code: String) {
    NO_CATALOG("no_catalog"),
    SWITCH("switch"),
    WINDOW("window"),
    NO_TRIP("no_trip"),
    NO_LANDMARKS("no_landmarks"),
}

/** What the landmarks Stage shows, or why it shows nothing. */
data class LandmarkDecision(val shown: ShownLandmarks?, val hidden: LandmarksHidden?)

/**
 * When landmarks show (D37, pure): while the Trips window is open, Settings' switch is on, and the selected trip's
 * destination has landmarks in the manifest. A debug command's destination stands in for the trip's, so the emulator
 * can show a destination no saved trip goes to; the window and the switch still decide.
 */
object LandmarkPlan {
    fun decide(
        catalog: LandmarkCatalog?,
        switchOn: Boolean,
        tripsOpen: Boolean,
        destination: String?,
        debugDestination: String? = null,
    ): LandmarkDecision {
        val hidden =
            when {
                catalog == null -> LandmarksHidden.NO_CATALOG
                !switchOn -> LandmarksHidden.SWITCH
                !tripsOpen -> LandmarksHidden.WINDOW
                (debugDestination ?: destination) == null -> LandmarksHidden.NO_TRIP
                else -> null
            }
        if (hidden != null || catalog == null) return LandmarkDecision(null, hidden ?: LandmarksHidden.NO_CATALOG)
        val iata = debugDestination ?: checkNotNull(destination)
        val landmarks = catalog.forDestination(iata)
        if (landmarks.isEmpty()) return LandmarkDecision(null, LandmarksHidden.NO_LANDMARKS)
        val source = if (debugDestination != null) ShownLandmarks.Source.DEBUG else ShownLandmarks.Source.TRIP
        return LandmarkDecision(ShownLandmarks(iata, landmarks, source), null)
    }
}
