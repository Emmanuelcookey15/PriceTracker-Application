package com.project.pricetrackerapplication.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.pricetrackerapplication.data.local.StockDescriptionProvider
import com.project.pricetrackerapplication.domain.repository.StockRepository
import com.project.pricetrackerapplication.navigation.NavRoutes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class SymbolDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    repository: StockRepository
) : ViewModel() {

    private val symbol: String = savedStateHandle.get<String>(NavRoutes.SYMBOL_ARGUMENT).orEmpty()

    val uiState: StateFlow<SymbolDetailsUiState> = repository.observeSymbol(symbol)
        .map { quote ->
            if (quote == null) {
                SymbolDetailsUiState(
                    symbol = symbol,
                    currentPrice = "--",
                    description = StockDescriptionProvider.getDescription(symbol)
                )
            } else {
                SymbolDetailsUiState(
                    symbol = quote.symbol.ticker,
                    currentPrice = "$${quote.currentPrice}",
                    priceDirection = quote.direction,
                    description = quote.description
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SymbolDetailsUiState(
                symbol = symbol,
                description = StockDescriptionProvider.getDescription(symbol)
            )
        )
}
