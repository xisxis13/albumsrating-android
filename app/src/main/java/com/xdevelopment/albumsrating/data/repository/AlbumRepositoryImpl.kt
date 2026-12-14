package com.xdevelopment.albumsrating.data.repository

import android.util.Log
import com.xdevelopment.albumsrating.data.remote.dto.SearchAlbumsRequest
import com.xdevelopment.albumsrating.domain.model.AppError
import com.xdevelopment.albumsrating.domain.model.SearchAlbumsResult
import com.xdevelopment.albumsrating.domain.repository.AlbumRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.decode
import io.github.jan.supabase.functions.functions
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

class AlbumRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
) : AlbumRepository {

    override suspend fun searchAlbum(query: String, offset: Int?): Result<SearchAlbumsResult> =
        try {
            val functions = supabaseClient.functions
            val response = functions.invoke(
                function = "search-albums",
                body = SearchAlbumsRequest(
                    q = query.trim(),
                    offset = offset?.coerceAtLeast(0) ?: 0,
                ),
                headers = Headers.build {
                    append(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                },
            )

            Result.success(
                functions.serializer.decode<SearchAlbumsResult>(response.bodyAsText()),
            )
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Log.e(TAG, "Album search request failed", exception)
            Result.failure(
                AppError.fromThrowable(
                    exception,
                    fallbackMessage = "La recherche a rencontré un problème. Merci de tenter à nouveau ultérieurement.",
                ),
            )
        }

    private companion object {
        const val TAG = "AlbumRepository"
    }
}
