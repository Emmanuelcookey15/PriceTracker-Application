package com.project.pricetrackerapplication

import android.app.Application
import androidx.lifecycle.ProcessLifecycleOwner
import com.project.pricetrackerapplication.di.appModules
import com.project.pricetrackerapplication.core.infrastructure.lifecycle.AppShutdownManager
import com.project.pricetrackerapplication.lifecycle.AppLifecycleManager
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.java.KoinJavaComponent.getKoin

class PriceTrackerApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@PriceTrackerApplication)
            modules(appModules)
        }

        ProcessLifecycleOwner.get().lifecycle.addObserver(
            getKoin().get<AppLifecycleManager>()
        )
    }

    override fun onTerminate() {
        getKoin().get<AppShutdownManager>().shutdownAsync()
        super.onTerminate()
    }
}
