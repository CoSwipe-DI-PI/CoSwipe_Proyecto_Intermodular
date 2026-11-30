package com.coswipe.componentes

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import kotlin.math.roundToInt

/** Selección de 1 a 10 jugadores (10+); emite [onCambio] al variar el valor. */
@Composable
fun BarraJugador(
    valor: Jugadores = Jugadores(), onCambio: (Jugadores) -> Unit = {},
    modifier: Modifier = Modifier, habilitado: Boolean = true,
    singular: String = "jugador", plural: String = "jugadores"
) {
    Column(modifier.fillMaxWidth().testTag("barraJugador"), horizontalAlignment = Alignment.CenterHorizontally) {
        Slider(value = valor.numero.toFloat(), onValueChange = {
            val nuevo = valor.cambiar(it.roundToInt())
            if (nuevo != valor) onCambio(nuevo)
        }, valueRange = 1f..10f, steps = 8, enabled = habilitado, modifier = Modifier.fillMaxWidth().testTag("rangoJugadores"))
        Text("${valor.etiqueta()} ${if (valor.numero == 1) singular else plural}", color = MaterialTheme.colorScheme.primary, modifier = Modifier.testTag("numeroJugadores"))
    }
}
