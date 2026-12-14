package com.xdevelopment.albumsrating.ui.auth

import android.content.Context
import app.cash.turbine.test
import com.xdevelopment.albumsrating.domain.model.AppError
import com.xdevelopment.albumsrating.domain.model.AuthUser
import com.xdevelopment.albumsrating.domain.model.UserSession
import com.xdevelopment.albumsrating.domain.repository.AuthRepository
import com.xdevelopment.albumsrating.ui.screen.auth.AuthUiState
import com.xdevelopment.albumsrating.ui.screen.auth.AuthViewModel
import com.xdevelopment.albumsrating.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val sessionFlow = MutableSharedFlow<UserSession?>(replay = 1)
    private lateinit var authRepository: AuthRepository
    private lateinit var mockContext: Context
    private lateinit var viewModel: AuthViewModel

    private val fakeSession = UserSession(
        user = AuthUser(
            id = "user-123",
            email = "alexis@example.com",
            displayName = "Alexis",
            avatarUrl = "https://example.com/avatar.jpg",
        ),
        accessToken = "fake-jwt-token",
    )

    @Before
    fun setUp() {
        authRepository = mockk {
            every { this@mockk.sessionFlow } returns this@AuthViewModelTest.sessionFlow
        }
        mockContext = mockk()
        viewModel = AuthViewModel(authRepository = authRepository)
    }

    @Test
    fun `demarre en Loading puis passe a Unauthenticated si aucune session n existe`() = runTest {
        viewModel.uiState.test {
            assertEquals(AuthUiState.Loading, awaitItem())

            sessionFlow.emit(null)

            val state = awaitItem() as AuthUiState.Unauthenticated
            assertNull(state.error)
            assertFalse(state.isSigningIn)
        }
    }

    @Test
    fun `restaure directement Authenticated si une session est deja persistee`() = runTest {
        viewModel.uiState.test {
            assertEquals(AuthUiState.Loading, awaitItem())

            sessionFlow.emit(fakeSession)

            val state = awaitItem() as AuthUiState.Authenticated
            assertEquals(fakeSession, state.session)
        }
    }

    @Test
    fun `connexion Google affiche le chargement puis passe a Authenticated`() = runTest {
        val gate = CompletableDeferred<Unit>()
        coEvery { authRepository.signInWithGoogle(mockContext) } coAnswers {
            gate.await()
            sessionFlow.emit(fakeSession)
            Result.success(fakeSession)
        }

        viewModel.uiState.test {
            assertEquals(AuthUiState.Loading, awaitItem())
            sessionFlow.emit(null)
            assertEquals(AuthUiState.Unauthenticated(), awaitItem())

            viewModel.onGoogleSignInClick(mockContext)

            // Pendant l'appel réseau, le bouton passe en chargement
            val loadingState = awaitItem() as AuthUiState.Unauthenticated
            assertTrue(loadingState.isSigningIn)
            assertNull(loadingState.error)

            // On débloque la réponse Google/Supabase
            gate.complete(Unit)

            val authenticatedState = awaitItem() as AuthUiState.Authenticated
            assertEquals("Alexis", authenticatedState.session.user.displayName)
        }
    }

    @Test
    fun `ignore un second clic pendant qu une connexion est deja en cours`() = runTest {
        val gate = CompletableDeferred<Unit>()
        coEvery { authRepository.signInWithGoogle(mockContext) } coAnswers {
            gate.await()
            sessionFlow.emit(fakeSession)
            Result.success(fakeSession)
        }

        viewModel.uiState.test {
            assertEquals(AuthUiState.Loading, awaitItem())
            sessionFlow.emit(null)
            assertEquals(AuthUiState.Unauthenticated(), awaitItem())

            viewModel.onGoogleSignInClick(mockContext)
            assertTrue((awaitItem() as AuthUiState.Unauthenticated).isSigningIn)

            // Second clic pendant que isSigningIn == true
            viewModel.onGoogleSignInClick(mockContext)

            gate.complete(Unit)
            assertTrue(awaitItem() is AuthUiState.Authenticated)
        }

        coVerify(exactly = 1) { authRepository.signInWithGoogle(mockContext) }
    }

    @Test
    fun `echec de connexion affiche l erreur puis clearError la supprime`() = runTest {
        coEvery { authRepository.signInWithGoogle(mockContext) } returns
                Result.failure(AppError.Auth("Connexion annulée."))

        viewModel.uiState.test {
            assertEquals(AuthUiState.Loading, awaitItem())
            sessionFlow.emit(null)
            assertEquals(AuthUiState.Unauthenticated(), awaitItem())

            viewModel.onGoogleSignInClick(mockContext)

            val errorState = awaitItem() as AuthUiState.Unauthenticated
            assertFalse(errorState.isSigningIn)
            assertEquals("Connexion annulée.", errorState.error?.message)

            viewModel.clearError()

            val clearedState = awaitItem() as AuthUiState.Unauthenticated
            assertNull(clearedState.error)
        }
    }

    @Test
    fun `deconnexion renvoie vers Unauthenticated`() = runTest {
        coEvery { authRepository.signOut() } coAnswers {
            sessionFlow.emit(null)
            Result.success(Unit)
        }

        viewModel.uiState.test {
            assertEquals(AuthUiState.Loading, awaitItem())
            sessionFlow.emit(fakeSession)
            assertTrue(awaitItem() is AuthUiState.Authenticated)

            viewModel.onSignOutClick()

            val loggedOutState = awaitItem() as AuthUiState.Unauthenticated
            assertNull(loggedOutState.error)
            assertFalse(loggedOutState.isSigningIn)
        }
    }
}