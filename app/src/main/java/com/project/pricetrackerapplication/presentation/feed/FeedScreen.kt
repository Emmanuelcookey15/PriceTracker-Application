package com.project.pricetrackerapplication.presentation.feed

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.presentation.common.ConnectionStatusIndicator
import com.project.pricetrackerapplication.presentation.common.PriceWithDirection
import com.project.pricetrackerapplication.presentation.session.RealtimeSessionViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FeedRoute(
    onStockClick: (String) -> Unit,
    realtimeSessionViewModelStoreOwner: ViewModelStoreOwner,
    viewModel: FeedViewModel = koinViewModel(),
    sessionViewModel: RealtimeSessionViewModel = koinViewModel(
        viewModelStoreOwner = realtimeSessionViewModelStoreOwner
    )
) {
    val contentState by viewModel.contentState.collectAsStateWithLifecycle()
    val sessionState by sessionViewModel.state.collectAsStateWithLifecycle()
    val uiStateMapper = remember { FeedUiStateMapper() }
    val uiState = remember(contentState, sessionState, uiStateMapper) {
        uiStateMapper.map(
            connectionStatus = sessionState.connectionStatus,
            isFeedRunning = sessionState.isFeedRunning,
            lastError = sessionState.lastError,
            hasReceivedData = sessionState.hasReceivedData,
            hasAttemptedConnection = sessionState.hasAttemptedConnection,
            quotes = contentState.quotes
        )
    }

    FeedScreen(
        uiState = uiState,
        onToggleFeed = sessionViewModel::toggleFeed,
        onStockClick = onStockClick
    )
}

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
        when (uiState) {
            is FeedUiState.Loading -> FeedStatusBody(
                message = "Waiting for the first live stock update…",
                modifier = Modifier.padding(innerPadding)
            )

            is FeedUiState.Empty -> FeedStatusBody(
                message = uiState.message,
                modifier = Modifier.padding(innerPadding)
            )

            is FeedUiState.Disconnected -> FeedStatusBody(
                message = uiState.message,
                modifier = Modifier.padding(innerPadding)
            )

            is FeedUiState.Error -> FeedStatusBody(
                message = uiState.error.message,
                modifier = Modifier.padding(innerPadding)
            )

            is FeedUiState.Reconnecting -> FeedContent(
                quotes = uiState.quotes,
                statusMessage = uiState.error?.message ?: uiState.message,
                onStockClick = onStockClick,
                modifier = Modifier.padding(innerPadding)
            )

            is FeedUiState.Content -> FeedContent(
                quotes = uiState.quotes,
                statusMessage = uiState.error?.message,
                onStockClick = onStockClick,
                modifier = Modifier.padding(innerPadding)
            )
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
            ConnectionStatusIndicator(connectionStatus = connectionStatus)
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
    quote: FeedQuoteUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor by animateColorAsState(
        targetValue = flashBackgroundColor(quote.flashDirection),
        animationSpec = tween(durationMillis = 350),
        label = "stock_row_flash"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onClick),
        color = containerColor,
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
                    text = quote.symbol,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PriceWithDirection(
                    currentPrice = quote.currentPrice,
                    direction = quote.direction,
                    priceTextStyle = MaterialTheme.typography.titleMedium,
                    arrowTextStyle = MaterialTheme.typography.titleLarge
                )
            }
        }
    }
}

@Composable
private fun FeedContent(
    quotes: List<FeedQuoteUiModel>,
    statusMessage: String?,
    onStockClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (statusMessage != null) {
            Text(
                text = statusMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = quotes,
                key = { quote -> quote.symbol }
            ) { quote ->
                StockRow(
                    quote = quote,
                    onClick = { onStockClick(quote.symbol) }
                )
            }
        }
    }
}

@Composable
private fun FeedStatusBody(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(24.dp)
        )
    }
}

@Composable
private fun flashBackgroundColor(direction: PriceDirection?) = when (direction) {
    PriceDirection.UP -> FlashUpColor
    PriceDirection.DOWN -> FlashDownColor
    null,
    PriceDirection.UNCHANGED -> MaterialTheme.colorScheme.surface
}

private val FlashUpColor = Color(0x332E7D32)
private val FlashDownColor = Color(0x33C62828)
