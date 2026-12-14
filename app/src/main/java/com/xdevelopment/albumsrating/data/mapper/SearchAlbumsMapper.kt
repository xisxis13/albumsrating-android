package com.xdevelopment.albumsrating.data.mapper

import com.xdevelopment.albumsrating.data.remote.dto.SearchAlbumArtistDto
import com.xdevelopment.albumsrating.data.remote.dto.SearchAlbumDto
import com.xdevelopment.albumsrating.data.remote.dto.SearchAlbumsResponseDto
import com.xdevelopment.albumsrating.domain.model.Artist
import com.xdevelopment.albumsrating.domain.model.SearchAlbum
import com.xdevelopment.albumsrating.domain.model.SearchAlbumsResult

fun SearchAlbumsResponseDto.toDomain(): SearchAlbumsResult =
    SearchAlbumsResult(
        items = items.map(SearchAlbumDto::toDomain),
        total = total,
        offset = offset,
    )

private fun SearchAlbumDto.toDomain(): SearchAlbum =
    SearchAlbum(
        spotifyId = spotifyId,
        title = title,
        coverUrl = coverUrl,
        artists = artists.map(SearchAlbumArtistDto::toDomain),
        releaseDate = releaseDate,
        albumType = albumType,
        totalTracks = totalTracks,
    )

private fun SearchAlbumArtistDto.toDomain(): Artist =
    Artist(
        spotifyId = spotifyId,
        name = name,
    )
