package com.coswipe.app.data.repository

import com.coswipe.app.data.remote.FirebaseService
import com.coswipe.app.domain.AuthError
import com.coswipe.app.domain.AuthException
import com.coswipe.app.domain.AuthRepository
import com.coswipe.app.domain.Usuario
import com.coswipe.app.domain.ValidadorUsuario
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.tasks.await

/**
 * Registro e inicio de sesión con nick + contraseña usando Firebase.
 * Como Firebase no permite dos cuentas con el mismo email, el nick es único (RN-01).
 */
class FirebaseAuthRepository(service: FirebaseService) : AuthRepository {
    private val auth = service.auth
    private val usuarios = service.db.collection("usuarios")

    /** "Pepe_99" → "pepe_99@coswipe.app" (email interno que el usuario nunca ve). */
    private fun email(nick: String) = "${ValidadorUsuario.normalizar(nick)}@$DOMINIO"

    override suspend fun registrar(nick: String, password: String): Usuario = traducirErrores {
        val limpio = nick.trim()
        val credencial = EmailAuthProvider.getCredential(email(limpio), password)
        val actual = auth.currentUser
        // Si ya era invitado (sesión anónima), "ascendemos" su cuenta: mantiene el mismo UID y su sala
        val user = if (actual != null && actual.isAnonymous) actual.linkWithCredential(credencial).await().user
        else auth.createUserWithEmailAndPassword(email(limpio), password).await().user
        val uid = user?.uid ?: throw AuthException(AuthError.DESCONOCIDO)
        // Perfil público en Firestore (¡sin contraseña!)
        usuarios.document(uid).set(mapOf(
            "nick" to limpio,
            "nickLower" to ValidadorUsuario.normalizar(limpio),
            "creadoEn" to FieldValue.serverTimestamp()
        )).await()
        Usuario(uid, limpio)
    }

    override suspend fun iniciarSesion(nick: String, password: String): Usuario = traducirErrores {
        val user = auth.signInWithEmailAndPassword(email(nick), password).await().user
            ?: throw AuthException(AuthError.CREDENCIALES)
        Usuario(user.uid, leerNick(user.uid) ?: nick.trim())
    }

    override suspend fun usuarioActual(): Usuario? {
        val user = auth.currentUser ?: return null
        if (user.isAnonymous) return null          // invitado = no registrado
        return Usuario(user.uid, leerNick(user.uid) ?: user.email?.substringBefore('@').orEmpty())
    }

    override fun cerrarSesion() = auth.signOut()

    private suspend fun leerNick(uid: String): String? =
        runCatching { usuarios.document(uid).get().await().getString("nick") }.getOrNull()

    /** Convierte las excepciones de Firebase en errores de nuestro dominio. */
    private inline fun <T> traducirErrores(bloque: () -> T): T = try {
        bloque()
    } catch (e: FirebaseAuthUserCollisionException) {
        throw AuthException(AuthError.NICK_EN_USO)
    } catch (e: FirebaseAuthWeakPasswordException) {
        throw AuthException(AuthError.PASSWORD_DEBIL)
    } catch (e: FirebaseAuthInvalidCredentialsException) {
        throw AuthException(AuthError.CREDENCIALES)
    } catch (e: FirebaseAuthInvalidUserException) {
        throw AuthException(AuthError.CREDENCIALES)
    } catch (e: FirebaseNetworkException) {
        throw AuthException(AuthError.SIN_CONEXION)
    }

    private companion object {
        /** Dominio ficticio e interno: Firebase no envía correos aquí. */
        const val DOMINIO = "coswipe.app"
    }
}