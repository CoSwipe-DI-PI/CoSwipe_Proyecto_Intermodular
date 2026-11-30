package com.coswipe.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.coswipe.app.viewmodel.UiState

@Composable fun ResultsScreen(s: UiState, onDelete: () -> Unit, onExit: () -> Unit) {
    val room = s.room ?: return
    val match = room.match
    Page(tr("Resultado", "Result"), onExit) { padding -> ScrollBody(padding) {
        if (match != null) {
            Badge(tr("ELECCIÓN UNÁNIME", "UNANIMOUS CHOICE"))
            Text(tr("¡Es un match!", "It’s a match!"), style = MaterialTheme.typography.headlineLarge)
            Text(tr("A todos les ha gustado esta propuesta.", "Everyone in the room likes this choice."))
            ContentCard(match)
            CatalogCredits()
        } else {
            Text(tr("No hay match", "No match"), style = MaterialTheme.typography.headlineLarge)
            Text(tr("No habéis coincidido en ninguna propuesta. Prueba con otros filtros.", "No choice received unanimous approval. Try different filters."))
        }
        if (s.isHost && s.online) OutlinedButton(onClick = onDelete, enabled = !s.busy, modifier = Modifier.fillMaxWidth()) { Text(tr("Eliminar sala para todos", "Delete room for everyone")) }
        Button(onClick = onExit, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(tr("Volver al inicio", "Back to home")) }
    } }
}
