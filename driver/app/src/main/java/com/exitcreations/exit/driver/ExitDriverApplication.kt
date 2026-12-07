package com.exitcreations.exit.driver

import android.app.Application
import com.exitcreations.exit.core.model.Role
import com.exitcreations.exit.core.push.NotificationChannels
import dagger.hilt.android.HiltAndroidApp
import org.maplibre.android.MapLibre
import timber.log.Timber

@HiltAndroidApp
class ExitDriverApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        MapLibre.getInstance(this)
        
        val isDebuggable = (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
        if (isDebuggable) {
            Timber.plant(Timber.DebugTree())
        }
        NotificationChannels.createAll(this, Role.DRIVER)
    }
}
