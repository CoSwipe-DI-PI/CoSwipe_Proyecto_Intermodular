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

class ResultsScreenTest {
    @get:Rule val compose = createComposeRule()
    private var pulsadoVolver = false
    private val tarjeta = Content("movie_1", "Película elegida", "Sinopsis de la película")
    private fun salaFinalizada(voto: Vote) = Room(code = "AB23CD", hostId = "host", members = setOf("host"), phase = Phase.FINALIZED, deck = listOf(tarjeta), votes = mapOf("host" to mapOf("movie_1" to voto)))
    private fun mostrar(room: Room) { compose.setContent { CoSwipeTheme { CompositionLocalProvider(LocalLanguage provides Language.ES) { ResultsScreen(s = UiState(room = room, uid = "host"), onDelete = {}, onExit = { pulsadoVolver = true }) } } } }
    @Test fun todosLesGusta_muestraMatch() { mostrar(salaFinalizada(Vote.LIKE)); compose.onNodeWithText("¡Es un match!").assertIsDisplayed(); compose.onNodeWithText("Sinopsis de la película").performScrollTo().assertIsDisplayed() }
    @Test fun sinCoincidencia_muestraNoHayMatch() { mostrar(salaFinalizada(Vote.PASS)); compose.onNodeWithText("No hay match").assertIsDisplayed() }
    @Test fun pulsarVolver_lanzaEventoOnExit() { mostrar(salaFinalizada(Vote.LIKE)); compose.onNodeWithText("Volver al inicio").performScrollTo().performClick(); assertTrue(pulsadoVolver) }
}
