package com.coswipe.componentes

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import kotlin.math.roundToInt

/**
 * Barra para elegir el número de jugadores, de 1 a 10.
 *
 * Se usa al configurar una sala de videojuegos. El valor 10 significa "10 o más"
 * y se muestra como "10+". Debajo de la barra aparece el número elegido con la palabra
 * en singular o plural ("1 jugador", "4 jugadores").
 *
 * Es un componente **controlado**: recibe el valor en [valor] y avisa de los cambios
 * con [onCambio].
 *
 * Etiquetas de prueba (`testTag`): `barraJugador`, `rangoJugadores` y `numeroJugadores`.
 *
 * @param valor Número de jugadores seleccionado. Por defecto, 2.
 * @param onCambio Se llama con el nuevo valor al mover la barra, solo si cambia respecto a [valor].
 * @param modifier Modificador para ajustar tamaño, márgenes, etc.
 * @param habilitado `false` para desactivar la barra.
 * @param singular Palabra que se muestra cuando hay 1 jugador.
 * @param plural Palabra que se muestra cuando hay más de 1 jugador.
 */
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
