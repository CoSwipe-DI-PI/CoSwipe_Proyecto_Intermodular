package com.coswipe.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.coswipe.app.domain.RoomLogic
import com.coswipe.app.viewmodel.UiState

/**
 * Pantalla de inicio: el usuario escribe su alias y crea una sala o se une a una existente.
 *
 * El botón "Unirse a la sala" solo se activa cuando el código tiene un formato válido.
 * Mientras hay una operación en curso, los campos y botones se desactivan.
 *
 * @param s Estado actual de la interfaz.
 * @param onPin Se llama al escribir en el campo del código de sala.
 * @param onAlias Se llama al escribir en el campo del alias.
 * @param onJoin Se llama al pulsar "Unirse a la sala".
 * @param onCreate Se llama al pulsar "Crear sala".
 */
@Composable fun HomeScreen(s: UiState, onPin: (String) -> Unit, onAlias: (String) -> Unit, onJoin: () -> Unit, onCreate: () -> Unit) {
    Page("CoSwipe") { padding -> ScrollBody(padding) {
        Badge(tr("DECIDID JUNTOS", "DECIDE TOGETHER"))
        Text(tr("Deja de buscar.\nEmpieza a decidir.", "Stop scrolling.\nStart deciding."), style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        Text(tr("Crea una sala, invita a tu grupo y elegid juntos una película, serie o videojuego.", "Create a room, invite your group and choose a movie, TV show or game together."), style = MaterialTheme.typography.bodyLarge)
        OutlinedTextField(value = s.alias, onValueChange = onAlias, label = { Text(tr("Alias (opcional)", "Nickname (optional)")) }, placeholder = { Text(tr("Invitado", "Guest")) }, singleLine = true, modifier = Modifier.fillMaxWidth(), enabled = !s.busy)
        Text(tr("Únete a una sala", "Join a room"), style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(value = s.pin, onValueChange = onPin, label = { Text(tr("Código de 6 caracteres", "6-character code")) }, placeholder = { Text("AB23CD") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii, capitalization = KeyboardCapitalization.Characters), modifier = Modifier.fillMaxWidth(), enabled = !s.busy)
        Button(onClick = onJoin, enabled = RoomLogic.validPin(s.pin) && !s.busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(tr("Unirse a la sala", "Join room")) }
        if (!s.online) Text(tr("Las salas solo funcionan en este dispositivo por ahora.", "Rooms currently work on this device only."), style = MaterialTheme.typography.bodySmall)
        HorizontalDivider()
        OutlinedButton(onClick = onCreate, enabled = !s.busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text(tr("+ Crear sala", "+ Create room")) }
        Text(tr("Sin cuenta personal · Código de invitación", "No account required · Invitation code"), style = MaterialTheme.typography.bodySmall)
    } }
}