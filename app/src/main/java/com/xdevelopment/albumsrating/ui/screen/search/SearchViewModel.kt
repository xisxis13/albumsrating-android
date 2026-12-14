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

    fun fetchAlbums() {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            performSearch(_query.value)
        }
    }

    fun onQueryChange(query: String) {
        _query.value = query
        searchJob?.cancel()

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

        result.onSuccess { searchAlbumsResult ->
            _uiState.value = if (searchAlbumsResult.items.isEmpty()) {
                SearchUiState.Empty(query)
            } else {
                SearchUiState.Success(
                    albums = searchAlbumsResult.items,
                    canLoadMore = false,
                    isLoadingMore = false,
                )
            }
        }

        result.onFailure { exception ->
            Log.w(TAG, "Album search failed in UI flow (${exception.javaClass.simpleName})")
            _uiState.value = SearchUiState.Error("Impossible de récupérer les albums correspondant à la recherche.")
        }
    }

    private companion object {
        const val TAG = "SearchViewModel"
        const val SEARCH_DEBOUNCE_MS = 350L
    }

}
