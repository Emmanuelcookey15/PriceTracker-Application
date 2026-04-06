package com.project.pricetrackerapplication

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.setValue
import com.project.pricetrackerapplication.navigation.PriceTrackerNavHost
import com.project.pricetrackerapplication.ui.theme.PriceTrackerApplicationTheme

class MainActivity : ComponentActivity() {
    private var deepLinkIntent: Intent? by mutableStateOf(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        deepLinkIntent = intent

        setContent {
            PriceTrackerApp(deepLinkIntent = deepLinkIntent)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        deepLinkIntent = intent
    }
}

@Composable
private fun PriceTrackerApp(deepLinkIntent: Intent? = null) {
    PriceTrackerApplicationTheme {
        PriceTrackerNavHost(deepLinkIntent = deepLinkIntent)
    }
}

@Preview(showBackground = true)
@Composable
private fun PriceTrackerAppPreview() {
    PriceTrackerApp()
}
