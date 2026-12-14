package com.xdevelopment.albumsrating.ui.screen.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xdevelopment.albumsrating.domain.model.AppError
import com.xdevelopment.albumsrating.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val isSigningIn = MutableStateFlow(false)
    private val authError = MutableStateFlow<AppError?>(null)

    val uiState: StateFlow<AuthUiState> = combine(
        authRepository.sessionFlow,
        isSigningIn,
        authError,
    ) { session, signingIn, error ->
        if (session != null) {
            AuthUiState.Authenticated(session = session)
        } else {
            AuthUiState.Unauthenticated(
                error = error,
                isSigningIn = signingIn,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AuthUiState.Loading,
    )

    fun onGoogleSignInClick(activityContext: Context) {
        if (isSigningIn.value) return

        viewModelScope.launch {
            authError.value = null
            isSigningIn.value = true

            authRepository.signInWithGoogle(activityContext)
                .onSuccess {
                    authError.value = null
                }
                .onFailure { throwable ->
                    authError.value = AppError.fromThrowable(throwable)
                }

            isSigningIn.value = false
        }
    }

    fun onSignOutClick() {
        viewModelScope.launch {
            authRepository.signOut()
                .onSuccess {
                    authError.value = null
                }
                .onFailure { throwable ->
                    authError.value = AppError.fromThrowable(throwable)
                }
        }
    }

    fun clearError() {
        authError.value = null
    }

}