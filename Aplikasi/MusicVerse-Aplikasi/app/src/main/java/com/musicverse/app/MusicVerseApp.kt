package com.musicverse.app

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class MusicVerseApp : Application() {
    override fun onCreate() {
        super.onCreate()
    }
}
