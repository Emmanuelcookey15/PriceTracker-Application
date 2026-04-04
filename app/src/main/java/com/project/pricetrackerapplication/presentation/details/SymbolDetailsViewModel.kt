package com.project.pricetrackerapplication.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.pricetrackerapplication.domain.usecase.ObserveSymbolDetailsUseCase
import com.project.pricetrackerapplication.navigation.NavRoutes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class SymbolDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val observeSymbolDetailsUseCase: ObserveSymbolDetailsUseCase,
    private val uiStateMapper: SymbolDetailsUiStateMapper
) : ViewModel() {

    private val symbol: String = savedStateHandle.get<String>(NavRoutes.SYMBOL_ARGUMENT).orEmpty()

    val uiState: StateFlow<SymbolDetailsUiState> = observeSymbolDetailsUseCase(symbol)
        .map { symbolDetailsData ->
            uiStateMapper.map(
                symbol = symbolDetailsData.symbol,
                quote = symbolDetailsData.quote,
                connectionStatus = symbolDetailsData.connectionStatus,
                isFeedRunning = symbolDetailsData.isFeedRunning,
                lastError = symbolDetailsData.lastError,
                hasReceivedData = symbolDetailsData.hasReceivedData,
                hasAttemptedConnection = symbolDetailsData.hasAttemptedConnection
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = observeSymbolDetailsUseCase.initial(symbol).let { symbolDetailsData ->
                uiStateMapper.map(
                    symbol = symbolDetailsData.symbol,
                    quote = symbolDetailsData.quote,
                    connectionStatus = symbolDetailsData.connectionStatus,
                    isFeedRunning = symbolDetailsData.isFeedRunning,
                    lastError = symbolDetailsData.lastError,
                    hasReceivedData = symbolDetailsData.hasReceivedData,
                    hasAttemptedConnection = symbolDetailsData.hasAttemptedConnection
                )
            }
        )
}
