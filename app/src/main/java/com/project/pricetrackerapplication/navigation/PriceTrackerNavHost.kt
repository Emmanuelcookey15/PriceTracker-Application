package com.project.pricetrackerapplication.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.project.pricetrackerapplication.presentation.tracker.TrackerRoute

@Composable
fun PriceTrackerNavHost(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = PriceTrackerDestinations.TRACKER_ROUTE,
        modifier = modifier
    ) {
        composable(route = PriceTrackerDestinations.TRACKER_ROUTE) {
            TrackerRoute()
        }
    }
}
