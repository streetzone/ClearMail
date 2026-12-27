package com.sudipdas.clearmail

import android.app.Application
import com.sudipdas.clearmail.domain.worker.NotificationHelper

class ClearMailApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.ensureChannels(this)
    }
}
