package com.uaybalam.globehop.ui.common

import androidx.annotation.StringRes
import com.uaybalam.globehop.R
import com.uaybalam.globehop.core.fares.PriceLevel

/** Google's price level in words ("a low price"), for the status line and the fares window (D27, D28). */
@StringRes
fun PriceLevel.nameRes(): Int =
    when (this) {
        PriceLevel.LOW -> R.string.fare_level_low
        PriceLevel.TYPICAL -> R.string.fare_level_typical
        PriceLevel.HIGH -> R.string.fare_level_high
    }
