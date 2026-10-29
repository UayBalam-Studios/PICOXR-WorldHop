package com.uaybalam.globehop.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.pico.spatial.ui.design.Button
import com.pico.spatial.ui.design.ButtonDefaults
import com.pico.spatial.ui.design.Icon
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.windows.SnackbarDuration
import com.pico.spatial.ui.design.windows.SnackbarHostState
import com.pico.spatial.ui.design.windows.SnackbarResult

/**
 * Shows [message] as the brand's toast (12_trips_saved, D33): opaque [GlobeHopColors.toast] instead of the glass, the
 * message in [GlobeHopColors.onToast], and the [icon] and [action] in [GlobeHopColors.toastAccent]. The action is a text
 * button that performs the snack's action, so the result reads as with the String overload.
 */
suspend fun SnackbarHostState.showBrand(
    message: String,
    icon: Int? = null,
    action: String? = null,
    duration: SnackbarDuration = SnackbarDuration.Default,
): SnackbarResult =
    show(
        message = { Text(text = message, color = GlobeHopColors.onToast) },
        leadingIcon =
            if (icon != null) {
                { Icon(painter = painterResource(icon), contentDescription = null, tint = GlobeHopColors.toastAccent) }
            } else {
                null
            },
        trailingActions =
            if (action != null) {
                {
                    Button(
                        onClick = { performAction() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = GlobeHopColors.toastAccent),
                    ) {
                        Text(text = action)
                    }
                }
            } else {
                null
            },
        duration = duration,
        enableBackgroundMaterial = false,
        backgroundColor = GlobeHopColors.toast,
    )
