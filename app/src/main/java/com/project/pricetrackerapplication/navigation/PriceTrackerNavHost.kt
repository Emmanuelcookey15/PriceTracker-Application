package com.project.pricetrackerapplication.navigation

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavType
import androidx.navigation.NavHostController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navigation
import androidx.navigation.compose.rememberNavController
import com.project.pricetrackerapplication.presentation.details.SymbolDetailsRoute
import com.project.pricetrackerapplication.presentation.feed.FeedRoute
import com.project.pricetrackerapplication.presentation.session.RealtimeSessionLifecycleEffect
import com.project.pricetrackerapplication.presentation.session.RealtimeSessionViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PriceTrackerNavHost(
    deepLinkIntent: Intent? = null,
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val currentBackStackEntry = navController.currentBackStackEntryAsState().value
    val isInRealtimeGraph = currentBackStackEntry?.destination
        ?.hierarchy
        ?.any { destination -> destination.route == NavRoutes.REALTIME_GRAPH } == true

    LaunchedEffect(navController, deepLinkIntent) {
        deepLinkIntent?.let(navController::handleDeepLink)
    }

    if (isInRealtimeGraph) {
        val realtimeBackStackEntry = remember(currentBackStackEntry) {
            navController.getBackStackEntry(NavRoutes.REALTIME_GRAPH)
        }
        val sessionViewModel: RealtimeSessionViewModel = koinViewModel(
            viewModelStoreOwner = realtimeBackStackEntry
        )

        RealtimeSessionLifecycleEffect(sessionViewModel = sessionViewModel)
    }

    NavHost(
        navController = navController,
        startDestination = NavRoutes.REALTIME_GRAPH,
        modifier = modifier
    ) {
        navigation(
            route = NavRoutes.REALTIME_GRAPH,
            startDestination = NavRoutes.FEED
        ) {
            composable(route = NavRoutes.FEED) { backStackEntry ->
                val realtimeBackStackEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(NavRoutes.REALTIME_GRAPH)
                }

                FeedRoute(
                    onStockClick = { symbol ->
                        navController.navigate(NavRoutes.details(symbol))
                    },
                    realtimeSessionViewModelStoreOwner = realtimeBackStackEntry
                )
            }

            composable(
                route = NavRoutes.DETAILS,
                arguments = listOf(
                    navArgument(NavRoutes.SYMBOL_ARGUMENT) {
                        type = NavType.StringType
                    }
                ),
                deepLinks = listOf(
                    navDeepLink {
                        uriPattern = NavRoutes.SYMBOL_DEEP_LINK
                    }
                )
            ) { backStackEntry ->
                val symbol = backStackEntry.arguments
                    ?.getString(NavRoutes.SYMBOL_ARGUMENT)
                    .orEmpty()
                val realtimeBackStackEntry = remember(backStackEntry) {
                    navController.getBackStackEntry(NavRoutes.REALTIME_GRAPH)
                }

                SymbolDetailsRoute(
                    viewModelStoreOwner = backStackEntry,
                    viewModelKey = "symbol-details:$symbol",
                    realtimeSessionViewModelStoreOwner = realtimeBackStackEntry
                )
            }
        }
    }
}
