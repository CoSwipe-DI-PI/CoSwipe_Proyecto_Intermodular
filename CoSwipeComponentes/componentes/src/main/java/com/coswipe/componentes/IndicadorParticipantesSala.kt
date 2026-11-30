package com.coswipe.componentes

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

/** Muestra solo el total de participantes, inicialmente cero. Ignora números negativos. */
@Composable
fun IndicadorParticipantesSala(numero: Int = 0, modifier: Modifier = Modifier, etiqueta: String = "Participantes") {
    var anterior by remember { mutableStateOf(EstadoParticipantes()) }
    val actual = anterior.cambiar(numero)
    SideEffect { if (actual != anterior) anterior = actual }
    Text("$etiqueta: ${actual.numero}", modifier.testTag("indicadorParticipantes"), style = MaterialTheme.typography.bodyMedium)
}
