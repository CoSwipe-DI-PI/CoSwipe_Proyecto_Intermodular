package com.coswipe.componentes

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

/**
 * Indicador del estado de conexión de la sala: un punto verde con "Conectado"
 * o un punto rojo con "Desconectado".
 *
 * No comprueba la conexión por sí mismo: solo muestra el valor que recibe en
 * [conectado]. Quien lo usa es el responsable de saber si hay conexión.
 *
 * Etiqueta de prueba (`testTag`): `panelEstadoSala`.
 *
 * @param conectado `true` si la sala está conectada.
 * @param modifier Modificador para ajustar tamaño, márgenes, etc.
 * @param textoConectado Texto que se muestra cuando hay conexión.
 * @param textoDesconectado Texto que se muestra cuando no hay conexión.
 */
@Composable
fun PanelEstadoSala(conectado: Boolean = false, modifier: Modifier = Modifier,
    textoConectado: String = "Conectado", textoDesconectado: String = "Desconectado") {
    val estado = EstadoConexion().cambiar(conectado)
    val color = if (estado.conectado) Color(0xFF22C55E) else MaterialTheme.colorScheme.error
    Row(modifier.testTag("panelEstadoSala"), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("●", color = color)
        Text(if (estado.conectado) textoConectado else textoDesconectado, color = color, style = MaterialTheme.typography.labelLarge)
    }
}
