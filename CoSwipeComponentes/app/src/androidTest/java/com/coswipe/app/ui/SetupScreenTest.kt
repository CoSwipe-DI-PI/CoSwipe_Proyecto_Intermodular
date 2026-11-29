package com.coswipe.app.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.coswipe.app.domain.Category
import com.coswipe.app.domain.Filters
import com.coswipe.app.domain.Language
import com.coswipe.app.domain.Room
import com.coswipe.app.ui.screens.LocalLanguage
import com.coswipe.app.ui.screens.SetupScreen
import com.coswipe.app.ui.theme.CoSwipeTheme
import com.coswipe.app.viewmodel.UiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas de interfaz de [SetupScreen], la pantalla donde el anfitrión elige
 * categoría, plataformas y géneros antes de empezar a votar.
 */
class SetupScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private var categoriaElegida: Category? = null
    private var plataformaPulsada: String? = null
    private var generoPulsado: String? = null
    private var pulsadoEmpezar = false
    private var jugadoresElegidos: Int? = null

    private val sala = Room("AB23CD", "host", setOf("host"))

    /** Muestra la pantalla de configuración con los filtros indicados. */
    private fun mostrar(filtros: Filters = Filters(), busy: Boolean = false) {
        compose.setContent {
            CoSwipeTheme {
                CompositionLocalProvider(LocalLanguage provides Language.ES) {
                    SetupScreen(
                        s = UiState(room = sala.copy(filters = filtros), uid = "host", filters = filtros, busy = busy),
                        onCategory = { categoriaElegida = it },
                        onGenre = { generoPulsado = it },
                        onPlatform = { plataformaPulsada = it },
                        onJugadores = { jugadoresElegidos = it },
                        onPresupuesto = { _, _ -> },
                        onSave = {},
                        onStart = { pulsadoEmpezar = true },
                        onExit = {}
                    )
                }
            }
        }
    }

    @Test
    fun muestraElCodigoDeLaSala() {
        mostrar()
        // El código se muestra en dos grupos de tres caracteres.
        compose.onNodeWithText("AB2 3CD").assertIsDisplayed()
    }

    @Test
    fun categoriaActualMarcada() {
        mostrar(Filters(Category.MOVIE))
        compose.onNodeWithText("Películas").assertIsSelected()
    }

    @Test
    fun pulsarVideojuegos_lanzaEventoOnCategory() {
        mostrar()
        compose.onNodeWithText("Videojuegos").performScrollTo().performClick()
        assertEquals(Category.GAME, categoriaElegida)
    }

    @Test
    fun peliculas_muestraPlataformasDeStreaming() {
        mostrar(Filters(Category.MOVIE))
        compose.onNodeWithText("Netflix").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun videojuegos_muestraPlataformasDeJuego() {
        mostrar(Filters(Category.GAME))
        compose.onNodeWithText("PlayStation").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun pulsarPlataforma_lanzaEventoOnPlatform() {
        mostrar(Filters(Category.MOVIE))
        compose.onNodeWithText("Netflix").performScrollTo().performClick()
        assertEquals("Netflix", plataformaPulsada)
    }

    @Test
    fun pulsarGenero_lanzaEventoOnGenre() {
        mostrar(Filters(Category.MOVIE))
        compose.onNodeWithText("Comedia").performScrollTo().performClick()
        assertEquals("Comedia", generoPulsado)
    }

    @Test
    fun plataformaElegida_apareceMarcada() {
        mostrar(Filters(Category.MOVIE, platforms = setOf("Netflix")))
        compose.onNodeWithText("Netflix").performScrollTo().assertIsSelected()
    }

    @Test
    fun pulsarEmpezar_lanzaEventoOnStart() {
        mostrar()
        compose.onNodeWithText("Empezar a votar").performScrollTo().performClick()
        assertTrue(pulsadoEmpezar)
    }

    @Test
    fun operacionEnCurso_empezarDesactivado() {
        mostrar(busy = true)
        compose.onNodeWithText("Empezar a votar").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun videojuegos_muestraJugadoresYPresupuesto() {
        mostrar(Filters(Category.GAME, jugadores = 4, presupuestoMinimo = 10, presupuestoMaximo = 50))
        compose.onNodeWithText("4 jugadores").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Mínimo: 10 €").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Máximo: 50 €").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun peliculas_noMuestraJugadoresNiPresupuesto() {
        mostrar(Filters(Category.MOVIE))
        compose.onNodeWithTag("barraJugador").assertDoesNotExist()
        compose.onNodeWithTag("barraDinero").assertDoesNotExist()
    }

    @Test
    fun moverBarraJugadores_lanzaEventoOnJugadores() {
        mostrar(Filters(Category.GAME))
        compose.onNodeWithTag("rangoJugadores").performScrollTo()
            .performSemanticsAction(SemanticsActions.SetProgress) { it(6f) }
        assertEquals(6, jugadoresElegidos)
    }
}
