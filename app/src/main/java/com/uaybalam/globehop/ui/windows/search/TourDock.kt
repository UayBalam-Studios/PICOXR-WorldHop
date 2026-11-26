package com.uaybalam.globehop.ui.windows.search

import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.tour.TourCard
import com.uaybalam.globehop.core.tour.TourStep

/** The search dock's controls a walk-through card points at or dims (D44, D51). */
enum class DockControl {
    FROM,
    TO,
    SWAP,
    DATES,
    SEARCH,
}

/**
 * How the dock and the column look under a walk-through card (D44, D51; boards 34–36): the control the card is about
 * ([target]) gets the halo, and the ones it dims are drawn at [alpha]. Under the welcome the whole dock and the column
 * wait at TOUR_WELCOME_DIM_ALPHA while Chupi says hello. Where you'd like to go rings To; where you fly from rings From.
 * Everything stays usable. Pure.
 */
data class TourDock(val target: DockControl?, val dimmed: Set<DockControl>, val alpha: Float, val columnAlpha: Float) {
    fun alphaOf(control: DockControl): Float = if (control in dimmed) alpha else OPAQUE

    companion object {
        private const val OPAQUE = 1f

        val NONE = TourDock(null, emptySet(), OPAQUE, OPAQUE)

        fun of(card: TourCard?): TourDock =
            when (card) {
                null, is TourCard.Done, TourCard.Saved -> NONE
                TourCard.Welcome -> TourDock(null, DockControl.entries.toSet(), UiConfig.TOUR_WELCOME_DIM_ALPHA, UiConfig.TOUR_WELCOME_DIM_ALPHA)
                is TourCard.Step ->
                    when (card.step) {
                        TourStep.TO ->
                            TourDock(DockControl.TO, setOf(DockControl.FROM, DockControl.SWAP, DockControl.DATES, DockControl.SEARCH), UiConfig.TOUR_DIM_ALPHA, OPAQUE)
                        TourStep.FROM -> TourDock(DockControl.FROM, setOf(DockControl.SWAP, DockControl.DATES, DockControl.SEARCH), UiConfig.TOUR_DIM_ALPHA, OPAQUE)
                        TourStep.DATES -> TourDock(DockControl.DATES, setOf(DockControl.SEARCH), UiConfig.TOUR_DIM_ALPHA, OPAQUE)
                        TourStep.SEARCH ->
                            TourDock(DockControl.SEARCH, setOf(DockControl.FROM, DockControl.TO, DockControl.SWAP, DockControl.DATES), UiConfig.TOUR_SOFT_DIM_ALPHA, OPAQUE)
                    }
            }
    }
}
