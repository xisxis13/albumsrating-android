package com.xdevelopment.albumsrating.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class AppErrorTest {

    @Test
    fun `fromThrowable maps IOException to Network error with default message`() {
        val result = AppError.fromThrowable(IOException("Connection reset"))

        assertTrue(result is AppError.Network)
        assertEquals("Erreur réseau. Vérifie ta connexion internet.", result.message)
    }

    @Test
    fun `fromThrowable maps IOException subclasses to Network error`() {
        val timeoutResult = AppError.fromThrowable(SocketTimeoutException("timeout"))
        val unknownHostResult = AppError.fromThrowable(UnknownHostException("supabase.co"))

        assertTrue(timeoutResult is AppError.Network)
        assertTrue(unknownHostResult is AppError.Network)
    }

    @Test
    fun `fromThrowable maps generic exception with message to Unknown error preserving message`() {
        val result = AppError.fromThrowable(IllegalStateException("Échec interne"))

        assertTrue(result is AppError.Unknown)
        assertEquals("Échec interne", result.message)
    }

    @Test
    fun `fromThrowable maps exception with null message to Unknown error with fallback message`() {
        val result = AppError.fromThrowable(RuntimeException())

        assertTrue(result is AppError.Unknown)
        assertEquals("Une erreur inattendue est survenue.", result.message)
    }

    @Test
    fun `fromThrowable returns the same instance when throwable is already an AppError`() {
        val original = AppError.Auth("Session expirée")

        val result = AppError.fromThrowable(original)

        assertSame(original, result)
    }

    @Test
    fun `default messages match expected French copy`() {
        assertEquals("Erreur réseau. Vérifie ta connexion internet.", AppError.Network().message)
        assertEquals("Erreur d'authentification. Merci de te reconnecter.", AppError.Auth().message)
        assertEquals("Erreur lors de l'accès aux données.", AppError.Database().message)
        assertEquals("Une erreur inattendue est survenue.", AppError.Unknown().message)
    }

    @Test
    fun `custom messages override defaults`() {
        val dbError = AppError.Database("Table introuvable")
        assertEquals("Table introuvable", dbError.message)
    }
}