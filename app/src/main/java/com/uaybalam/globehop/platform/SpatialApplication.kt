package com.uaybalam.globehop.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.uaybalam.globehop.log.GhLog
import com.uaybalam.globehop.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        GhLog.evt("app_started")
        launch(::mainApp)
    }
}
