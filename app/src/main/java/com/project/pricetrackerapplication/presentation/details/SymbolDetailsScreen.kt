package com.project.pricetrackerapplication.presentation.details

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.project.pricetrackerapplication.domain.model.ConnectionStatus
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.presentation.common.PriceWithDirection
import com.project.pricetrackerapplication.presentation.session.RealtimeSessionViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SymbolDetailsRoute(
    viewModelStoreOwner: ViewModelStoreOwner,
    viewModelKey: String,
    realtimeSessionViewModelStoreOwner: ViewModelStoreOwner,
    viewModel: SymbolDetailsViewModel = koinViewModel(
        viewModelStoreOwner = viewModelStoreOwner,
        key = viewModelKey
    ),
    sessionViewModel: RealtimeSessionViewModel = koinViewModel(
        viewModelStoreOwner = realtimeSessionViewModelStoreOwner
    )
) {
    val contentState by viewModel.contentState.collectAsStateWithLifecycle()
    val sessionState by sessionViewModel.state.collectAsStateWithLifecycle()
    val uiStateMapper = remember { SymbolDetailsUiStateMapper() }
    val uiState = remember(contentState, sessionState, uiStateMapper) {
        uiStateMapper.map(
            symbol = contentState.symbol,
            quote = contentState.quote,
            connectionStatus = sessionState.connectionStatus,
            isFeedRunning = sessionState.isFeedRunning,
            lastError = sessionState.lastError,
            hasReceivedData = sessionState.hasReceivedData,
            hasAttemptedConnection = sessionState.hasAttemptedConnection
        )
    }

    SymbolDetailsScreen(
        uiState = uiState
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
        when (uiState) {
            is SymbolDetailsUiState.Loading -> SymbolDetailsStatus(
                symbol = uiState.symbol,
                message = "Waiting for live details for ${uiState.symbol}…",
                modifier = Modifier.padding(innerPadding)
            )

            is SymbolDetailsUiState.Empty -> SymbolDetailsStatus(
                symbol = uiState.symbol,
                message = uiState.message,
                modifier = Modifier.padding(innerPadding)
            )

            is SymbolDetailsUiState.Disconnected -> SymbolDetailsStatus(
                symbol = uiState.symbol,
                message = uiState.message,
                modifier = Modifier.padding(innerPadding)
            )

            is SymbolDetailsUiState.Error -> SymbolDetailsStatus(
                symbol = uiState.symbol,
                message = uiState.error.message,
                modifier = Modifier.padding(innerPadding)
            )

            is SymbolDetailsUiState.Reconnecting -> SymbolDetailsContent(
                symbol = uiState.symbol,
                connectionStatus = uiState.connectionStatus,
                currentPrice = uiState.currentPrice,
                priceDirection = uiState.priceDirection,
                description = uiState.description,
                statusMessage = uiState.error?.message ?: "Reconnecting to the live feed…",
                modifier = Modifier.padding(innerPadding)
            )

            is SymbolDetailsUiState.Content -> SymbolDetailsContent(
                symbol = uiState.symbol,
                connectionStatus = uiState.connectionStatus,
                currentPrice = uiState.currentPrice,
                priceDirection = uiState.priceDirection,
                description = uiState.description,
                statusMessage = uiState.error?.message,
                modifier = Modifier.padding(innerPadding)
            )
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

@Composable
private fun SymbolDetailsContent(
    symbol: String,
    connectionStatus: ConnectionStatus,
    currentPrice: String,
    priceDirection: PriceDirection,
    description: String,
    statusMessage: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = symbol,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Status: ${detailsConnectionLabel(connectionStatus)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (statusMessage != null) {
            Text(
                text = statusMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Current Price",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    PriceWithDirection(
                        currentPrice = currentPrice,
                        direction = priceDirection,
                        priceTextStyle = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        arrowTextStyle = MaterialTheme.typography.headlineSmall
                    )
                }
                DetailMetric(
                    label = "Description",
                    value = description
                )
            }
        }
    }
}

@Composable
private fun SymbolDetailsStatus(
    symbol: String,
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (symbol.isNotBlank()) {
            Text(
                text = symbol,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}

private fun detailsConnectionLabel(connectionStatus: ConnectionStatus): String = when (connectionStatus) {
    ConnectionStatus.Idle -> "Idle"
    ConnectionStatus.Connecting -> "Connecting"
    ConnectionStatus.Connected -> "Connected"
    ConnectionStatus.Disconnected -> "Disconnected"
    ConnectionStatus.Reconnecting -> "Reconnecting"
}
