package com.project.pricetrackerapplication.presentation.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.project.pricetrackerapplication.domain.usecase.ObserveSymbolUseCase
import com.project.pricetrackerapplication.navigation.NavRoutes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class SymbolDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val observeSymbolUseCase: ObserveSymbolUseCase,
    private val contentStateMapper: SymbolDetailsContentStateMapper
) : ViewModel() {

    private val symbol: String = savedStateHandle.get<String>(NavRoutes.SYMBOL_ARGUMENT).orEmpty()

    val contentState: StateFlow<SymbolDetailsContentState> = observeSymbolUseCase(symbol)
        .map { quote ->
            contentStateMapper.map(
                symbol = symbol,
                quote = quote
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = contentStateMapper.initial(symbol)
        )
}
