package com.xdevelopment.albumsrating.domain.model

data class AuthUser(
    val id: String,
    val email: String?,
    val displayName: String?,
    val avatarUrl: String?,
)