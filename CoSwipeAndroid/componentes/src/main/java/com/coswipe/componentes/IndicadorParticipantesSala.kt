package com.coswipe.componentes

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag

/**
 * Texto que muestra cuántos participantes hay en la sala, por ejemplo "Participantes: 4".
 *
 * Empieza en 0. Si recibe un número negativo (un dato erróneo), lo ignora y sigue
 * mostrando el último número válido, gracias a [EstadoParticipantes].
 *
 * Etiqueta de prueba (`testTag`): `indicadorParticipantes`.
 *
 * @param numero Número de participantes actual.
 * @param modifier Modificador para ajustar tamaño, márgenes, etc.
 * @param etiqueta Texto que aparece delante del número.
 */
@Composable
fun IndicadorParticipantesSala(numero: Int = 0, modifier: Modifier = Modifier, etiqueta: String = "Participantes") {
    var anterior by remember { mutableStateOf(EstadoParticipantes()) }
    val actual = anterior.cambiar(numero)
    SideEffect { if (actual != anterior) anterior = actual }
    Text("$etiqueta: ${actual.numero}", modifier.testTag("indicadorParticipantes"), style = MaterialTheme.typography.bodyMedium)
}
