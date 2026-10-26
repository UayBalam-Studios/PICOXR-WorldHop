package com.uaybalam.globehop.ui.common

import androidx.annotation.StringRes
import com.uaybalam.globehop.R
import com.uaybalam.globehop.core.links.FlightProvider

/** The provider's display name (§6.5), for the status line and Settings. */
@StringRes
fun FlightProvider.nameRes(): Int =
    when (this) {
        FlightProvider.GOOGLE_FLIGHTS -> R.string.provider_google
        FlightProvider.KAYAK -> R.string.provider_kayak
        FlightProvider.SKYSCANNER -> R.string.provider_skyscanner
    }
