package com.pixelantioled

import android.app.Application
import com.google.android.material.color.DynamicColors

class PixelApp : Application() {
    override fun onCreate() {
        super.onCreate()
        DynamicColors.applyToActivitiesIfAvailable(this)
    }
}
