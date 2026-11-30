package com.coswipe.componentes

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp

/** Dos botones independientes del negocio. Cada pulsación emite LIKE o DISLIKE. */
@Composable
fun BotonLikeDislike(
    onVoto: (VotoComponente) -> Unit = {}, modifier: Modifier = Modifier,
    habilitado: Boolean = true, textoLike: String = "♡ Me gusta", textoDislike: String = "× Pasar"
) {
    var estado by remember { mutableStateOf(EstadoVoto()) }
    val descripcion = when (estado.voto) {
        VotoComponente.LIKE -> textoLike
        VotoComponente.DISLIKE -> textoDislike
        null -> ""
    }
    Row(modifier.fillMaxWidth().semantics { if (descripcion.isNotEmpty()) stateDescription = descripcion }, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(onClick = { 
            estado = estado.cambiar(VotoComponente.DISLIKE)
            onVoto(VotoComponente.DISLIKE)
         }, enabled = habilitado,
            modifier = Modifier.weight(1f).heightIn(min = 52.dp).testTag("botonDislike"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C), contentColor = Color.White)) { Text(textoDislike) }
        Button(onClick = { 
            estado = estado.cambiar(VotoComponente.LIKE)
            onVoto(VotoComponente.LIKE)
         }, enabled = habilitado,
            modifier = Modifier.weight(1f).heightIn(min = 52.dp).testTag("botonLike"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF15803D), contentColor = Color.White)) { Text(textoLike) }
    }
}
