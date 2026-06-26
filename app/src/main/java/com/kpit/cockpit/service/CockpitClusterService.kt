package com.kpit.cockpit.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import timber.log.Timber

class CockpitClusterService : Service() {
    override fun onCreate() {
        super.onCreate()
        Timber.d("CockpitClusterService created")
    }
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onDestroy() {
        Timber.d("CockpitClusterService destroyed")
        super.onDestroy()
    }
}
