package com.uaybalam.globehop.platform

import java.time.LocalDate

/** Time sources (TECH-05). The debug `today` override arrives with the trip rules in Phase 2. */
interface Clock {
    /** Milliseconds since boot, including deep sleep. */
    fun elapsedRealtimeMs(): Long

    /** The device's local date. */
    fun today(): LocalDate
}

object SystemClock : Clock {
    override fun elapsedRealtimeMs(): Long = android.os.SystemClock.elapsedRealtime()

    override fun today(): LocalDate = LocalDate.now()
}
