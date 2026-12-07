package com.xdevelopment.albumsrating.domain.model

import java.io.IOException

sealed class AppError(override val message: String) : Exception(message) {
    data class Network(
        override val message: String = "Erreur réseau. Vérifie ta connexion internet."
    ) : AppError(message)

    data class Auth(
        override val message: String = "Erreur d'authentification. Merci de te reconnecter."
    ) : AppError(message)

    data class Database(
        override val message: String = "Erreur lors de l'accès aux données."
    ) : AppError(message)

    data class Unknown(
        override val message: String = "Une erreur inattendue est survenue."
    ) : AppError(message)

    companion object {
        fun fromThrowable(throwable: Throwable): AppError {
            return when (throwable) {
                is AppError -> throwable
                is IOException -> Network()
                else -> Unknown(throwable.message ?: "Une erreur inattendue est survenue.")
            }
        }
    }
}