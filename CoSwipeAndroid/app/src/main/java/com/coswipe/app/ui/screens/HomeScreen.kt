package com.coswipe.app.ui.screens

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.coswipe.app.domain.RoomLogic
import com.coswipe.app.ui.components.Badge
import com.coswipe.app.ui.components.Page
import com.coswipe.app.ui.components.ScrollBody
import com.coswipe.app.ui.tr
import com.coswipe.app.viewmodel.UiState

/**
 * Pantalla de inicio: el usuario escribe su alias y crea una sala o se une a una existente.
 *
 * @param s Estado actual de la interfaz.
 * @param onPin Se llama al escribir en el campo del código de sala.
 * @param onAlias Se llama al escribir en el campo del alias.
 * @param onJoin Se llama al pulsar "Unirse a la sala".
 * @param onCreate Se llama al pulsar "Crear sala".
 * @param onCuenta Se llama al pulsar "Crear cuenta o iniciar sesión".
 */
@Composable
fun HomeScreen(
    s: UiState,
    onPin: (String) -> Unit,
    onAlias: (String) -> Unit,
    onJoin: () -> Unit,
    onCreate: () -> Unit,
    onCuenta: () -> Unit
) {
    Page("CoSwipe") { padding ->
        ScrollBody(padding) {

            // Etiqueta superior
            Badge(tr("DECIDID JUNTOS", "DECIDE TOGETHER"))

            // Título
            Text(
                text = tr("Deja de buscar.\nEmpieza a decidir.", "Stop scrolling.\nStart deciding."),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold
            )

            // Descripción
            Text(
                text = tr(
                    "Crea una sala, invita a tu grupo y elegid juntos una película, serie o videojuego.",
                    "Create a room, invite your group and choose a movie, TV show or game together."
                ),
                style = MaterialTheme.typography.bodyLarge
            )

            // Campo Alias
            OutlinedTextField(
                value = s.alias,
                onValueChange = onAlias,
                label = { Text(tr("Alias (opcional)", "Nickname (optional)")) },
                singleLine = true,
                enabled = !s.busy,
                modifier = Modifier.fillMaxWidth()
            )

            // Subtítulo "Únete a una sala"
            Text(
                text = tr("Únete a una sala", "Join a room"),
                style = MaterialTheme.typography.headlineSmall
            )

            // Campo Código de sala
            OutlinedTextField(
                value = s.pin,
                onValueChange = onPin,
                label = { Text(tr("Código de 6 caracteres", "6-character code")) },
                singleLine = true,
                enabled = !s.busy,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Ascii,
                    capitalization = KeyboardCapitalization.Characters
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Botón Unirse (solo activo si el código es válido)
            Button(
                onClick = onJoin,
                enabled = RoomLogic.validPin(s.pin) && !s.busy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(tr("Unirse a la sala", "Join room"))
            }

            // Aviso si no hay modo online
            if (!s.online) {
                Text(
                    text = tr(
                        "Las salas solo funcionan en este dispositivo por ahora.",
                        "Rooms currently work on this device only."
                    ),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Línea separadora
            HorizontalDivider()

            // Botón Crear sala
            OutlinedButton(
                onClick = onCreate,
                enabled = !s.busy,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(tr("+ Crear sala", "+ Create room"))
            }

            // Texto informativo
            Text(
                text = tr(
                    "Sin cuenta personal · Código de invitación",
                    "No account required · Invitation code"
                ),
                style = MaterialTheme.typography.bodySmall
            )

            // NUEVO: botón opcional para crear cuenta o iniciar sesión
            TextButton(
                onClick = onCuenta,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(tr("Crear cuenta o iniciar sesión (opcional)", "Create account or sign in (optional)"))
            }
        }
    }
}