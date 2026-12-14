package com.xdevelopment.albumsrating.ui.screen.search

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xdevelopment.albumsrating.domain.repository.AlbumRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val albumRepository: AlbumRepository,
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

//    init {
//        fetchAlbumsTest()
//    }

    fun fetchAlbumsTest() {
        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading

            val result = albumRepository.searchAlbum("ziak")

            result.onSuccess { searchAlbumsResult ->
                _uiState.value = SearchUiState.Success(
                    albums = searchAlbumsResult.items,
                    canLoadMore = false,
                    isLoadingMore = false,
                )
            }

            result.onFailure { exception ->
                Log.w(TAG, "Album search failed in UI flow (${exception.javaClass.simpleName})")
                _uiState.value = SearchUiState.Error("Impossible de récupérer les albums correspondant à la recherche.")
            }
        }
    }

    private companion object {
        const val TAG = "SearchViewModel"
    }

}
