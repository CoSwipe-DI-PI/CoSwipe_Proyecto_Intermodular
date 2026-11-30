package com.coswipe.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.coswipe.app.domain.*
import com.coswipe.app.viewmodel.UiState
import com.coswipe.componentes.BarraDinero
import com.coswipe.componentes.BarraJugador
import com.coswipe.componentes.Presupuesto
import com.coswipe.componentes.Jugadores

@Composable fun SetupScreen(s: UiState, onCategory: (Category) -> Unit, onGenre: (String) -> Unit, onPlatform: (String) -> Unit, onJugadores: (Int) -> Unit, onPresupuesto: (Int, Int) -> Unit, onSave: () -> Unit, onStart: () -> Unit, onExit: () -> Unit) {
    val room = s.room ?: return
    Page(tr("Configurar sala", "Room setup"), onExit) { padding -> ScrollBody(padding) {
        Badge(tr("SALA ABIERTA", "ROOM OPEN"))
        Text(tr("Elige el plan", "Set the vibe"), style = MaterialTheme.typography.headlineLarge)
        RoomCode(room.code, s.online, room.members.size)
        Text(tr("1 · ¿Qué vamos a elegir?", "1 · What are we choosing?"), style = MaterialTheme.typography.titleLarge)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Category.entries.forEach { category ->
                FilterChip(selected = category == s.filters.category, onClick = { onCategory(category) }, label = { Text(categoryLabel(category)) }, enabled = !s.busy, modifier = Modifier.fillMaxWidth())
            }
        }
        Text(if (s.filters.category == Category.GAME) tr("2 · ¿Dónde jugáis?", "2 · Where do you play?") else tr("2 · ¿Dónde lo veis?", "2 · Where do you watch?"), style = MaterialTheme.typography.titleLarge)
        Text(tr("Selecciona una o varias plataformas, o ninguna para no filtrar.", "Select one or more platforms, or none to skip this filter."))
        FilterChips(Options.platforms(s.filters.category), s.filters.platforms, onPlatform, !s.busy)
        Text(tr("3 · Géneros", "3 · Genres"), style = MaterialTheme.typography.titleLarge)
        Text(tr("Sin selección se incluyen todos los géneros.", "Leave empty to include all genres."))
        FilterChips(Options.genres(s.filters.category), s.filters.genres, onGenre, !s.busy)
        if (s.filters.category == Category.GAME) {
            HorizontalDivider()
            Text(tr("4 · ¿Cuántos jugadores habrá?", "4 · How many players will there be?"), style = MaterialTheme.typography.titleLarge)
            Text(tr("Número de personas que quieren jugar.", "Number of people who want to play."))
            BarraJugador(valor = Jugadores(s.filters.jugadores), onCambio = { onJugadores(it.numero) }, habilitado = !s.busy,
                singular = tr("jugador", "player"), plural = tr("jugadores", "players"))
            HorizontalDivider()
            Text(tr("5 · ¿Cuánto queréis gastar?", "5 · How much are you willing to spend?"), style = MaterialTheme.typography.titleLarge)
            BarraDinero(valor = Presupuesto(s.filters.presupuestoMinimo, s.filters.presupuestoMaximo),
                onCambio = { onPresupuesto(it.minimo, it.maximo) }, habilitado = !s.busy,
                etiquetaMinimo = tr("Mínimo", "Min"), etiquetaMaximo = tr("Máximo", "Max"))
            Text(tr("Estas preferencias se guardan en la sala, pero todavía no se aplican a la búsqueda.",
                "These preferences are saved in the room, but do not filter the search yet."), style = MaterialTheme.typography.bodySmall)
        }
        OutlinedButton(onClick = onSave, enabled = !s.busy, modifier = Modifier.fillMaxWidth()) { Text(tr("Guardar configuración", "Save settings")) }
        Button(onClick = onStart, enabled = !s.busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(tr("Empezar a votar", "Start swiping")) }
    } }
}
