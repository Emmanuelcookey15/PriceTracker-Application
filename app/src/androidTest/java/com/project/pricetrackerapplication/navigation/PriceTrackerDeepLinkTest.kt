package com.project.pricetrackerapplication.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.project.pricetrackerapplication.ui.theme.PriceTrackerApplicationTheme
import org.junit.Rule
import org.junit.Test

class PriceTrackerDeepLinkTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun deep_link_opens_symbol_details_screen() {
        composeRule.setContent {
            PriceTrackerApplicationTheme {
                val navController = rememberNavController()
                val deepLinkIntent = Intent(Intent.ACTION_VIEW, Uri.parse("stocks://symbol/AAPL"))

                LaunchedEffect(navController) {
                    navController.handleDeepLink(deepLinkIntent)
                }

                NavHost(
                    navController = navController,
                    startDestination = NavRoutes.FEED
                ) {
                    composable(route = NavRoutes.FEED) {
                        Text("Feed")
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
                        Text(
                            backStackEntry.arguments
                                ?.getString(NavRoutes.SYMBOL_ARGUMENT)
                                .orEmpty()
                        )
                    }
                }
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(hasText("AAPL")).fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("AAPL").assertIsDisplayed()
    }
}
