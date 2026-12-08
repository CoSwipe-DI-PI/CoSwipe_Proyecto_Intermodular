package com.coswipe.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.coswipe.app.domain.*
import com.coswipe.app.ui.categoryLabel
import com.coswipe.app.ui.components.Badge
import com.coswipe.app.ui.components.FilterChips
import com.coswipe.app.ui.components.Page
import com.coswipe.app.ui.components.Participants
import com.coswipe.app.ui.components.RoomCode
import com.coswipe.app.ui.components.ScrollBody
import com.coswipe.app.ui.tr
import com.coswipe.app.viewmodel.UiState

/**
 * Pantalla de configuración de la sala, solo visible para el anfitrión.
 *
 * Muestra el código de la sala y los participantes, y permite elegir en tres pasos
 * los filtros de las tarjetas: la categoría (películas, series o videojuegos),
 * las plataformas y los géneros. Las opciones de plataformas y géneros cambian
 * según la categoría elegida. Si no se marca ninguna, no se filtra por ese criterio.
 *
 * @param s Estado actual de la interfaz. Si no hay sala, no se muestra nada.
 * @param onCategory Se llama al elegir una categoría.
 * @param onGenre Se llama al marcar o desmarcar un género.
 * @param onPlatform Se llama al marcar o desmarcar una plataforma.
 * @param onSave Se llama al pulsar "Guardar configuración".
 * @param onStart Se llama al pulsar "Empezar a votar": obtiene las tarjetas de TMDB o IGDB e inicia la votación.
 * @param onExit Se llama al pulsar "Salir".
 */
@Composable fun SetupScreen(s: UiState, onCategory: (Category) -> Unit, onGenre: (String) -> Unit, onPlatform: (String) -> Unit, onSave: () -> Unit, onStart: () -> Unit, onExit: () -> Unit) {
    val room = s.room ?: return
    Page(tr("Configurar sala", "Room setup"), onExit) { padding ->
        ScrollBody(padding) {
            Badge(tr("SALA ABIERTA", "ROOM OPEN"))
            Text(
                tr("Elige el plan", "Set the vibe"),
                style = MaterialTheme.typography.headlineLarge
            )
            RoomCode(room.code, s.online, room.members.size)
            Participants(room)
            Text(
                tr("1 · ¿Qué vamos a elegir?", "1 · What are we choosing?"),
                style = MaterialTheme.typography.titleLarge
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Category.entries.forEach { category ->
                    FilterChip(
                        selected = category == s.filters.category,
                        onClick = { onCategory(category) },
                        label = { Text(categoryLabel(category)) },
                        enabled = !s.busy,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Text(
                if (s.filters.category == Category.GAME) tr(
                    "2 · ¿Dónde jugáis?",
                    "2 · Where do you play?"
                ) else tr("2 · ¿Dónde lo veis?", "2 · Where do you watch?"),
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                tr(
                    "Selecciona una o varias plataformas, o ninguna para no filtrar.",
                    "Select one or more platforms, or none to skip this filter."
                )
            )
            FilterChips(
                Options.platforms(s.filters.category),
                s.filters.platforms,
                onPlatform,
                !s.busy
            )
            Text(tr("3 · Géneros", "3 · Genres"), style = MaterialTheme.typography.titleLarge)
            Text(
                tr(
                    "Sin selección se incluyen todos los géneros.",
                    "Leave empty to include all genres."
                )
            )
            FilterChips(Options.genres(s.filters.category), s.filters.genres, onGenre, !s.busy)
            OutlinedButton(
                onClick = onSave,
                enabled = !s.busy,
                modifier = Modifier.fillMaxWidth()
            ) { Text(tr("Guardar configuración", "Save settings")) }
            Button(
                onClick = onStart,
                enabled = !s.busy,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) { Text(tr("Empezar a votar", "Start swiping")) }
        }
    }
}