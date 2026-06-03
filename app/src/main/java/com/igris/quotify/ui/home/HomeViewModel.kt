package com.igris.quotify.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.igris.quotify.data.repository.Quote
import com.igris.quotify.data.repository.QuoteRepository
import com.igris.quotify.data.repository.QuoteResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val quote: Quote? = null,
    val isLoading: Boolean = false,
    val isFetching: Boolean = false,
    val cachedCount: Int = 0,
    val isOffline: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: QuoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        initialize()
    }

    private fun initialize() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Always try to fetch fresh quotes from network in background
            val cachedCount = repository.getCachedCount()
            _uiState.update { it.copy(cachedCount = cachedCount, isFetching = true) }

            val fetchResult = repository.fetchAndCacheBatch()
            val isOffline = fetchResult.isFailure

            val newCount = repository.getCachedCount()
            _uiState.update {
                it.copy(
                    isFetching = false,
                    isOffline = isOffline,
                    cachedCount = newCount
                )
            }

            // Show a random quote from whatever we have
            loadRandomQuote()
        }
    }

    fun nextQuote() {
        viewModelScope.launch {
            loadRandomQuote()
        }
    }

    private suspend fun loadRandomQuote() {
        _uiState.update { it.copy(isLoading = true, error = null) }

        when (val result = repository.getRandomQuote()) {
            is QuoteResult.Success -> {
                _uiState.update {
                    it.copy(quote = result.quote, isLoading = false)
                }
            }
            is QuoteResult.Error -> {
                _uiState.update {
                    it.copy(
                        quote = result.fallback,
                        isLoading = false,
                        error = result.message
                    )
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isFetching = true, isOffline = false) }
            val result = repository.fetchAndCacheBatch()
            val newCount = repository.getCachedCount()
            _uiState.update {
                it.copy(
                    isFetching = false,
                    isOffline = result.isFailure,
                    cachedCount = newCount
                )
            }
            loadRandomQuote()
        }
    }
}