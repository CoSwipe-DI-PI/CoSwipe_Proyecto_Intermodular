package com.coswipe.app.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * Punto de acceso centralizado a los servicios de Firebase usados por la app.
 *
 * Agrupa la autenticación y la base de datos Firestore para que el resto de
 * la aplicación no tenga que obtener las instancias por su cuenta.
 *
 * @property auth Instancia de [com.google.firebase.auth.FirebaseAuth] usada para gestionar la sesión del usuario.
 * @property db Instancia de [com.google.firebase.firestore.FirebaseFirestore] usada para leer y escribir datos.
 * @constructor Crea el servicio a partir de instancias ya inicializadas de Auth y Firestore.
 * Normalmente se obtiene mediante [from].
 */
class FirebaseService(val auth: FirebaseAuth, val db: FirebaseFirestore) {
    /**
     * Garantiza que haya un usuario autentificado y devuelve su identificador.
     *
     * Si ya existe una sesión activa, reutiliza el usuario actual. Si no,
     * inicia una sesión anónima en Firebase Authentication.
     *
     * @return El UID del usuario autenticado.
     * @throws IllegalStateException Si no se ha podido iniciar la sesión anónima.
     * @throws Exception Si falla la llamada a Firebase (por ejemplo, sin conexión).
     */
    suspend fun autenticar(): String = auth.currentUser?.uid ?: auth.signInAnonymously().await().user?.uid
        ?: error("No se pudo iniciar la sesión anónima.")
    companion object {
        /**
         * Crea un [FirebaseService] usando la aplicación Firebase por defecto.
         *
         * Busca la instancia `[DEFAULT]` de [com.google.firebase.FirebaseApp] registrada en el contexto.
         * Si Firebase no está inicializado (por ejemplo, porque falta el archivo
         * `google-services.json`), devuelve `null` en lugar de lanzar una excepción.
         *
         * @param context Contexto de Android usado para localizar la app de Firebase.
         * @return Un [FirebaseService] listo para usar, o `null` si Firebase no está disponible.
         */
        fun from(context: Context): FirebaseService? {
            val app = FirebaseApp.getApps(context).firstOrNull { it.name == "[DEFAULT]" } ?: return null
            return FirebaseService(FirebaseAuth.getInstance(app), FirebaseFirestore.getInstance(app))
        }
    }
}