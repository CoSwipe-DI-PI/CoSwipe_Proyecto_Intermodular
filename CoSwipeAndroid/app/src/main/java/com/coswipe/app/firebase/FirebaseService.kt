package com.coswipe.app.firebase

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseService(val auth: FirebaseAuth, val db: FirebaseFirestore) {
    suspend fun autenticar(): String = auth.currentUser?.uid ?: auth.signInAnonymously().await().user?.uid
        ?: error("No se pudo iniciar la sesión anónima.")
    companion object {
        fun from(context: Context): FirebaseService? {
            val app = FirebaseApp.getApps(context).firstOrNull { it.name == "[DEFAULT]" } ?: return null
            return FirebaseService(FirebaseAuth.getInstance(app), FirebaseFirestore.getInstance(app))
        }
    }
}
