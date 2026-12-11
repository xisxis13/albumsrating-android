package com.xdevelopment.albumsrating.domain.repository

import android.content.Context
import com.xdevelopment.albumsrating.domain.model.UserSession
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val sessionFlow: Flow<UserSession?>
    suspend fun signInWithGoogle(activityContext: Context): Result<UserSession>
    suspend fun signOut(): Result<Unit>
}