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
import com.coswipe.app.viewmodel.UiState
import com.coswipe.componentes.BotonLikeDislike
import com.coswipe.componentes.VotoComponente
import com.coswipe.componentes.IndicadorParticipantesSala
import com.coswipe.componentes.PanelEstadoSala

@Composable fun VotingScreen(s: UiState, onVote: (String, Vote) -> Unit, onExit: () -> Unit) {
    val room = s.room ?: return
    if (room.phase != Phase.VOTING) return
    val item = room.nextFor(s.uid) ?: return
    Page(tr("Votación", "Voting"), onExit) { padding -> ScrollBody(padding) {
        Badge(categoryLabel(room.filters.category).uppercase())
        IndicadorParticipantesSala(numero = room.members.size, etiqueta = tr("Participantes", "Participants"))
        PanelEstadoSala(conectado = false, textoDesconectado = if (s.online) tr("Conexión no verificada", "Connection unverified") else tr("Sala local · sin servidor", "Local room · no server"))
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
