package com.uaybalam.globehop.ui.volumes.globe

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import com.pico.spatial.ui.foundation.geometry.NormalizedPoint3D
import com.uaybalam.globehop.core.globe.GlobeLayout
import com.uaybalam.globehop.core.globe.LayoutPoint
import com.uaybalam.globehop.core.config.TourConfig
import com.uaybalam.globehop.core.tour.TourCard
import com.uaybalam.globehop.core.tour.TourStep
import com.uaybalam.globehop.core.trip.Field
import com.uaybalam.globehop.domain.FareState
import com.uaybalam.globehop.domain.TourSession
import com.uaybalam.globehop.platform.LocalAppContainer
import com.uaybalam.globehop.ui.common.nameRes
import com.uaybalam.globehop.ui.windows.search.DockPanels
import com.uaybalam.globehop.ui.windows.search.SearchDock
import com.uaybalam.globehop.ui.windows.search.SearchViewModel
import com.uaybalam.globehop.ui.windows.search.TourDock

/**
 * The launch window's content (D41): the globe, then its Augments, the search dock under it, the panels above the
 * dock and the controls column left of it. The search and globe state holders live here, so the dock, its panels and
 * the column share them (the date panel disables the column too). The Augments sit where `:core`'s GlobeLayout puts
 * them for the current level, on a plane in front of the sphere, so they keep clear of the globe and in view as it
 * grows; their anchors follow the volume's size, which is what an Augment's anchor is normalized to.
 */
@Composable
fun GlobeRoot(modifier: Modifier = Modifier) {
    val app = LocalAppContainer.current
    val globe =
        remember {
            app.containers.onGlobeCreated()
            GlobeViewModel(app)
        }
    val search = remember { SearchViewModel(app) }
    DisposableEffect(search) {
        search.start()
        onDispose { search.dispose() }
    }
    LaunchedEffect(Unit) { search.onFirstComposition() }
    // The start screen (D43, board 21): each globe window opens the shelf beside it, or the first-flight tour's welcome
    // on a fresh install (D44).
    LaunchedEffect(Unit) { app.tour.atLaunch() }

    GlobeVolume(viewModel = globe, modifier = modifier)

    val view by globe.view.collectAsStateWithLifecycle()
    val volumeM by app.globeVolumeM.collectAsStateWithLifecycle()
    val layout = remember { GlobeLayout() }
    val dockTop = layout.dockTop(view.level).anchorIn(volumeM.toDouble())
    val columnRight = layout.columnRight(view.level).anchorIn(volumeM.toDouble())
    val fieldFocus = remember { Field.entries.associateWith { FocusRequester() } }

    // The first-flight tour's card (D44) and how the dock and the column look under it.
    val tourCard by app.tour.card.collectAsStateWithLifecycle()
    val tourDock = TourDock.of(tourCard)
    SearchDock(viewModel = search, anchor = dockTop, fieldFocus = fieldFocus, tour = tourDock)
    val candidates = view.candidates
    DockPanels(
        viewModel = search,
        anchor = dockTop,
        touring = tourCard != null,
        candidates =
            candidates?.let { list ->
                {
                    CandidateListPanel(
                        list = list,
                        transitioning = view.transitioning,
                        onChoose = globe::onChooseCandidate,
                        onZoomInHere = globe::onZoomInHere,
                        onCancel = globe::onCancelCandidates,
                    )
                }
            },
    )
    GlobeControls(
        globe = globe,
        search = search,
        level = view.level,
        transitioning = view.transitioning,
        anchor = columnRight,
        alpha = tourDock.columnAlpha,
    )

    // The tour's card beside the globe, and step 3's date panel, which opens by itself once each time the step starts
    // (board 20), after the route's fly-to.
    val trip by app.tripRepository.state.collectAsStateWithLifecycle()
    val settings by app.settings.state.collectAsStateWithLifecycle()
    val fares by app.fares.state.collectAsStateWithLifecycle()
    tourCard?.let { card ->
        TourCardAugment(
            card = card,
            level = view.level,
            volumeM = volumeM.toDouble(),
            tripType = trip.tripType,
            faresOff = fares is FareState.Off,
            provider = stringResource(settings.effectiveProvider().nameRes()),
            onShowMe = app.tour::showMe,
            onSkip = app.tour::skip,
            onDone = app.tour::finish,
            onFootprint = app.companion::onTourCard,
        )
    }
    LaunchedEffect(tourCard) {
        if (tourCard == TourCard.Step(TourStep.DATES) && app.tour.takeDatesOffer()) {
            delay(TourConfig.DATES_DELAY_MS)
            search.onOpenDates(TourSession.REASON_TOUR)
        }
    }
}

/**
 * [this] point in an Augment's anchor terms for a volume [volumeM] on a side: normalized from the volume's top-left
 * back corner, +y down, +z toward the viewer (NormalizedPoint3D's Front has z = 1).
 */
internal fun LayoutPoint.anchorIn(volumeM: Double): NormalizedPoint3D =
    NormalizedPoint3D((HALF + x / volumeM).toFloat(), (HALF - y / volumeM).toFloat(), (HALF + z / volumeM).toFloat())

private const val HALF = 0.5
