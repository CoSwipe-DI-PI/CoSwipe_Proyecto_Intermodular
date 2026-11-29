package com.coswipe.componentes

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

/** Estado de conexión, sin consultar el servidor. El consumidor proporciona [conectado]. */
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
