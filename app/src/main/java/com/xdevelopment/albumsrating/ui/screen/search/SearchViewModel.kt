package com.xdevelopment.albumsrating.ui.screen.search

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xdevelopment.albumsrating.domain.repository.AlbumRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val albumRepository: AlbumRepository,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var activeSearchQuery: String? = null
    private var nextOffset = 0

    fun loadMore() {
        val currentState = _uiState.value as? SearchUiState.Success ?: return
        val currentQuery = _query.value
        if (!currentState.canLoadMore ||
            currentState.isLoadingMore ||
            activeSearchQuery != currentQuery
        ) {
            return
        }

        _uiState.value = currentState.copy(isLoadingMore = true, loadMoreError = null)
        searchJob = viewModelScope.launch {
            val result = albumRepository.searchAlbum(currentQuery, nextOffset)
            if (_query.value != currentQuery) return@launch

            result.onSuccess { searchAlbumsResult ->
                val latestState = _uiState.value as? SearchUiState.Success ?: return@onSuccess
                nextOffset = searchAlbumsResult.offset + searchAlbumsResult.items.size
                _uiState.value = latestState.copy(
                    albums = latestState.albums + searchAlbumsResult.items,
                    canLoadMore = searchAlbumsResult.items.isNotEmpty() &&
                            nextOffset < searchAlbumsResult.total,
                    isLoadingMore = false,
                )
            }

            result.onFailure { exception ->
                Log.w(TAG, "Loading more albums failed (${exception.javaClass.simpleName})")
                val latestState = _uiState.value as? SearchUiState.Success ?: return@onFailure
                _uiState.value = latestState.copy(
                    isLoadingMore = false,
                    loadMoreError = LOAD_MORE_ERROR_MESSAGE,
                )
            }
        }
    }

    fun onQueryChange(query: String) {
        _query.value = query
        searchJob?.cancel()
        activeSearchQuery = null

        if (query.isBlank()) {
            _uiState.value = SearchUiState.Idle
            return
        }

        searchJob = viewModelScope.launch {
            delay(SEARCH_DEBOUNCE_MS.milliseconds)
            performSearch(query)
        }
    }

    private suspend fun performSearch(query: String) {
        _uiState.value = SearchUiState.Loading

        val result = albumRepository.searchAlbum(query)
        if (_query.value != query) return

        result.onSuccess { searchAlbumsResult ->
            if (searchAlbumsResult.items.isEmpty()) {
                _uiState.value = SearchUiState.Empty(query)
                activeSearchQuery = null
            } else {
                nextOffset = searchAlbumsResult.offset + searchAlbumsResult.items.size
                activeSearchQuery = query
                SearchUiState.Success(
                    albums = searchAlbumsResult.items,
                    canLoadMore = nextOffset < searchAlbumsResult.total,
                ).also { _uiState.value = it }
            }
        }

        result.onFailure { exception ->
            Log.w(TAG, "Album search failed in UI flow (${exception.javaClass.simpleName})")
            _uiState.value = SearchUiState.Error("Impossible de récupérer les albums correspondant à la recherche.")
            activeSearchQuery = null
        }
    }

    private companion object {
        const val TAG = "SearchViewModel"
        const val SEARCH_DEBOUNCE_MS = 350L
        const val LOAD_MORE_ERROR_MESSAGE = "Impossible de charger plus d’albums. Réessayez."
    }
}
