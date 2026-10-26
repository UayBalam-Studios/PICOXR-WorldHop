package com.uaybalam.globehop.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.uaybalam.globehop.log.GhLog

class GlobeHopApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        GhLog.evt("app_started")
        container = AppContainer(this)
        container.debugHooks.install(container)
        container.start()
        launch(::mainApp)
    }
}
