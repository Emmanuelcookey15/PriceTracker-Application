package com.project.pricetrackerapplication.data.realtime

interface RealtimeFeedPublisher {
    suspend fun publish()

    fun reset()
}
