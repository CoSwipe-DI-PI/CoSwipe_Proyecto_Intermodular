package com.coswipe.componentes

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType

/**
 * Campo de texto para introducir el código PIN de 6 caracteres de una sala.
 *
 * Mientras el usuario escribe o pega un texto, el campo lo **normaliza** con
 * [ReglasPin.normalizar]: pasa a mayúsculas, elimina los caracteres no permitidos
 * y lo limita a 6. Si el código está empezado pero no completo, muestra el campo
 * en rojo con el mensaje [errorIncompleto].
 *
 * Por defecto solo admite números. Con [caracteres] se puede usar otro alfabeto,
 * por ejemplo el de los códigos de sala de CoSwipe (letras y números sin I, O, 0 ni 1).
 *
 * Es un componente **controlado**: recibe el texto en [valor] y avisa de los cambios con [onCambio].
 *
 * Etiqueta de prueba (`testTag`): `campoPin`.
 *
 * @param valor Código escrito hasta el momento.
 * @param onCambio Se llama con el código ya normalizado, solo si cambia respecto a [valor].
 * @param modifier Modificador para ajustar tamaño, márgenes, etc.
 * @param habilitado `false` para desactivar el campo.
 * @param caracteres Caracteres permitidos. Por defecto, [ReglasPin.NUMERICO].
 * @param etiqueta Texto de la etiqueta del campo.
 * @param ejemplo Texto de ejemplo que aparece cuando el campo está vacío.
 * @param errorIncompleto Mensaje que se muestra si el código tiene entre 1 y 5 caracteres.
 * @param onPinCompleto Se llama con el código cuando llega a 6 caracteres válidos.
 * Útil, por ejemplo, para unirse a la sala automáticamente.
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
