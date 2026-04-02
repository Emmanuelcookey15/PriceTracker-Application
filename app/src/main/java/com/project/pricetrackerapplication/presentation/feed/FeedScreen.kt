package com.project.pricetrackerapplication.presentation.feed

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.project.pricetrackerapplication.data.local.StockDescriptionProvider
import com.project.pricetrackerapplication.data.local.StockSeedDataProvider
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.domain.model.StockQuote
import com.project.pricetrackerapplication.domain.model.StockSymbol
import java.math.BigDecimal

@Composable
fun FeedScreen(
    uiState: FeedUiState,
    onToggleFeed: () -> Unit,
    onStockClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            FeedTopBar(
                connectionStatus = uiState.connectionStatus,
                isFeedRunning = uiState.isFeedRunning,
                onToggleFeed = onToggleFeed
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = uiState.quotes,
                key = { quote -> quote.symbol.ticker }
            ) { quote ->
                StockRow(
                    quote = quote,
                    onClick = { onStockClick(quote.symbol.ticker) }
                )
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun FeedTopBar(
    connectionStatus: ConnectionStatus,
    isFeedRunning: Boolean,
    onToggleFeed: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = "Status: ${connectionStatus.name.lowercase().replaceFirstChar(Char::titlecase)}",
                style = MaterialTheme.typography.titleMedium
            )
        },
        actions = {
            Button(
                onClick = onToggleFeed,
                modifier = Modifier.padding(end = 16.dp)
            ) {
                Text(if (isFeedRunning) "Stop" else "Start")
            }
        }
    )
}

@Composable
fun StockRow(
    quote: StockQuote,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onClick),
        tonalElevation = 2.dp,
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = quote.symbol.ticker,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = quote.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = quote.currentPrice.toPlainString(),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = directionArrow(quote.direction),
                    style = MaterialTheme.typography.titleLarge,
                    color = directionColor(quote.direction)
                )
            }
        }
    }
}

@Composable
private fun directionColor(direction: PriceDirection) = when (direction) {
    PriceDirection.UP -> MaterialTheme.colorScheme.primary
    PriceDirection.DOWN -> MaterialTheme.colorScheme.error
    PriceDirection.UNCHANGED -> MaterialTheme.colorScheme.onSurfaceVariant
}

private fun directionArrow(direction: PriceDirection): String = when (direction) {
    PriceDirection.UP -> "↑"
    PriceDirection.DOWN -> "↓"
    PriceDirection.UNCHANGED -> "→"
}

internal fun previewFeedUiState(): FeedUiState = FeedUiState(
    quotes = StockSeedDataProvider.symbols.mapIndexed { index, symbol ->
        val previousPrice = BigDecimal.valueOf(100.0 + index)
        val currentPrice = when {
            index % 3 == 0 -> previousPrice + BigDecimal("1.25")
            index % 3 == 1 -> previousPrice - BigDecimal("0.85")
            else -> previousPrice
        }

        StockQuote(
            symbol = StockSymbol(
                ticker = symbol.ticker,
                description = symbol.description
            ),
            currentPrice = currentPrice,
            previousPrice = previousPrice,
            direction = when {
                currentPrice > previousPrice -> PriceDirection.UP
                currentPrice < previousPrice -> PriceDirection.DOWN
                else -> PriceDirection.UNCHANGED
            },
            description = StockDescriptionProvider.getDescription(symbol.ticker),
            flashDirection = null
        )
    },
    connectionStatus = ConnectionStatus.CONNECTED,
    isFeedRunning = true
)
