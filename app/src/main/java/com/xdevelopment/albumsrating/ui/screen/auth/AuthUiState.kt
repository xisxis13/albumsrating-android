package com.xdevelopment.albumsrating.ui.screen.auth

import com.xdevelopment.albumsrating.domain.model.AppError
import com.xdevelopment.albumsrating.domain.model.UserSession

sealed interface AuthUiState {
    data object Loading : AuthUiState

    data class Authenticated(
        val session: UserSession,
    ) : AuthUiState

    data class Unauthenticated(
        val error: AppError? = null,
        val isSigningIn: Boolean = false,
    ) : AuthUiState
}