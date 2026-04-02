package com.project.pricetrackerapplication.presentation.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.project.pricetrackerapplication.data.local.StockDescriptionProvider
import com.project.pricetrackerapplication.domain.model.PriceDirection
import java.math.BigDecimal

@Composable
fun SymbolDetailsRoute(
    symbol: String
) {
    SymbolDetailsScreen(
        uiState = previewSymbolDetailsUiState(symbol = symbol)
    )
}

@Composable
fun SymbolDetailsScreen(
    uiState: SymbolDetailsUiState,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = uiState.symbol,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DetailMetric(
                        label = "Current Price",
                        value = uiState.currentPrice
                    )
                    DetailMetric(
                        label = "Price Direction",
                        value = priceDirectionLabel(uiState.priceDirection)
                    )
                    DetailMetric(
                        label = "Description",
                        value = uiState.description
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailMetric(
    label: String,
    value: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

private fun priceDirectionLabel(direction: PriceDirection): String = when (direction) {
    PriceDirection.UP -> "Up"
    PriceDirection.DOWN -> "Down"
    PriceDirection.UNCHANGED -> "Unchanged"
}

private fun previewSymbolDetailsUiState(symbol: String): SymbolDetailsUiState {
    val normalizedSymbol = symbol.trim().uppercase()
    val currentPrice = BigDecimal.valueOf(normalizedSymbol.length * 37.42)
    val direction = when (normalizedSymbol.length % 3) {
        0 -> PriceDirection.UP
        1 -> PriceDirection.DOWN
        else -> PriceDirection.UNCHANGED
    }

    return SymbolDetailsUiState(
        symbol = normalizedSymbol,
        currentPrice = "$${currentPrice.setScale(2)}",
        priceDirection = direction,
        description = StockDescriptionProvider.getDescription(normalizedSymbol)
    )
}
