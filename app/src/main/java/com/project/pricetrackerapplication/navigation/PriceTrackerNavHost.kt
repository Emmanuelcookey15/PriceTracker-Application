package com.project.pricetrackerapplication.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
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

            StockDetailsRoute(symbol = symbol)
        }
    }
}

@Composable
private fun StockDetailsRoute(
    symbol: String
) {
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Stock Details",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = symbol,
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}
