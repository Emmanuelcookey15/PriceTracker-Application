package com.project.pricetrackerapplication

import android.app.Application
import com.project.pricetrackerapplication.di.appModule
import com.project.pricetrackerapplication.di.networkModule
import com.project.pricetrackerapplication.di.presentationModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class PriceTrackerApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@PriceTrackerApplication)
            modules(
                appModule,
                networkModule,
                presentationModule
            )
        }
    }
}
