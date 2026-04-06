package com.project.pricetrackerapplication.navigation

import android.net.Uri

object NavRoutes {
    const val REALTIME_GRAPH = "realtime"
    const val FEED = "feed"
    const val SYMBOL_ARGUMENT = "symbol"
    const val DETAILS = "symbol/{$SYMBOL_ARGUMENT}"
    const val SYMBOL_DEEP_LINK = "stocks://symbol/{$SYMBOL_ARGUMENT}"

    fun details(symbol: String): String = "symbol/${Uri.encode(symbol)}"
}
