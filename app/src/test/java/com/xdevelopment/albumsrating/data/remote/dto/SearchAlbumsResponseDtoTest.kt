package com.xdevelopment.albumsrating.data.remote.dto

import com.xdevelopment.albumsrating.data.mapper.toDomain
import com.xdevelopment.albumsrating.domain.model.Artist
import com.xdevelopment.albumsrating.domain.model.SearchAlbum
import com.xdevelopment.albumsrating.domain.model.SearchAlbumsResult
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchAlbumsResponseDtoTest {

    @Test
    fun `response DTO shape maps search results to domain models`() {
        val response = SearchAlbumsResponseDto(
            items = listOf(
                SearchAlbumDto(
                    spotifyId = "album-id",
                    title = "Album title",
                    coverUrl = null,
                    artists = listOf(
                        SearchAlbumArtistDto(
                            spotifyId = "artist-id",
                            name = "Artist name",
                        ),
                    ),
                    releaseDate = "2024-01-01",
                    albumType = "album",
                    totalTracks = 12,
                ),
            ),
            total = 45,
            offset = 10,
        )

        assertEquals(
            SearchAlbumsResult(
                items = listOf(
                    SearchAlbum(
                        spotifyId = "album-id",
                        title = "Album title",
                        coverUrl = null,
                        artists = listOf(Artist(spotifyId = "artist-id", name = "Artist name")),
                        releaseDate = "2024-01-01",
                        albumType = "album",
                        totalTracks = 12,
                    ),
                ),
                total = 45,
                offset = 10,
            ),
            response.toDomain(),
        )
    }
}
