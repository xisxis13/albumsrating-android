package com.xdevelopment.albumsrating.domain.repository

import com.xdevelopment.albumsrating.domain.model.SearchAlbumsResult

interface AlbumRepository {

    suspend fun searchAlbum(query: String, offset: Int? = 0): Result<SearchAlbumsResult>

}