package com.uaybalam.globehop.ui.stage

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.pico.spatial.ui.foundation.content.SpatialView
import com.uaybalam.globehop.ecs.LandmarkProps
import com.uaybalam.globehop.platform.ContainerIds
import com.uaybalam.globehop.platform.LocalAppContainer
import com.uaybalam.globehop.ui.common.ContainerLifecycle

/**
 * The landmarks Stage's content (D37): a SpatialView holding [LandmarkProps]' root, in the Stage's floor frame (the
 * origin on the floor under the user when the Stage opened, +y up, −z ahead). It shows whatever LandmarkDirector shows,
 * and tells ContainerController when the Stage goes, whether GlobeHop or the system closed it.
 */
@Composable
fun LandmarksStage() {
    val app = LocalAppContainer.current
    val props = remember { LandmarkProps(app.landmarks::modelUri) }
    ContainerLifecycle(container = ContainerIds.LANDMARKS, onGone = app.containers::onLandmarksGone)
    DisposableEffect(props) { onDispose { props.destroy() } }
    SpatialView(initial = { content, _ -> content.addEntity(props.root) })
    LaunchedEffect(props) { app.landmarkDirector.shown.collect { props.show(it) } }
}
