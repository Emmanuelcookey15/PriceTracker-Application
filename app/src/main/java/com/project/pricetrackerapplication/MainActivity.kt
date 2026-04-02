package com.project.pricetrackerapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.project.pricetrackerapplication.navigation.PriceTrackerNavHost
import com.project.pricetrackerapplication.ui.theme.PriceTrackerApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            PriceTrackerApp()
        }
    }
}

@Composable
private fun PriceTrackerApp() {
    PriceTrackerApplicationTheme {
        PriceTrackerNavHost()
    }
}

@Preview(showBackground = true)
@Composable
private fun PriceTrackerAppPreview() {
    PriceTrackerApp()
}
