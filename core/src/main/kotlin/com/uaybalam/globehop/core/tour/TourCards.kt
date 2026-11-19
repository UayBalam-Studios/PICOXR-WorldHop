package com.uaybalam.globehop.core.tour

import com.uaybalam.globehop.core.trip.BlockReason
import com.uaybalam.globehop.core.trip.TripCheck

/** The first-flight tour's four steps (D44, boards 26, 27, 20 and 28), numbered 1–4 on their cards. */
enum class TourStep(val code: String) {
    FROM("from"),
    TO("to"),
    DATES("dates"),
    SEARCH("search"),
    ;

    val number: Int get() = ordinal + 1

    companion object {
        val COUNT = entries.size

        /**
         * The step a trip needs next. It follows the search's own check, so what blocks Search is what the tour asks
         * for: picking out of order just moves the card, and the same airport twice asks for To again.
         */
        fun of(check: TripCheck): TourStep =
            when (check) {
                TripCheck.Ready -> SEARCH
                is TripCheck.Blocked ->
                    when (check.reason) {
                        BlockReason.NO_FROM -> FROM
                        BlockReason.NO_TO, BlockReason.SAME_AIRPORT -> TO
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

/** How the tour's search ran (`search_started mode=…`). */
enum class TourMode(val code: String) {
    FARES("fares"),
    BROWSER("browser"),
}

/**
 * Where a card sits by the globe (TourLayout): [BESIDE] it on the right, [BESIDE_DOCK] right of the search dock, its
 * pointer on Search, or [OVER_GLOBE] in front of its upper right, pointing at the results window.
 */
enum class TourPlacement {
    BESIDE,
    BESIDE_DOCK,
    OVER_GLOBE,
}

/** The card on show (D44): the welcome (board 25), a step (26, 27, 20, 28) or the last card (29). */
sealed interface TourCard {
    /** `tour_shown card=…`. */
    val code: String

    val placement: TourPlacement

    data object Welcome : TourCard {
        override val code = "welcome"
        override val placement = TourPlacement.BESIDE
    }

    data class Step(val step: TourStep) : TourCard {
        override val code get() = step.code
        override val placement get() = if (step == TourStep.SEARCH) TourPlacement.BESIDE_DOCK else TourPlacement.BESIDE
    }

    data class Done(val result: TourResult) : TourCard {
        override val code get() = "done"
        override val placement get() = if (result == TourResult.BROWSER) TourPlacement.BESIDE else TourPlacement.OVER_GLOBE
    }
}
