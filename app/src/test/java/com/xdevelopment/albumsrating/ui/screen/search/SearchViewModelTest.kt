package com.xdevelopment.albumsrating.ui.screen.search

import com.xdevelopment.albumsrating.domain.model.SearchAlbum
import com.xdevelopment.albumsrating.domain.model.SearchAlbumsResult
import com.xdevelopment.albumsrating.domain.repository.AlbumRepository
import com.xdevelopment.albumsrating.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val albumRepository = mockk<AlbumRepository>()
    private val viewModel = SearchViewModel(albumRepository)

    @Test
    fun `loadMore ajoute la page suivante et utilise le nouvel offset`() = runTest {
        val firstPage = listOf(album("1"), album("2"))
        val secondPage = listOf(album("3"))
        coEvery { albumRepository.searchAlbum("jazz", 0) } returns Result.success(
            SearchAlbumsResult(items = firstPage, total = 3, offset = 0),
        )
        coEvery { albumRepository.searchAlbum("jazz", 2) } returns Result.success(
            SearchAlbumsResult(items = secondPage, total = 3, offset = 2),
        )

        viewModel.onQueryChange("jazz")
        advanceTimeBy(350)
        runCurrent()

        val firstState = viewModel.uiState.value as SearchUiState.Success
        assertEquals(firstPage, firstState.albums)
        assertTrue(firstState.canLoadMore)

        viewModel.loadMore()
        runCurrent()

        val finalState = viewModel.uiState.value as SearchUiState.Success
        assertEquals(firstPage + secondPage, finalState.albums)
        assertFalse(finalState.canLoadMore)
        assertFalse(finalState.isLoadingMore)
        coVerify(exactly = 1) { albumRepository.searchAlbum("jazz", 2) }
    }

    private fun album(id: String) = SearchAlbum(
        spotifyId = id,
        title = "Album $id",
        artists = emptyList(),
        releaseDate = "2024",
        albumType = "album",
        totalTracks = 10,
    )
}
