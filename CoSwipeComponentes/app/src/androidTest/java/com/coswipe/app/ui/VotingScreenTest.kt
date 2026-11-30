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

class VotingScreenTest {
    @get:Rule val compose = createComposeRule()
    private var votoRecibido: Pair<String, Vote>? = null
    private val sinopsis = "Una sinopsis lo bastante larga como para ocupar varias líneas y todo el ancho de la tarjeta en la pantalla."
    private val tarjetaA = Content("movie_1", "Película A", sinopsis)
    private val tarjetaB = Content("movie_2", "Película B", "Otra sinopsis")
    private fun sala(votos: Map<String, Vote> = emptyMap()) = Room(code = "AB23CD", hostId = "host", members = setOf("host"), filters = Filters(), phase = Phase.VOTING, deck = listOf(tarjetaA, tarjetaB), votes = mapOf("host" to votos))
    private fun mostrar(room: Room, busy: Boolean = false) { compose.setContent { CoSwipeTheme { CompositionLocalProvider(LocalLanguage provides Language.ES) { VotingScreen(s = UiState(room = room, uid = "host", busy = busy), onVote = { id, voto -> votoRecibido = id to voto }, onExit = {}) } } } }
    @Test fun muestraLaPrimeraTarjetaPendiente() { mostrar(sala()); compose.onNodeWithText(sinopsis).performScrollTo().assertIsDisplayed() }
    @Test fun tarjetaYaVotada_muestraLaSiguiente() { mostrar(sala(mapOf("movie_1" to Vote.PASS))); compose.onNodeWithText("Otra sinopsis").performScrollTo().assertIsDisplayed() }
    @Test fun botonMeGusta_lanzaVotoLike() { mostrar(sala()); compose.onNodeWithTag("botonLike").performScrollTo().performClick(); assertEquals("movie_1" to Vote.LIKE, votoRecibido) }
    @Test fun botonPasar_lanzaVotoPass() { mostrar(sala()); compose.onNodeWithTag("botonDislike").performScrollTo().performClick(); assertEquals("movie_1" to Vote.PASS, votoRecibido) }
    @Test fun deslizarDerecha_lanzaVotoLike() { mostrar(sala()); compose.onNodeWithText(sinopsis).performScrollTo().performTouchInput { swipeRight() }; compose.waitForIdle(); assertEquals("movie_1" to Vote.LIKE, votoRecibido) }
    @Test fun deslizarIzquierda_lanzaVotoPass() { mostrar(sala()); compose.onNodeWithText(sinopsis).performScrollTo().performTouchInput { swipeLeft() }; compose.waitForIdle(); assertEquals("movie_1" to Vote.PASS, votoRecibido) }
    @Test fun operacionEnCurso_noSePuedeVotar() { mostrar(sala(), busy = true); compose.onNodeWithTag("botonLike").performScrollTo().assertIsNotEnabled(); compose.onNodeWithText(sinopsis).performScrollTo().performTouchInput { swipeRight() }; compose.waitForIdle(); assertNull(votoRecibido) }
    @Test fun tarjetaSinPlataformas_avisaDeQueNoEstanVerificadas() { mostrar(sala()); compose.onNodeWithText("Plataformas no verificadas").performScrollTo().assertIsDisplayed() }
    @Test fun muestraParticipantesYEstadoDeLaSala() { mostrar(sala()); compose.onNodeWithText("Participantes: 1").assertIsDisplayed(); compose.onNodeWithText("Sala local · sin servidor").assertIsDisplayed() }
    @Test fun indicadoresEnLaMismaCabecera() {
        mostrar(sala())
        val cabecera = hasAnyAncestor(hasTestTag("cabeceraVotacion"))
        compose.onNode(hasTestTag("indicadorParticipantes") and cabecera).assertIsDisplayed()
        compose.onNode(hasTestTag("panelEstadoSala") and cabecera, useUnmergedTree = true).assertIsDisplayed()
        val participantes = compose.onNodeWithTag("indicadorParticipantes").fetchSemanticsNode().boundsInRoot
        val estado = compose.onNodeWithTag("panelEstadoSala", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue(participantes.right <= estado.left)
        assertTrue(participantes.top < estado.bottom && estado.top < participantes.bottom)
    }
}
