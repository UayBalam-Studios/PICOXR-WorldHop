package com.uaybalam.globehop.platform

import android.app.Application
import android.content.res.Configuration
import com.pico.spatial.ui.foundation.dsl.launch
import com.uaybalam.globehop.log.GhLog

class GlobeHopApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        // A restart's helper process (D59) only opens the launch window again: none of the app starts there.
        if (getProcessName().endsWith(RestartActivity.PROCESS_SUFFIX)) return
        GhLog.evt("app_started")
        container = AppContainer(this)
        container.debugHooks.install(container)
        container.start()
        launch(::mainApp)
    }

    /** A new headset language or region while World Hop runs restarts it in that language (D59). */
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (this::container.isInitialized) container.restart.onConfigurationChanged(newConfig)
    }
}
