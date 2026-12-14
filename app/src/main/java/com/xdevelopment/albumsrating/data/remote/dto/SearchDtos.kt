package com.xdevelopment.albumsrating.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class SearchAlbumsRequest(
    val q: String,
    val offset: Int = 0,
)

@Serializable
data class SearchAlbumsResponseDto(
    val items: List<SearchAlbumDto>,
    val total: Int,
    val offset: Int,
)

@Serializable
data class SearchAlbumDto(
    val spotifyId: String,
    val title: String,
    val coverUrl: String? = null,
    val artists: List<SearchAlbumArtistDto>,
    val releaseDate: String,
    val albumType: String,
    val totalTracks: Int,
)

@Serializable
data class SearchAlbumArtistDto(
    val spotifyId: String,
    val name: String,
)
