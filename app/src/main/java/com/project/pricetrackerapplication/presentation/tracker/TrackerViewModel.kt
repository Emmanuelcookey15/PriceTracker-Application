package com.project.pricetrackerapplication.presentation.tracker

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.pricetrackerapplication.domain.model.PriceDirection
import com.project.pricetrackerapplication.domain.repository.StockRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class TrackerViewModel(
    private val repository: StockRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val initialSymbol = savedStateHandle[SYMBOL_KEY] ?: TrackerUiState.DEFAULT_SYMBOL

    private val _uiState = MutableStateFlow(
        TrackerUiState(symbol = initialSymbol)
    )
    val uiState: StateFlow<TrackerUiState> = _uiState.asStateFlow()
    private var observeTickerJob: Job? = null

    init {
        observeTicker(initialSymbol)
    }

    fun updateSymbol(symbol: String) {
        savedStateHandle[SYMBOL_KEY] = symbol
        _uiState.value = _uiState.value.copy(symbol = symbol)
        observeTicker(symbol)
    }

    private fun observeTicker(symbol: String) {
        observeTickerJob?.cancel()
        observeTickerJob = viewModelScope.launch {
            repository.observeSymbol(symbol).collectLatest { stockPrice ->
                if (stockPrice == null) {
                    _uiState.value = _uiState.value.copy(
                        symbol = symbol,
                        priceText = "--",
                        changeText = "No quote available"
                    )
                    return@collectLatest
                }

                _uiState.value = _uiState.value.copy(
                    symbol = stockPrice.symbol.ticker,
                    priceText = "$${stockPrice.currentPrice}",
                    changeText = when (stockPrice.direction) {
                        PriceDirection.UP -> "Up from ${stockPrice.previousPrice}"
                        PriceDirection.DOWN -> "Down from ${stockPrice.previousPrice}"
                        PriceDirection.UNCHANGED -> "Unchanged"
                    }
                )
            }
        }
    }

    companion object {
        private const val SYMBOL_KEY = "symbol"
    }
}
