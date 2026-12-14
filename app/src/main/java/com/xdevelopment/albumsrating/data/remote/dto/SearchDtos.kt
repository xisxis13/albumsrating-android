package com.xdevelopment.albumsrating.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class SearchAlbumsRequest(
    val q: String,
    val offset: Int = 0,
)
