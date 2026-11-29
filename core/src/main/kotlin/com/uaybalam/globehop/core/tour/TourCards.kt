package com.uaybalam.globehop.core.tour

import com.uaybalam.globehop.core.trip.BlockReason
import com.uaybalam.globehop.core.trip.TripCheck

/**
 * The walk-through's steps (D51, boards 35–37; D44's four steps, destination first): where you'd like to go, where you
 * fly from, the dates, then Search. Its stages ([TourStage]) group them as the welcome lists them.
 */
enum class TourStep(val code: String, val stage: TourStage) {
    TO("to", TourStage.PLACE),
    FROM("from", TourStage.FLIGHT),
    DATES("dates", TourStage.FLIGHT),
    SEARCH("search", TourStage.FLIGHT),
    ;

    companion object {
        /**
         * The step a trip needs next. A trip without a To asks for one first, whatever else it lacks (D51: you pick a
         * place before an airport to fly from); then it follows the search's own check, so what blocks Search is what
         * the walk-through asks for. The same airport twice asks for From again, since To was the choice.
         */
        fun of(check: TripCheck, hasTo: Boolean): TourStep =
            when {
                !hasTo -> TO
                check == TripCheck.Ready -> SEARCH
                else ->
                    when ((check as TripCheck.Blocked).reason) {
                        BlockReason.NO_FROM, BlockReason.SAME_AIRPORT -> FROM
                        BlockReason.NO_TO -> TO
                        BlockReason.NO_DEPARTURE,
                        BlockReason.DEPARTURE_PAST,
                        BlockReason.TOO_FAR_AHEAD,
                        BlockReason.NO_RETURN,
                        BlockReason.RETURN_BEFORE_DEPARTURE,
                        -> DATES
                    }
            }
    }
}

/** The walk-through's three stages (D51), numbered 1–3 on the welcome and on the bar over each line. */
enum class TourStage {
    PLACE,
    FLIGHT,
    DAYS,
    ;

    val number: Int get() = ordinal + 1

    companion object {
        val COUNT = entries.size
    }
}

/** What the last card reports (board 29): the fares while they load, once they're in, a failure, or the browser. */
enum class TourResult(val code: String) {
    LOADING("loading"),
    READY("ready"),
    FAILED("failed"),

    /** No SerpApi key: Search opened the provider's site instead of the results window. */
    BROWSER("browser"),
}

/** Where a tour started (`tour_shown source=…`): a fresh install's launch, Settings' Replay the tour, or DBG. */
enum class TourSource(val code: String) {
    LAUNCH("launch"),
    SETTINGS("settings"),
    DEBUG("debug"),
}

/** How the tour's step 2 ended (`tour_done mode=…`): a search (fares or the browser), or offline a saved plan (D57). */
enum class TourMode(val code: String) {
    FARES("fares"),
    BROWSER("browser"),
    PLAN("plan"),
}

/**
 * Where a card sits by the globe (TourLayout): [BESIDE] it on the right, [BESIDE_DOCK] right of the search dock, its
 * pointer on Search, or [UNDER_DOCK] under the search dock (the results' and the saved trip's cards: the windows on
 * the right are theirs, and nothing covers the globe, D51).
 */
enum class TourPlacement {
    BESIDE,
    BESIDE_DOCK,
    UNDER_DOCK,
}

/**
 * The card on show (D44, D51): the welcome (board 34), a step (35, 36), what came of the search (37), or the trip saved
 * (38). In Chupi's box over its perch, or beside the globe when Chupi isn't there.
 */
sealed interface TourCard {
    /** `tour_shown card=…`. */
    val code: String

    val placement: TourPlacement

    /** The stage its bar shows as current; [Done]'s stage is the last, and [Saved] completes them all (null). */
    val stage: TourStage?

    data object Welcome : TourCard {
        override val code = "welcome"
        override val placement = TourPlacement.BESIDE
        override val stage: TourStage? = null
    }

    data class Step(val step: TourStep) : TourCard {
        override val code get() = step.code
        /** The dates' hangs under the dock: the calendar has the globe's right (2026-11-29). */
        override val placement
            get() =
                when (step) {
                    TourStep.SEARCH -> TourPlacement.BESIDE_DOCK
                    TourStep.DATES -> TourPlacement.UNDER_DOCK
                    TourStep.TO, TourStep.FROM -> TourPlacement.BESIDE
                }
        override val stage: TourStage? get() = step.stage
    }

    data class Done(val result: TourResult) : TourCard {
        override val code get() = "done"
        override val placement get() = TourPlacement.UNDER_DOCK
        override val stage: TourStage? get() = TourStage.DAYS
    }

    /**
     * A fare was saved, or offline a plan (D57): the trip opens in Trips on Plan my trip, and the card says so with Done
     * (board 38).
     */
    data object Saved : TourCard {
        override val code = "saved"
        override val placement = TourPlacement.UNDER_DOCK
        override val stage: TourStage? = null
    }
}
