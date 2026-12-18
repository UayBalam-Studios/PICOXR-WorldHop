package com.uaybalam.worldhop.platform

import java.time.LocalDate

/** Time sources (TECH-05). */
interface Clock {
    /** Milliseconds since boot, including deep sleep. */
    fun elapsedRealtimeMs(): Long

    /** Milliseconds since boot, not counting deep sleep: FrameDriver's frame time and the globe's interaction times. */
    fun uptimeMs(): Long

    /** Wall-clock milliseconds since the epoch: `searchedAtEpochMs` and corrupt-file names (DATA-04, DATA-06). */
    fun nowEpochMs(): Long

    /** The device's local date (D-20). */
    fun today(): LocalDate
}

object SystemClock : Clock {
    override fun elapsedRealtimeMs(): Long = android.os.SystemClock.elapsedRealtime()

    override fun uptimeMs(): Long = android.os.SystemClock.uptimeMillis()

    override fun nowEpochMs(): Long = System.currentTimeMillis()

    override fun today(): LocalDate = LocalDate.now()
}

/**
 * The app's clock: the system's, except that debug builds can fix today's date (DBG `today`, persisted in
 * `globehop_debug`). Release builds never set [fixedToday].
 */
class AppClock(private val system: Clock = SystemClock) : Clock {
    @Volatile var fixedToday: LocalDate? = null

    override fun elapsedRealtimeMs(): Long = system.elapsedRealtimeMs()

    override fun uptimeMs(): Long = system.uptimeMs()

    override fun nowEpochMs(): Long = system.nowEpochMs()

    override fun today(): LocalDate = fixedToday ?: system.today()
}
