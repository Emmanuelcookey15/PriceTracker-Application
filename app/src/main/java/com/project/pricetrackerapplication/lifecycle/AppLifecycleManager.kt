package com.project.pricetrackerapplication.lifecycle

import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.project.pricetrackerapplication.application.RealtimeSessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class AppLifecycleManager(
    private val appScope: CoroutineScope,
    private val realtimeSessionManager: RealtimeSessionManager
) : DefaultLifecycleObserver {

    override fun onStop(owner: LifecycleOwner) {
        appScope.launch {
            realtimeSessionManager.stopRealtimeSession()
        }
    }
}
