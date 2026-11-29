package com.coswipe.app.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.coswipe.app.MainActivity
import org.junit.Rule
import org.junit.Test

/**
 * Prueba de la app completa (ViewModel + navegación + pantallas) en modo local.
 *
 * Comprueba que los eventos del usuario cambian el estado y que la navegación
 * muestra la pantalla que corresponde a cada estado. No usa Internet: crear
 * una sala y salir de ella no llama a TMDB ni a IGDB.
 *
 * Requiere que la app esté en español (es el idioma por defecto).
 */
@OptIn(ExperimentalTestApi::class)
class NavegacionTest {

    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun crearSala_llevaAConfiguracion_ySalir_vuelveAlInicio() {
        // Estado inicial: pantalla de inicio.
        compose.onNodeWithText("Unirse a la sala").performScrollTo()

        // Evento: crear sala → estado LOBBY con el usuario como anfitrión → pantalla de configuración.
        compose.onNodeWithText("+ Crear sala").performScrollTo().performClick()
        compose.waitUntilAtLeastOneExists(hasText("Elige el plan"), timeoutMillis = 5_000)

        // Evento: salir → aparece el diálogo de confirmación.
        compose.onNodeWithText("Salir").performClick()
        compose.waitUntilAtLeastOneExists(hasText("¿Salir de la sala?"), timeoutMillis = 5_000)

        // Confirmar en el diálogo → la sala se cierra → vuelve a la pantalla de inicio.
        compose.onNode(hasText("Salir") and hasAnyAncestor(isDialog())).performClick()
        compose.waitUntilAtLeastOneExists(hasText("Unirse a la sala"), timeoutMillis = 5_000)
    }
}
