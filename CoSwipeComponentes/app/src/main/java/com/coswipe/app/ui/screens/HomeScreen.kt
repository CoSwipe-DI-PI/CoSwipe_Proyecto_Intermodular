package com.coswipe.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.coswipe.app.domain.RoomLogic
import com.coswipe.app.utilidades.GeneradorCodigo
import com.coswipe.componentes.CampoPin
import com.coswipe.app.viewmodel.UiState

/**
 * Pantalla de inicio: el usuario crea una sala o se une a una existente con su código.
 *
 * El código se escribe en el componente `CampoPin`, configurado con el alfabeto de los
 * códigos de sala (sin I, O, 0 ni 1), que lo normaliza mientras se escribe y avisa si
 * está incompleto. El botón "Unirse a la sala" solo se activa cuando el código es válido.
 * Mientras hay una operación en curso, el campo y los botones se desactivan.
 *
 * @param s Estado actual de la interfaz.
 * @param onPin Se llama al escribir en el campo del código de sala.
 * @param onJoin Se llama al pulsar "Unirse a la sala".
 * @param onCreate Se llama al pulsar "Crear sala".
 */
@Composable fun HomeScreen(s: UiState, onPin: (String) -> Unit, onJoin: () -> Unit, onCreate: () -> Unit) {
    Page("CoSwipe") { padding -> ScrollBody(padding) {
        Badge(tr("DECIDID JUNTOS", "DECIDE TOGETHER"))
        Text(tr("Deja de buscar.\nEmpieza a decidir.", "Stop scrolling.\nStart deciding."), style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        Text(tr("Crea una sala, invita a tu grupo y elegid juntos una película, serie o videojuego.", "Create a room, invite your group and choose a movie, TV show or game together."), style = MaterialTheme.typography.bodyLarge)
        Text(tr("Únete a una sala", "Join a room"), style = MaterialTheme.typography.headlineSmall)
        CampoPin(valor = s.pin, onCambio = onPin, habilitado = !s.busy, caracteres = GeneradorCodigo.CARACTERES,
            etiqueta = tr("Código de 6 caracteres", "6-character code"), ejemplo = "AB23CD",
            errorIncompleto = tr("Introduce los seis caracteres", "Enter all six characters"))
        Button(onClick = onJoin, enabled = RoomLogic.validPin(s.pin) && !s.busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(tr("Unirse a la sala", "Join room")) }
        if (!s.online) Text(tr("Las salas solo funcionan en este dispositivo por ahora.", "Rooms currently work on this device only."), style = MaterialTheme.typography.bodySmall)
        HorizontalDivider()
        OutlinedButton(onClick = onCreate, enabled = !s.busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(tr("+ Crear sala", "+ Create room")) }
        Text(tr("Sin cuenta personal · Código de invitación", "No account required · Invitation code"), style = MaterialTheme.typography.bodySmall)
    } }
}
