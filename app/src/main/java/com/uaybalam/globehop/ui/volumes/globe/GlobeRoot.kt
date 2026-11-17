package com.uaybalam.globehop.ui.volumes.globe

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.foundation.geometry.NormalizedPoint3D
import com.uaybalam.globehop.core.globe.GlobeLayout
import com.uaybalam.globehop.core.globe.LayoutPoint
import com.uaybalam.globehop.core.trip.Field
import com.uaybalam.globehop.platform.LocalAppContainer
import com.uaybalam.globehop.ui.windows.search.DockPanels
import com.uaybalam.globehop.ui.windows.search.SearchDock
import com.uaybalam.globehop.ui.windows.search.SearchViewModel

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
    // The start screen (D43, board 21): each globe window opens the shelf beside it.
    LaunchedEffect(Unit) { app.shelf.openAtLaunch() }

    GlobeVolume(viewModel = globe, modifier = modifier)

    val view by globe.view.collectAsStateWithLifecycle()
    val volumeM by app.globeVolumeM.collectAsStateWithLifecycle()
    val layout = remember { GlobeLayout() }
    val dockTop = layout.dockTop(view.level).anchorIn(volumeM.toDouble())
    val columnRight = layout.columnRight(view.level).anchorIn(volumeM.toDouble())
    val fieldFocus = remember { Field.entries.associateWith { FocusRequester() } }

    SearchDock(viewModel = search, anchor = dockTop, fieldFocus = fieldFocus)
    val candidates = view.candidates
    DockPanels(
        viewModel = search,
        anchor = dockTop,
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
    GlobeControls(globe = globe, search = search, level = view.level, transitioning = view.transitioning, anchor = columnRight)
}

/**
 * [this] point in an Augment's anchor terms for a volume [volumeM] on a side: normalized from the volume's top-left
 * back corner, +y down, +z toward the viewer (NormalizedPoint3D's Front has z = 1).
 */
internal fun LayoutPoint.anchorIn(volumeM: Double): NormalizedPoint3D =
    NormalizedPoint3D((HALF + x / volumeM).toFloat(), (HALF - y / volumeM).toFloat(), (HALF + z / volumeM).toFloat())

private const val HALF = 0.5
