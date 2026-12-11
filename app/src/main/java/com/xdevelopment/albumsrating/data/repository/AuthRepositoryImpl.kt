package com.xdevelopment.albumsrating.data.repository

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.xdevelopment.albumsrating.BuildConfig
import com.xdevelopment.albumsrating.domain.model.AppError
import com.xdevelopment.albumsrating.domain.model.AuthUser
import com.xdevelopment.albumsrating.domain.model.UserSession
import com.xdevelopment.albumsrating.domain.repository.AuthRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.exceptions.RestException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import java.security.MessageDigest
import java.util.UUID
import javax.inject.Inject
import io.github.jan.supabase.auth.user.UserSession as SupabaseUserSession

class AuthRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient
) : AuthRepository {

    override val sessionFlow: Flow<UserSession?> = supabaseClient.auth.sessionStatus
        .filter { it !is SessionStatus.Initializing }
        .map { status ->
            when (status) {
                is SessionStatus.Authenticated -> status.session.toDomain()
                is SessionStatus.NotAuthenticated -> null
                is SessionStatus.RefreshFailure ->
                    supabaseClient.auth.currentSessionOrNull()?.toDomain()
                SessionStatus.Initializing -> null
            }
        }

    override suspend fun signInWithGoogle(activityContext: Context): Result<UserSession> {
        return try {
            val rawNonce = UUID.randomUUID().toString()
            val hashedNonce = hashNonce(rawNonce)

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(BuildConfig.GOOGLE_WEB_CLIENT_ID)
                .setAutoSelectEnabled(false)
                .setNonce(hashedNonce)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val credentialManager = CredentialManager.create(activityContext)
            val result = credentialManager.getCredential(
                context = activityContext,
                request = request
            )

            val credential = result.credential
            if (credential !is CustomCredential ||
                credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                return Result.failure(AppError.Auth("Type d'identifiant Google non reconnu."))
            }

            val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken

            supabaseClient.auth.signInWith(IDToken) {
                provider = Google
                idToken = googleIdToken
                nonce = rawNonce
            }

            val currentSession = supabaseClient.auth.currentSessionOrNull()?.toDomain()
                ?: return Result.failure(AppError.Auth("Session introuvable après connexion."))

            Result.success(currentSession)
        } catch (_: GetCredentialCancellationException) {
            Result.failure(AppError.Auth("Connexion annulée."))
        } catch (_: NoCredentialException) {
            Result.failure(AppError.Auth("Aucun compte Google disponible sur cet appareil."))
        } catch (e: RestException) {
            Result.failure(AppError.Auth(e.error.ifBlank { "Échec de l'authentification Supabase." }))
        } catch (e: Exception) {
            Result.failure(AppError.fromThrowable(e))
        }
    }

    override suspend fun signOut(): Result<Unit> {
        return try {
            supabaseClient.auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(AppError.fromThrowable(e))
        }
    }

    private fun hashNonce(rawNonce: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(rawNonce.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun SupabaseUserSession.toDomain(): UserSession {
        val metadata = user?.userMetadata
        val displayName = metadata?.get("full_name")?.jsonPrimitive?.contentOrNull
            ?: metadata?.get("name")?.jsonPrimitive?.contentOrNull
        val avatarUrl = metadata?.get("avatar_url")?.jsonPrimitive?.contentOrNull
            ?: metadata?.get("picture")?.jsonPrimitive?.contentOrNull

        return UserSession(
            user = AuthUser(
                id = user?.id.orEmpty(),
                email = user?.email,
                displayName = displayName,
                avatarUrl = avatarUrl
            ),
            accessToken = accessToken
        )
    }
}