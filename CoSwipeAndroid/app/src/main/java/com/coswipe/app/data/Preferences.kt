package com.coswipe.app.data

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.coswipe.app.domain.Language
import kotlinx.coroutines.flow.map

private val Context.settings by preferencesDataStore(name = "coswipe_settings")
class Preferences(private val context: Context) {
    private val key = stringPreferencesKey("language")
    val language = context.settings.data.map { if (it[key] == "EN") Language.EN else Language.ES }
    suspend fun setLanguage(value: Language) { context.settings.edit { it[key] = value.name } }
}
