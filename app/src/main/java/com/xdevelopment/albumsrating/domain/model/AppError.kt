package com.xdevelopment.albumsrating.domain.model

import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import java.io.IOException

sealed class AppError(
    override val message: String,
    override val cause: Throwable? = null,
) : Exception(message, cause) {

    data class NotFound(
        override val message: String = "Ressource introuvable.",
        override val cause: Throwable? = null,
    ) : AppError(message, cause)

    data class Auth(
        override val message: String = "Votre session a expiré. Veuillez vous reconnecter.",
        override val cause: Throwable? = null,
    ) : AppError(message, cause)

    data class Forbidden(
        override val message: String = "Vous n'avez pas les droits pour cette action.",
        override val cause: Throwable? = null,
    ) : AppError(message, cause)

    data class Network(
        override val message: String = "Impossible de contacter le serveur. Vérifiez votre connexion internet.",
        override val cause: Throwable? = null,
    ) : AppError(message, cause)

    data class Database(
        override val message: String = "Erreur lors de l'accès aux données.",
        override val cause: Throwable? = null,
    ) : AppError(message, cause)

    data class Unknown(
        override val message: String = "Une erreur inattendue est survenue.",
        override val cause: Throwable? = null,
    ) : AppError(message, cause)

    companion object {
        fun fromThrowable(
            throwable: Throwable,
            fallbackMessage: String = "Une erreur inattendue est survenue.",
        ): AppError = when (throwable) {
            is AppError -> throwable
            is HttpRequestException, is IOException -> Network(cause = throwable)
            is RestException -> when (throwable.statusCode) {
                401 -> Auth(cause = throwable)
                403 -> Forbidden(cause = throwable)
                404 -> NotFound(message = fallbackMessage, cause = throwable)
                else -> Unknown(message = fallbackMessage, cause = throwable)
            }
            else -> Unknown(message = fallbackMessage, cause = throwable)
        }
    }
}