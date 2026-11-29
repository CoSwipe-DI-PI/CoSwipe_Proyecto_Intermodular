package com.coswipe.componentes

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

/**
 * Barra doble para elegir un rango de presupuesto en euros, de 0 a 100 en pasos de 5.
 *
 * Se usa al configurar una sala de videojuegos para filtrar por precio. El valor 100
 * significa "100 € o más" y se muestra como "100+ €". Debajo de la barra se muestran
 * el mínimo y el máximo elegidos, en dos etiquetas separadas para que no se solapen.
 *
 * Es un componente **controlado**: no guarda el valor, sino que lo recibe en [valor]
 * y avisa de los cambios con [onCambio]. Quien lo usa debe guardar el nuevo valor.
 *
 * Etiquetas de prueba (`testTag`): `barraDinero`, `rangoDinero`, `dineroMinimo` y `dineroMaximo`.
 *
 * @param valor Rango seleccionado. Por defecto, de 20 € a 80 €.
 * @param onCambio Se llama con el nuevo [Presupuesto] al mover la barra, solo si cambia
 * respecto a [valor]. Los valores se redondean al múltiplo de 5 más cercano.
 * @param modifier Modificador para ajustar tamaño, márgenes, etc.
 * @param habilitado `false` para desactivar la barra.
 * @param etiquetaMinimo Texto delante del valor mínimo (por ejemplo, "Mínimo" o "Min").
 * @param etiquetaMaximo Texto delante del valor máximo (por ejemplo, "Máximo" o "Max").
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
