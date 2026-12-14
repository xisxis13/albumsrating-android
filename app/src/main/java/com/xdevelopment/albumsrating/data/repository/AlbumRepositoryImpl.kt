package com.xdevelopment.albumsrating.data.repository

import com.xdevelopment.albumsrating.data.remote.dto.SearchAlbumsRequest
import com.xdevelopment.albumsrating.domain.model.AppError
import com.xdevelopment.albumsrating.domain.model.SearchAlbumsResult
import com.xdevelopment.albumsrating.domain.repository.AlbumRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.functions.functions
import io.ktor.client.call.body
import io.ktor.client.request.setBody
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

class AlbumRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
) : AlbumRepository {

    override suspend fun searchAlbum(query: String, offset: Int): Result<SearchAlbumsResult> =
        try {
            val response = supabaseClient.functions.invoke("search-albums") {
                setBody(
                    SearchAlbumsRequest(
                        q = query.trim(),
                        offset = offset.coerceAtLeast(0),
                    ),
                )
            }

            Result.success(response.body<SearchAlbumsResult>())
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(
                AppError.fromThrowable(
                    exception,
                    fallbackMessage = "La recherche a échoué. Réessayez dans un instant.",
                ),
            )
        }
}
