package com.coswipe.app.viewmodel

import com.coswipe.app.domain.Content
import com.coswipe.app.domain.Phase
import com.coswipe.app.domain.Room
import com.coswipe.app.domain.Vote
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Pruebas unitarias de [UiState]: comprueban qué pantalla corresponde a cada estado
 * de la app ([UiState.route]) y quién es el anfitrión ([UiState.isHost]).
 */
@DisplayName("UiState: pantalla según el estado")
class UiStateTest {

    private val tarjeta = Content("a", "A")
    private val sala = Room("AB23CD", "host", setOf("host", "guest"))

    @Test
    @DisplayName("Sin sala se muestra la pantalla de inicio")
    fun sinSala_inicio() {
        assertEquals("home", UiState().route)
    }

    @Test
    @DisplayName("Mientras carga se muestra la pantalla de carga, aunque haya sala")
    fun cargando_pantallaDeCarga() {
        assertEquals("loading", UiState(room = sala, uid = "host", loadingScreen = true).route)
    }

    @Test
    @DisplayName("El anfitrión en espera ve la pantalla de configuración")
    fun anfitrionEnEspera_configuracion() {
        val estado = UiState(room = sala, uid = "host")
        assertTrue(estado.isHost)
        assertEquals("setup", estado.route)
    }

    @Test
    @DisplayName("Un invitado en espera ve la sala de espera")
    fun invitadoEnEspera_salaDeEspera() {
        val estado = UiState(room = sala, uid = "guest")
        assertFalse(estado.isHost)
        assertEquals("lobby", estado.route)
    }

    @Test
    @DisplayName("Con tarjetas pendientes se muestra la votación")
    fun votacionConTarjetasPendientes_votacion() {
        val votando = sala.copy(phase = Phase.VOTING, deck = listOf(tarjeta))
        assertEquals("voting", UiState(room = votando, uid = "guest").route)
    }

    @Test
    @DisplayName("En modo local, al terminar el mazo se cargan más tarjetas")
    fun mazoTerminadoEnLocal_masTarjetas() {
        val terminado = sala.copy(phase = Phase.VOTING, deck = listOf(tarjeta), votes = mapOf("guest" to mapOf("a" to Vote.PASS)))
        assertEquals("more", UiState(room = terminado, uid = "guest").route)
    }

    @Test
    @DisplayName("Con la votación finalizada se muestran los resultados")
    fun finalizada_resultados() {
        assertEquals("results", UiState(room = sala.copy(phase = Phase.FINALIZED), uid = "guest").route)
    }

    @Test
    @DisplayName("Si la sala se cierra se muestra la pantalla de sala cerrada")
    fun cerrada_salaCerrada() {
        assertEquals("closed", UiState(room = sala.copy(phase = Phase.CLOSED), uid = "guest").route)
    }
}
