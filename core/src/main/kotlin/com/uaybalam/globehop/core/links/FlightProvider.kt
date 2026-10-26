package com.uaybalam.globehop.core.links

import com.uaybalam.globehop.core.config.LinkConfig

/** Where Search flights sends the user (D-06, FR-06). LinkConfig.ENABLED turns off one that fails the headset checks. */
enum class FlightProvider {
    GOOGLE_FLIGHTS,
    KAYAK,
    SKYSCANNER,
    ;

    companion object {
        /** The providers Settings lists, in this order (UI-09). */
        fun enabled(flags: Map<FlightProvider, Boolean> = LinkConfig.ENABLED): List<FlightProvider> =
            entries.filter { flags[it] == true }
    }
}
