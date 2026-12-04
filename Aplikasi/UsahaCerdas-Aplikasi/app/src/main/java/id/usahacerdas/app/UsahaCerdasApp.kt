package id.usahacerdas.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class UsahaCerdasApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialization code here
    }
}
