package com.coswipe.app.ui.screens

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.coswipe.app.domain.Vote
import com.coswipe.app.domain.Phase
import com.coswipe.app.ui.categoryLabel
import com.coswipe.app.ui.components.Badge
import com.coswipe.app.ui.components.CatalogCredits
import com.coswipe.app.ui.components.ContentCard
import com.coswipe.app.ui.components.Page
import com.coswipe.app.ui.components.ScrollBody
import com.coswipe.app.ui.tr
import com.coswipe.app.viewmodel.UiState

/**
 * Pantalla de votación: muestra una tarjeta cada vez para que el usuario vote.
 *
 * Se puede votar de dos formas:
 * - Deslizando la tarjeta: a la derecha es "me gusta" y a la izquierda "paso".
 *   El deslizamiento tiene que superar 72 dp para contar como voto.
 * - Con los botones "Pasar" y "Me gusta".
 *
 * Solo se muestra si la sala está en votación y al usuario le quedan tarjetas.
 *
 * @param s Estado actual de la interfaz.
 * @param onVote Se llama con el ID de la tarjeta y el voto emitido.
 * @param onExit Se llama al pulsar "Salir".
 */
@Composable fun VotingScreen(s: UiState, onVote: (String, Vote) -> Unit, onExit: () -> Unit) {
    val room = s.room ?: return
    if (room.phase != Phase.VOTING) return
    val item = room.nextFor(s.uid) ?: return
    Page(tr("Votación", "Voting"), onExit) { padding ->
        ScrollBody(padding) {
            Badge(categoryLabel(room.filters.category).uppercase())
            Text(
                tr("¿Cuál es tu veredicto?", "What’s the verdict?"),
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                tr(
                    "Desliza a la derecha si te gusta, a la izquierda para pasar.",
                    "Swipe right to like, left to pass."
                ), style = MaterialTheme.typography.bodyMedium
            )
            var drag by remember(item.id) { mutableFloatStateOf(0f) }
            val currentVote by rememberUpdatedState(onVote)
            ContentCard(item, Modifier.pointerInput(item.id, s.busy) {
                if (!s.busy) detectHorizontalDragGestures(
                    onDragStart = { drag = 0f },
                    onDragCancel = { drag = 0f },
                    onDragEnd = {
                        val threshold = 72.dp.toPx()
                        if (drag >= threshold) currentVote(item.id, Vote.LIKE)
                        else if (drag <= -threshold) currentVote(item.id, Vote.PASS)
                        drag = 0f
                    }) { change, amount -> change.consume(); drag += amount }
            })
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { onVote(item.id, Vote.PASS) },
                    enabled = !s.busy,
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                ) { Text(tr("×  Pasar", "×  Pass")) }
                Button(
                    onClick = { onVote(item.id, Vote.LIKE) },
                    enabled = !s.busy,
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                ) { Text(tr("♡  Me gusta", "♡  Like")) }
            }
            CatalogCredits()
        }
    }
}