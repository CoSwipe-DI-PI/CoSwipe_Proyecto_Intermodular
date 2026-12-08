package com.coswipe.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import com.coswipe.app.domain.Language

/** Almacén de ajustes de la app en el dispositivo (DataStore), guardado como `coswipe_settings`. */
private val Context.settings by preferencesDataStore(name = "coswipe_settings")

/**
 * Guarda y lee las preferencias del usuario en el dispositivo.
 *
 * Usa Jetpack DataStore, así que los ajustes se conservan al cerrar la app.
 * Por ahora solo guarda el idioma de la interfaz.
 *
 * @param context Contexto de Android necesario para acceder al almacén.
 */
class Preferences(private val context: Context) {

    /** Clave con la que se guarda el idioma ("ES" o "EN"). */
    private val key = stringPreferencesKey("language")

    /**
     * Idioma guardado, como un flujo que emite un valor nuevo cada vez que cambia.
     * Si no hay ninguno guardado, devuelve español.
     */
    val language = context.settings.data.map { if (it[key] == "EN") Language.EN else Language.ES }

    /**
     * Guarda el idioma elegido por el usuario.
     *
     * @param value Idioma a guardar.
     */
    suspend fun setLanguage(value: Language) { context.settings.edit { it[key] = value.name } }
}