package com.uaybalam.globehop.ui.volumes.globe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pico.spatial.ui.design.HorizontalDivider
import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.geometry.DpOffset3D
import com.pico.spatial.ui.foundation.geometry.NormalizedPoint3D
import com.pico.spatial.ui.foundation.window.Augment
import com.pico.spatial.ui.foundation.window.AugmentContentAlignment
import com.uaybalam.globehop.R
import com.uaybalam.globehop.config.UiConfig
import com.uaybalam.globehop.core.companion.ChupiButton
import com.uaybalam.globehop.core.config.LevelSpecs
import com.uaybalam.globehop.platform.LocalAppContainer
import com.uaybalam.globehop.ui.common.CountBadge
import com.uaybalam.globehop.ui.common.ToolIcon
import com.uaybalam.globehop.ui.common.ToolToggle
import com.uaybalam.globehop.ui.common.probeContainerSize
import com.uaybalam.globehop.ui.common.tourHalo
import com.uaybalam.globehop.ui.theme.darkPanel
import com.uaybalam.globehop.ui.windows.search.DockScaled
import com.uaybalam.globehop.ui.windows.search.SearchViewModel
import com.uaybalam.globehop.ui.windows.search.scaled

/**
 * The controls column (UI-07, UI-30, D41, docs/ui/mockups/V2Space): an Augment left of the globe, [anchor] its right
 * edge at its middle (GlobeLayout's columnRight). Zoom in, the level's name, zoom out and Reset drive the globe as the
 * toolbar did (FR-12): + and − step one level and are disabled at the ends of the range and while a level change or
 * recenter runs. Then Talk to Chupi (2026-11-28, board 30's column: Chupi flies to its perch and its box opens, pressed
 * while the box shows; switched off, Chupi is switched on and comes), Landmarks (D43, board 21: the shelf, pressed while
 * the shelf or a preview shows), Trips with the saved count in a badge, and Settings, each pressed while its window is
 * open. The column wraps its buttons, so it grows with them (about 480 dp, 0.50 m, with Talk to Chupi). It isn't
 * focusable, so a dock field keeps the keyboard. Everything waits while the date panel is open. The first-flight tour's
 * welcome dims it to [alpha] (D44, board 25).
 *
 * Talk to Chupi can't be used while the walk-through runs, unless Chupi is gone (the human's rules, 2026-11-29): then it
 * can at any time, with the column undimmed. Missing, it's also haloed like a tour step's control, and a note beside it
 * says so ([ChupiTipAugment]); sent off by the player closing its volume, neither.
 */
