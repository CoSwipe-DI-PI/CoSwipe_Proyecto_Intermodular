package com.coswipe.app.ui
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.coswipe.app.MainActivity
import org.junit.Rule
import org.junit.Test
@OptIn(ExperimentalTestApi::class)
class NavegacionTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    @Test fun crearSala_llevaAConfiguracion_ySalir_vuelveAlInicio() {
        compose.onNodeWithText("Unirse a la sala").performScrollTo()
        compose.onNodeWithText("+ Crear sala").performScrollTo().performClick()
        compose.waitUntilAtLeastOneExists(hasText("Elige el plan"), timeoutMillis = 5_000)
        compose.onNodeWithText("Salir").performClick()
        compose.waitUntilAtLeastOneExists(hasText("¿Salir de la sala?"), timeoutMillis = 5_000)
        compose.onNode(hasText("Salir") and hasAnyAncestor(isDialog())).performClick()
        compose.waitUntilAtLeastOneExists(hasText("Unirse a la sala"), timeoutMillis = 5_000)
    }
}
