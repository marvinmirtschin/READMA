package com.example.manga

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class for Manga Reader.
 * Enables Hilt dependency injection across the app.
 */
@HiltAndroidApp
class MyApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // TODO: Initialize any app-wide components here
        // Examples: Crash reporting, analytics, work manager, etc.
    }
}
