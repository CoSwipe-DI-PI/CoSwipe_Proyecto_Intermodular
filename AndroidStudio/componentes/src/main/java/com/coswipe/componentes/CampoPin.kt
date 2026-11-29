package com.coswipe.componentes

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType

/** PIN de seis caracteres. Numérico por defecto; [caracteres] permite otros alfabetos.
 * Normaliza también pegado y teclado físico. [onPinCompleto] recibe solo códigos válidos.
 */
@Composable
fun CampoPin(
    valor: String = "", onCambio: (String) -> Unit = {}, modifier: Modifier = Modifier,
    habilitado: Boolean = true, caracteres: String = ReglasPin.NUMERICO,
    etiqueta: String = "Código de 6 dígitos", ejemplo: String = "123456",
    errorIncompleto: String = "Introduce los seis caracteres", onPinCompleto: (String) -> Unit = {}
) {
    val incompleto = ReglasPin.incompleto(valor, caracteres)
    OutlinedTextField(value = valor, onValueChange = { texto ->
        val nuevo = ReglasPin.normalizar(texto, caracteres)
        if (nuevo != valor) {
            onCambio(nuevo)
            val completo = ReglasPin.completo(nuevo, caracteres)
            if (completo.isNotEmpty()) {
                onPinCompleto(completo)
            }
        }
    }, label = { Text(etiqueta) }, placeholder = { Text(ejemplo) },
        singleLine = true, enabled = habilitado, isError = incompleto,
        supportingText = if (incompleto) { { Text(errorIncompleto) } } else null,
        keyboardOptions = KeyboardOptions(keyboardType = if (caracteres == ReglasPin.NUMERICO) KeyboardType.Number else KeyboardType.Ascii, capitalization = KeyboardCapitalization.Characters),
        modifier = modifier.fillMaxWidth().testTag("campoPin"))
}
