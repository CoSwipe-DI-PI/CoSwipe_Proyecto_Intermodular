package com.coswipe.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.coswipe.app.viewmodel.UiState

@Composable fun LoadingScreen() {
    Page("CoSwipe") { padding -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.padding(24.dp)) {
            CircularProgressIndicator()
            Text(tr("Preparando la sala", "Getting the room ready"), style = MaterialTheme.typography.headlineSmall)
            Text(tr("Estamos preparando el contenido.", "We’re getting the content ready."), textAlign = TextAlign.Center)
        }
    } }
}
@Composable fun LobbyScreen(s: UiState, onExit: () -> Unit) {
    val room = s.room ?: return
    Page(tr("Sala de espera", "Waiting room"), onExit) { padding -> ScrollBody(padding) {
        RoomCode(room.code, s.online, room.members.size)
        Participants(room)
        Text(tr("Categoría: ", "Category: ") + categoryLabel(room.filters.category))
        Text(tr("Plataformas: ", "Platforms: ") + (if (room.filters.platforms.isEmpty()) tr("Sin filtro", "No filter") else room.filters.platforms.joinToString()))
        Text(tr("Esperando al anfitrión", "Waiting for the host"), style = MaterialTheme.typography.headlineMedium)
        Text(tr("La votación empezará automáticamente cuando el anfitrión termine de configurar la sala.", "Voting starts automatically when the host finishes setting up the room."))
    } }
}
@Composable fun WaitingScreen(s: UiState, onFinish: () -> Unit, onExit: () -> Unit) {
    val room = s.room ?: return
    Page(tr("Votos enviados", "Votes sent"), onExit) { padding -> ScrollBody(padding) {
        Text(tr("Esperando una coincidencia", "Waiting for a match"), style = MaterialTheme.typography.headlineMedium)
        Text(tr("Los demás participantes siguen votando.", "The other participants are still voting."))
        if (s.online && s.isHost && room.allFinished) Button(onClick = onFinish, enabled = !s.busy, modifier = Modifier.fillMaxWidth()) { Text(tr("Finalizar", "Finish")) }
    } }
}
@Composable fun MoreContentScreen(s: UiState, onRetry: () -> Unit, onExit: () -> Unit) {
    Page(tr("Más propuestas", "More suggestions"), onExit) { padding -> ScrollBody(padding) {
        Text(tr("Cargar más tarjetas", "Load more cards"), style = MaterialTheme.typography.headlineMedium)
        Text(tr("Si no hay conexión o no se encuentran propuestas, vuelve a intentarlo o sal de la sala.", "If the connection fails or no suggestions are found, try again or leave the room."))
        Button(onClick = onRetry, enabled = !s.busy, modifier = Modifier.fillMaxWidth()) { Text(tr("Reintentar", "Retry")) }
    } }
}
@Composable fun ClosedScreen(onHome: () -> Unit) {
    Page(tr("Sala cerrada", "Room closed")) { padding -> ScrollBody(padding) {
        Text(tr("La sesión ha finalizado", "The session has ended"), style = MaterialTheme.typography.headlineMedium)
        Text(tr("El anfitrión ha eliminado la sala.", "The host has deleted the room."))
        Button(onClick = onHome, modifier = Modifier.fillMaxWidth()) { Text(tr("Volver al inicio", "Back to home")) }
    } }
}
