package com.coswipe.app.ui
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.semantics.SemanticsActions
import com.coswipe.app.domain.*
import com.coswipe.app.ui.screens.*
import com.coswipe.app.ui.theme.CoSwipeTheme
import com.coswipe.app.viewmodel.UiState
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule val compose = createComposeRule()
    private var pinEscrito = ""
    private var pulsadoUnirse = false
    private var pulsadoCrear = false
    private fun mostrar(estado: UiState, idioma: Language = Language.ES) {
        compose.setContent { CoSwipeTheme { CompositionLocalProvider(LocalLanguage provides idioma) {
            HomeScreen(s = estado, onPin = { pinEscrito = it }, onJoin = { pulsadoUnirse = true }, onCreate = { pulsadoCrear = true })
        } } }
    }
    @Test fun sinCodigo_botonUnirseDesactivado() { mostrar(UiState(pin = "")); compose.onNodeWithText("Unirse a la sala").assertIsNotEnabled() }
    @Test fun codigoValido_botonUnirseActivado() { mostrar(UiState(pin = "AB23CD")); compose.onNodeWithText("Unirse a la sala").assertIsEnabled() }
    @Test fun codigoConCaracteresNoPermitidos_botonUnirseDesactivado() { mostrar(UiState(pin = "AB01CD")); compose.onNodeWithText("Unirse a la sala").assertIsNotEnabled() }
    @Test fun escribirCodigo_lanzaEventoOnPin() { mostrar(UiState()); compose.onNodeWithTag("campoPin").performTextInput("AB23CD"); assertEquals("AB23CD", pinEscrito) }
    @Test fun escribirCodigoEnMinusculasYConEspacios_seNormaliza() { mostrar(UiState()); compose.onNodeWithTag("campoPin").performTextInput("ab2 3cd"); assertEquals("AB23CD", pinEscrito) }
    @Test fun codigoIncompleto_muestraAviso() { mostrar(UiState(pin = "AB2")); compose.onNodeWithText("Introduce los seis caracteres").assertIsDisplayed() }
    @Test fun pulsarUnirse_lanzaEventoOnJoin() { mostrar(UiState(pin = "AB23CD")); compose.onNodeWithText("Unirse a la sala").performScrollTo().performClick(); assertTrue(pulsadoUnirse) }
    @Test fun pulsarCrearSala_lanzaEventoOnCreate() { mostrar(UiState()); compose.onNodeWithText("+ Crear sala").performScrollTo().performClick(); assertTrue(pulsadoCrear) }
    @Test fun operacionEnCurso_botonesDesactivados() { mostrar(UiState(pin = "AB23CD", busy = true)); compose.onNodeWithText("Unirse a la sala").assertIsNotEnabled(); compose.onNodeWithText("+ Crear sala").assertIsNotEnabled() }
    @Test fun idiomaIngles_textosEnIngles() { mostrar(UiState(), Language.EN); compose.onNodeWithText("Join room").assertIsDisplayed(); compose.onNodeWithText("+ Create room").performScrollTo().assertIsDisplayed() }
}
