package com.project.pricetrackerapplication.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.project.pricetrackerapplication.presentation.details.SymbolDetailsRoute
import com.project.pricetrackerapplication.presentation.feed.FeedScreen
import com.project.pricetrackerapplication.presentation.feed.previewFeedUiState

@Composable
fun PriceTrackerNavHost(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = NavRoutes.FEED,
        modifier = modifier
    ) {
        composable(route = NavRoutes.FEED) {
            FeedScreen(
                uiState = previewFeedUiState(),
                onToggleFeed = {},
                onStockClick = { symbol ->
                    navController.navigate(NavRoutes.details(symbol))
                }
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

            SymbolDetailsRoute(symbol = symbol)
        }
    }
}
