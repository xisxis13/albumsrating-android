package com.xdevelopment.albumsrating.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Artist(
    val id: String? = null,
    val spotifyId: String,
    val name: String,
)

interface AlbumBase {
    val spotifyId: String
    val title: String
    val coverUrl: String?
    val artists: List<Artist>
}

@Serializable
data class SearchAlbum(
    override val spotifyId: String,
    override val title: String,
    override val coverUrl: String? = null,
    override val artists: List<Artist>,
    val releaseDate: String,
    val albumType: String,
    val totalTracks: Int,
) : AlbumBase

@Serializable
data class SearchAlbumsResult(
    val items: List<SearchAlbum>,
    val total: Int,
    val offset: Int,
)