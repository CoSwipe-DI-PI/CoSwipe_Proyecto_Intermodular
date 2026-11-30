package com.coswipe.app.ui.screens

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.coswipe.app.domain.Vote
import com.coswipe.app.domain.Phase
import com.coswipe.app.viewmodel.UiState
import com.coswipe.componentes.BotonLikeDislike
import com.coswipe.componentes.VotoComponente
import com.coswipe.componentes.IndicadorParticipantesSala
import com.coswipe.componentes.PanelEstadoSala

/**
 * Pantalla de votación: muestra una tarjeta cada vez para que el usuario vote.
 *
 * Se puede votar de dos formas:
 * - Deslizando la tarjeta: a la derecha es "me gusta" y a la izquierda "paso".
 *   El deslizamiento tiene que superar 72 dp para contar como voto.
 * - Con los botones del componente `BotonLikeDislike`. Se vuelven a crear con cada
 *   tarjeta (`key(item.id)`) para que no conserven el voto de la anterior.
 *
 * Muestra el número de participantes (`IndicadorParticipantesSala`) y el estado
 * de la conexión (`PanelEstadoSala`) juntos en la cabecera.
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
    Page(tr("Votación", "Voting"), onExit) { padding -> ScrollBody(padding) {
        Row(
            modifier = Modifier.fillMaxWidth().testTag("cabeceraVotacion"),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IndicadorParticipantesSala(
                numero = room.members.size,
                modifier = Modifier.weight(1f),
                etiqueta = tr("Participantes", "Participants")
            )
            PanelEstadoSala(
                conectado = false,
                modifier = Modifier.weight(1f),
                textoDesconectado = if (s.online) {
                    tr("Conexión no verificada", "Connection unverified")
                } else {
                    tr("Sala local · sin servidor", "Local room · no server")
                }
            )
        }
        Badge(categoryLabel(room.filters.category).uppercase())
        Text(tr("¿Cuál es tu veredicto?", "What’s the verdict?"), style = MaterialTheme.typography.headlineMedium)
        Text(tr("Desliza a la derecha si te gusta, a la izquierda para pasar.", "Swipe right to like, left to pass."), style = MaterialTheme.typography.bodyMedium)
        var drag by remember(item.id) { mutableFloatStateOf(0f) }
        val currentVote by rememberUpdatedState(onVote)
        ContentCard(item, Modifier.pointerInput(item.id, s.busy) {
            if (!s.busy) detectHorizontalDragGestures(onDragStart = { drag = 0f }, onDragCancel = { drag = 0f }, onDragEnd = {
                val threshold = 72.dp.toPx()
                if (drag >= threshold) currentVote(item.id, Vote.LIKE)
                else if (drag <= -threshold) currentVote(item.id, Vote.PASS)
                drag = 0f
            }) { change, amount -> change.consume(); drag += amount }
        })
        key(item.id) { BotonLikeDislike(onVoto = { voto -> onVote(item.id, if (voto == VotoComponente.LIKE) Vote.LIKE else Vote.PASS) },
            habilitado = !s.busy, textoLike = tr("♡ Me gusta", "♡ Like"), textoDislike = tr("× Pasar", "× Pass")) }
        CatalogCredits()
    } }
}
