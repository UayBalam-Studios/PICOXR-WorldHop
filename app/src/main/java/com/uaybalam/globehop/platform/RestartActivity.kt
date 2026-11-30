package com.uaybalam.globehop.platform

import android.app.Activity
import android.app.ActivityManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.os.Process
import android.os.SystemClock
import com.uaybalam.globehop.core.config.L10nConfig
import com.uaybalam.globehop.log.GhLog

/**
 * A restart's second half (D59), in its own process (`:restart`) and with no window (Theme.NoDisplay). World Hop's
 * main process starts it; this ends that process, waits until it's really gone, then opens the launch window, which so
 * starts in a fresh process. Started from the dying process, the launch was handed to it and removed with it ("app
 * died, no saved state" on the emulator, 2026-11-29); and PICO removes an app's windows when its main process dies,
 * so the main process mustn't die before this runs, and the launch window mustn't be opened from this Activity. It
 * finishes before it resumes, as NoDisplay asks.
 */
class RestartActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pid = intent.getIntExtra(EXTRA_PID, 0)
        val started = SystemClock.elapsedRealtime()
        if (pid > 0 && pid != Process.myPid()) {
            Process.killProcess(pid)
            val manager = getSystemService(ActivityManager::class.java)
            val deadline = started + L10nConfig.RESTART_DEATH_WAIT_MS
            while (SystemClock.elapsedRealtime() < deadline && manager?.runningAppProcesses.orEmpty().any { it.pid == pid }) {
                SystemClock.sleep(L10nConfig.RESTART_POLL_MS)
            }
        }
        GhLog.evt("app_restart", "step" to "launch", "waited_ms" to SystemClock.elapsedRealtime() - started)
        // From the application, not this Activity: PICO closes a window opened from another when that one's process
        // ends. This process isn't ended either; the system reclaims it.
        applicationContext.startActivity(Intent.makeRestartActivityTask(ComponentName(this, LaunchActivity::class.java)))
        finish()
    }

    companion object {
        /** The main process's pid, which this ends and waits out. */
        const val EXTRA_PID = "com.uaybalam.globehop.extra.PID"

        /** The process this runs in, which skips the app's startup (GlobeHopApp). */
        const val PROCESS_SUFFIX = ":restart"
    }
}
