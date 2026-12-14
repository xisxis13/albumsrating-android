package com.xdevelopment.albumsrating.data.remote.dto

import com.xdevelopment.albumsrating.domain.model.Artist
import com.xdevelopment.albumsrating.domain.model.SearchAlbum
import com.xdevelopment.albumsrating.domain.model.SearchAlbumsResult
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchAlbumsSerializationTest {

    @Test
    fun `web search response decodes into the matching models`() {
        val response = Json.decodeFromString<SearchAlbumsResult>(
            """
            {
              "items": [{
                "spotifyId": "album-id",
                "title": "Album title",
                "coverUrl": null,
                "artists": [{"spotifyId": "artist-id", "name": "Artist name"}],
                "releaseDate": "2024-01-01",
                "albumType": "album",
                "totalTracks": 12
              }],
              "total": 45,
              "offset": 10
            }
            """.trimIndent(),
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
            response,
        )
    }
}