@Composable
fun GlobeControls(
    globe: GlobeViewModel,
    search: SearchViewModel,
    level: Int,
    transitioning: Boolean,
    anchor: NormalizedPoint3D,
    alpha: Float = 1f,
) {
    val context = LocalContext.current
    val app = LocalAppContainer.current
    val shelf by app.landmarks.shelf.collectAsStateWithLifecycle()
    val landmarksShowing by app.containers.landmarksWanted.collectAsStateWithLifecycle()
    val tripsOpen by app.containers.tripsOpen.collectAsStateWithLifecycle()
    val settingsOpen by app.containers.settingsOpen.collectAsStateWithLifecycle()
    val chupiChat by app.chupiChat.ui.collectAsStateWithLifecycle()
    val datesOpen by search.datesOpen.collectAsStateWithLifecycle()
    val savedTrips by search.savedTrips.collectAsStateWithLifecycle()
    val savedTripsLoaded by search.savedTripsLoaded.collectAsStateWithLifecycle()
    val idle = !datesOpen
    val presence by app.companion.presence.collectAsStateWithLifecycle()
    val walkthrough by app.tour.running.collectAsStateWithLifecycle()
    val talk = ChupiButton.of(presence.presence, walkthrough, panelOpen = datesOpen)
    // How far Talk to Chupi's middle is below the column's, which its note points at. The density is read outside
    // DockScaled: a px in there is a px here, and this gives the volume's dp, which an Augment's offset is in.
    val density = LocalDensity.current
    var talkY by remember { mutableStateOf<Dp?>(null) }
    Augment(
        anchor = anchor,
        alignment = AugmentContentAlignment.CenterRight,
        offset = DpOffset3D(0.dp, 0.dp, 0.dp),
        cornerRadius = scaled(UiConfig.COLUMN_CORNER),
        enableMaterialBackground = false,
        focusable = false,
    ) {
        DockScaled {
            Column(
                modifier =
                    Modifier.alpha(if (walkthrough && talk.usable) 1f else alpha)
                        .width(UiConfig.COLUMN_WIDTH)
                        .darkPanel(UiConfig.COLUMN_CORNER)
                        .probeContainerSize(COLUMN_PROBE)
                        .padding(UiConfig.COLUMN_PADDING),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(UiConfig.COLUMN_GAP),
            ) {
                ToolIcon(
                    icon = R.drawable.ic_gh_plus,
                    label = R.string.zoom_in,
                    enabled = idle && !transitioning && level < LevelSpecs.MAX_LEVEL,
                    onClick = globe::onZoomIn,
                )
                Text(
                    text = stringResource(levelNames[level]),
                    textAlign = TextAlign.Center,
                    style = PicoTheme.typography.bodySmall,
                    color = PicoTheme.colorScheme.labelSecondary,
                    maxLines = 1,
                )
                ToolIcon(
                    icon = R.drawable.ic_gh_minus,
                    label = R.string.zoom_out,
                    enabled = idle && !transitioning && level > 0,
                    onClick = globe::onZoomOut,
                )
                ToolIcon(icon = R.drawable.ic_gh_reset, label = R.string.reset_view, enabled = idle, onClick = globe::onReset)
                HorizontalDivider(modifier = Modifier.width(UiConfig.COLUMN_DIVIDER_WIDTH))
                Box(
                    modifier =
                        // Its parent is the column inside its padding, which is even, so their middles are the same.
                        Modifier.onGloballyPositioned { button ->
                                val of = button.parentLayoutCoordinates ?: return@onGloballyPositioned
                                val middle = button.positionInParent().y + button.size.height / 2f
                                talkY = with(density) { (middle - of.size.height / 2f).toDp() }
                            }
                            .tourHalo(on = talk.tip, corner = UiConfig.MIN_TARGET / 2),
                ) {
                    ToolToggle(
                        icon = R.drawable.ic_gh_chupi,
                        label = R.string.chupi_button,
                        checked = chupiChat.open && !talk.tip,
                        enabled = talk.usable,
                        onClick = search::onChupi,
                    )
                }
                ToolToggle(
                    icon = R.drawable.ic_gh_landmark,
                    label = R.string.landmarks_button,
                    checked = landmarksShowing,
                    enabled = idle && !shelf?.cities.isNullOrEmpty(),
                ) {
                    search.onLandmarks(context)
                }
                Box {
                    ToolToggle(
                        icon = R.drawable.ic_gh_bookmark,
                        label = R.string.trips,
                        checked = tripsOpen,
                        enabled = idle && savedTripsLoaded,
                        description = stringResource(R.string.trips_cd, savedTrips.size),
                    ) {
                        search.onTrips(context)
                    }
                    if (savedTrips.isNotEmpty()) {
                        CountBadge(
                            count = savedTrips.size,
                            modifier = Modifier.align(Alignment.TopEnd).offset(UiConfig.COLUMN_BADGE_INSET, -UiConfig.COLUMN_BADGE_INSET),
                        )
                    }
                }
                ToolToggle(icon = R.drawable.ic_gh_settings, label = R.string.settings, checked = settingsOpen, enabled = idle) {
                    search.onSettings(context)
                }
            }
        }
    }
    talkY?.takeIf { talk.tip }?.let { y -> ChupiTipAugment(level = level, anchor = anchor, buttonY = y, onShown = search::onChupiTip) }
}

private val levelNames = listOf(R.string.level_0, R.string.level_1, R.string.level_2, R.string.level_3)

private const val COLUMN_PROBE = "column"
