package com.xdevelopment.albumsrating.ui.screen.search

import com.xdevelopment.albumsrating.domain.model.SearchAlbum

sealed interface SearchUiState {
    data object Idle : SearchUiState

    data object Loading : SearchUiState

    data class Success(
        val albums: List<SearchAlbum>,
        val canLoadMore: Boolean = false,
        val isLoadingMore: Boolean = false,
        val loadMoreError: String? = null,
    ) : SearchUiState

    data class Empty(
        val query: String,
    ) : SearchUiState

    data class Error(
        val message: String,
    ) : SearchUiState
}