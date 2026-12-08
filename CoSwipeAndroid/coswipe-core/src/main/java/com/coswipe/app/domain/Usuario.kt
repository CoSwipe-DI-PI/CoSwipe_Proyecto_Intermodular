package com.coswipe.app.domain

/**
 * Usuario registrado de CoSwipe. El registro es opcional:
 * un invitado puede crear salas y unirse sin cuenta.
 */
data class Usuario(val uid: String, val nick: String)

/** Errores de autenticación que la interfaz sabe mostrar (sin depender de Firebase). */
enum class AuthError { NICK_INVALIDO, PASSWORD_DEBIL, NICK_EN_USO, CREDENCIALES, SIN_CONEXION, SIN_FIREBASE, DESCONOCIDO }

/** Excepción que lleva un [AuthError] desde el repositorio hasta el ViewModel. */
class AuthException(val error: AuthError) : Exception(error.name)

/**
 * Contrato de autenticación: dice QUÉ se puede hacer, no CÓMO.
 * La implementación con Firebase está en app (FirebaseAuthRepository).
 */
interface AuthRepository {
    suspend fun registrar(nick: String, password: String): Usuario
    suspend fun iniciarSesion(nick: String, password: String): Usuario
    suspend fun usuarioActual(): Usuario?
    fun cerrarSesion()
}

/** Reglas de negocio del registro. Kotlin puro: se prueban con JUnit. */
object ValidadorUsuario {
    private val NICK = Regex("^[A-Za-z0-9_]{3,20}$")

    /** Nick de 3 a 20 caracteres: letras sin tilde, números o guion bajo. */
    fun nickValido(nick: String): Boolean = NICK.matches(nick.trim())

    /** Contraseña de 8 a 64 caracteres con al menos una letra y un número. */
    fun passwordValida(p: String): Boolean =
        p.length in 8..64 && p.any { it.isLetter() } && p.any { it.isDigit() }

    /** "  Pepe_99 " → "pepe_99", para comparar sin distinguir mayúsculas. */
    fun normalizar(nick: String): String = nick.trim().lowercase()
}