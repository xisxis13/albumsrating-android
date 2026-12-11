package com.xdevelopment.albumsrating.domain.model

data class UserSession(
    val user: AuthUser,
    val accessToken: String,
)