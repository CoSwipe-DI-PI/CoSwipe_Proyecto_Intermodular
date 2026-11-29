package com.coswipe.app.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.coswipe.app.domain.Content
import com.coswipe.app.domain.Language
import com.coswipe.app.domain.Phase
import com.coswipe.app.domain.Room
import com.coswipe.app.domain.Vote
import com.coswipe.app.ui.screens.LocalLanguage
import com.coswipe.app.ui.screens.ResultsScreen
import com.coswipe.app.ui.theme.CoSwipeTheme
import com.coswipe.app.viewmodel.UiState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas de interfaz de [ResultsScreen]: muestra el "match" cuando todos coinciden
 * o un aviso cuando no hay coincidencia.
 */
class ResultsScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private var pulsadoVolver = false
    private val tarjeta = Content("movie_1", "Película elegida", "Sinopsis de la película")

    /** Sala finalizada en la que el anfitrión ha votado la única tarjeta. */
    private fun salaFinalizada(voto: Vote) = Room(
        code = "AB23CD", hostId = "host", members = setOf("host"),
        phase = Phase.FINALIZED, deck = listOf(tarjeta),
        votes = mapOf("host" to mapOf("movie_1" to voto))
    )

    private fun mostrar(room: Room) {
        compose.setContent {
            CoSwipeTheme {
                CompositionLocalProvider(LocalLanguage provides Language.ES) {
                    ResultsScreen(
                        s = UiState(room = room, uid = "host"),
                        onDelete = {},
                        onExit = { pulsadoVolver = true }
                    )
                }
            }
        }
    }

    @Test
    fun todosLesGusta_muestraMatch() {
        mostrar(salaFinalizada(Vote.LIKE))
        compose.onNodeWithText("¡Es un match!").assertIsDisplayed()
        compose.onNodeWithText("Sinopsis de la película").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun sinCoincidencia_muestraNoHayMatch() {
        mostrar(salaFinalizada(Vote.PASS))
        compose.onNodeWithText("No hay match").assertIsDisplayed()
    }

    @Test
    fun pulsarVolver_lanzaEventoOnExit() {
        mostrar(salaFinalizada(Vote.LIKE))
        compose.onNodeWithText("Volver al inicio").performScrollTo().performClick()
        assertTrue(pulsadoVolver)
    }
}
