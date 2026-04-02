package com.project.pricetrackerapplication

import android.app.Application
import com.project.pricetrackerapplication.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class PriceTrackerApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@PriceTrackerApplication)
            modules(appModules)
        }
    }
}
