package com.coswipe.componentes

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

/**
 * Selecciona un intervalo de euros de 0 a 100 en pasos de 5; 100 indica 100+.
 * [valor] es el estado controlado por el consumidor. [onCambio] recibe el nuevo rango
 * únicamente cuando cambia. Las etiquetas separadas evitan solapamientos.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraDinero(
    valor: Presupuesto = Presupuesto(),
    onCambio: (Presupuesto) -> Unit = {},
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    etiquetaMinimo: String = "Mínimo",
    etiquetaMaximo: String = "Máximo"
) {
    Column(modifier.fillMaxWidth().testTag("barraDinero")) {
        RangeSlider(
            value = valor.minimo.toFloat()..valor.maximo.toFloat(),
            onValueChange = { rango ->
                val nuevo = Presupuesto.desdeArrastre(rango.start, rango.endInclusive)
                if (nuevo != valor) onCambio(nuevo)
            },
            valueRange = 0f..100f, steps = 19, enabled = habilitado,
            modifier = Modifier.fillMaxWidth().testTag("rangoDinero")
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("$etiquetaMinimo: ${Presupuesto.etiqueta(valor.minimo)}", color = MaterialTheme.colorScheme.primary, modifier = Modifier.testTag("dineroMinimo"))
            Spacer(Modifier.width(8.dp))
            Text("$etiquetaMaximo: ${Presupuesto.etiqueta(valor.maximo)}", color = MaterialTheme.colorScheme.primary, modifier = Modifier.testTag("dineroMaximo"))
        }
    }
}
