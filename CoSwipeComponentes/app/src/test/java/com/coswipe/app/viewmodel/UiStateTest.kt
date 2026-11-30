package com.coswipe.app.viewmodel
import com.coswipe.app.domain.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
@DisplayName("UiState: pantalla según el estado")
class UiStateTest {
    private val tarjeta = Content("a", "A")
    private val sala = Room("AB23CD", "host", setOf("host", "guest"))
    @Test fun sinSala_inicio() { assertEquals("home", UiState().route) }
    @Test fun cargando_pantallaDeCarga() { assertEquals("loading", UiState(room = sala, uid = "host", loadingScreen = true).route) }
    @Test fun anfitrionEnEspera_configuracion() { val estado = UiState(room = sala, uid = "host"); assertTrue(estado.isHost); assertEquals("setup", estado.route) }
    @Test fun invitadoEnEspera_salaDeEspera() { val estado = UiState(room = sala, uid = "guest"); assertFalse(estado.isHost); assertEquals("lobby", estado.route) }
    @Test fun votacionConTarjetasPendientes_votacion() { val votando = sala.copy(phase = Phase.VOTING, deck = listOf(tarjeta)); assertEquals("voting", UiState(room = votando, uid = "guest").route) }
    @Test fun mazoTerminadoEnLocal_masTarjetas() { val terminado = sala.copy(phase = Phase.VOTING, deck = listOf(tarjeta), votes = mapOf("guest" to mapOf("a" to Vote.PASS))); assertEquals("more", UiState(room = terminado, uid = "guest").route) }
    @Test fun finalizada_resultados() { assertEquals("results", UiState(room = sala.copy(phase = Phase.FINALIZED), uid = "guest").route) }
    @Test fun cerrada_salaCerrada() { assertEquals("closed", UiState(room = sala.copy(phase = Phase.CLOSED), uid = "guest").route) }
}
