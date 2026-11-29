package com.coswipe.app.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import com.coswipe.app.domain.Content
import com.coswipe.app.domain.Filters
import com.coswipe.app.domain.Language
import com.coswipe.app.domain.Phase
import com.coswipe.app.domain.Room
import com.coswipe.app.domain.Vote
import com.coswipe.app.ui.screens.LocalLanguage
import com.coswipe.app.ui.screens.VotingScreen
import com.coswipe.app.ui.theme.CoSwipeTheme
import com.coswipe.app.viewmodel.UiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas de interfaz de [VotingScreen]: muestra la tarjeta que toca votar
 * y registra el voto con los botones o deslizando la tarjeta.
 */
class VotingScreenTest {

    @get:Rule
    val compose = createComposeRule()

    /** Último voto recibido: ID de la tarjeta y voto. */
    private var votoRecibido: Pair<String, Vote>? = null

    /** Descripción larga para que ocupe todo el ancho de la tarjeta y se pueda deslizar. */
    private val sinopsis = "Una sinopsis lo bastante larga como para ocupar varias líneas y todo el ancho de la tarjeta en la pantalla."

    private val tarjetaA = Content("movie_1", "Película A", sinopsis)
    private val tarjetaB = Content("movie_2", "Película B", "Otra sinopsis")

    /** Sala en votación con dos tarjetas. Los votos indicados ya se han emitido. */
    private fun sala(votos: Map<String, Vote> = emptyMap()) = Room(
        code = "AB23CD", hostId = "host", members = setOf("host"),
        filters = Filters(), phase = Phase.VOTING,
        deck = listOf(tarjetaA, tarjetaB), votes = mapOf("host" to votos)
    )

    private fun mostrar(room: Room, busy: Boolean = false) {
        compose.setContent {
            CoSwipeTheme {
                CompositionLocalProvider(LocalLanguage provides Language.ES) {
                    VotingScreen(
                        s = UiState(room = room, uid = "host", busy = busy),
                        onVote = { id, voto -> votoRecibido = id to voto },
                        onExit = {}
                    )
                }
            }
        }
    }

    @Test
    fun muestraLaPrimeraTarjetaPendiente() {
        mostrar(sala())
        compose.onNodeWithText(sinopsis).assertIsDisplayed()
    }

    @Test
    fun tarjetaYaVotada_muestraLaSiguiente() {
        mostrar(sala(mapOf("movie_1" to Vote.PASS)))
        compose.onNodeWithText("Otra sinopsis").assertIsDisplayed()
    }

    @Test
    fun botonMeGusta_lanzaVotoLike() {
        mostrar(sala())
        compose.onNodeWithText("Me gusta", substring = true).performScrollTo().performClick()
        assertEquals("movie_1" to Vote.LIKE, votoRecibido)
    }

    @Test
    fun botonPasar_lanzaVotoPass() {
        mostrar(sala())
        compose.onNodeWithText("Pasar", substring = true).performScrollTo().performClick()
        assertEquals("movie_1" to Vote.PASS, votoRecibido)
    }

    @Test
    fun deslizarDerecha_lanzaVotoLike() {
        mostrar(sala())
        compose.onNodeWithText(sinopsis).performTouchInput { swipeRight() }
        compose.waitForIdle()
        assertEquals("movie_1" to Vote.LIKE, votoRecibido)
    }

    @Test
    fun deslizarIzquierda_lanzaVotoPass() {
        mostrar(sala())
        compose.onNodeWithText(sinopsis).performTouchInput { swipeLeft() }
        compose.waitForIdle()
        assertEquals("movie_1" to Vote.PASS, votoRecibido)
    }

    @Test
    fun operacionEnCurso_noSePuedeVotar() {
        mostrar(sala(), busy = true)
        compose.onNodeWithText("Me gusta", substring = true).performScrollTo().assertIsNotEnabled()
        compose.onNodeWithText(sinopsis).performTouchInput { swipeRight() }
        compose.waitForIdle()
        assertNull(votoRecibido)
    }

    @Test
    fun tarjetaSinPlataformas_avisaDeQueNoEstanVerificadas() {
        mostrar(sala())
        compose.onNodeWithText("Plataformas no verificadas").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun muestraParticipantesYEstadoDeLaSala() {
        mostrar(sala())
        compose.onNodeWithText("Participantes: 1").assertIsDisplayed()
        compose.onNodeWithText("Sala local · sin servidor").assertIsDisplayed()
    }
}
