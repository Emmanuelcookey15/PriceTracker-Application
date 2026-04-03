package com.project.pricetrackerapplication.core.infrastructure.lifecycle

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class AppShutdownManager(
    private val appScope: CoroutineScope,
    private val shutdownables: List<AppShutdownable>
) {
    fun shutdownAsync() {
        appScope.launch {
            shutdownables.forEach { shutdownable ->
                shutdownable.shutdown()
            }
        }
    }
}
