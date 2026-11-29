package com.coswipe.app.domain

import com.coswipe.app.data.DemoRoomRepository
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

/**
 * Pruebas de las preferencias de juego (número de jugadores y presupuesto) que se
 * eligen con los componentes `BarraJugador` y `BarraDinero` al configurar una sala de videojuegos.
 */
@DisplayName("Preferencias de juego: jugadores y presupuesto")
class PreferenciasJuegoTest {

    @Test
    @DisplayName("Por defecto: 2 jugadores y presupuesto de 20 € a 80 €")
    fun valoresPorDefecto() {
        val filtros = Filters()
        assertEquals(2, filtros.jugadores)
        assertEquals(20, filtros.presupuestoMinimo)
        assertEquals(80, filtros.presupuestoMaximo)
    }

    @Test
    @DisplayName("Se guardan en la sala al configurarla y se mantienen al empezar a votar")
    fun guardaPreferenciasAlIniciar() = runBlocking {
        val repo = DemoRoomRepository()
        val room = repo.create()
        val filters = Filters(Category.GAME, platforms = setOf("PC"), jugadores = 5, presupuestoMinimo = 15, presupuestoMaximo = 95)
        repo.configure(room.code, filters)
        assertEquals(filters, repo.get(room.code)?.filters)
        repo.start(room.code, filters, listOf(Content("game", "Game")))
        assertEquals(filters, repo.get(room.code)?.filters)
    }

    @ParameterizedTest(name = "{0} jugadores es válido")
    @ValueSource(ints = [1, 2, 10])
    @DisplayName("Acepta de 1 a 10 jugadores")
    fun jugadoresValidos(jugadores: Int) {
        assertEquals(jugadores, RoomLogic.validateFilters(Filters(Category.GAME, jugadores = jugadores)).jugadores)
    }

    @ParameterizedTest(name = "{0} jugadores no es válido")
    @ValueSource(ints = [0, 11, -1])
    @DisplayName("Rechaza un número de jugadores fuera de 1..10")
    fun rechazaNumeroInvalido(jugadores: Int) {
        assertThrows<IllegalArgumentException> { RoomLogic.validateFilters(Filters(Category.GAME, jugadores = jugadores)) }
    }

    @ParameterizedTest(name = "Presupuesto de {0} € a {1} € no es válido")
    @CsvSource("90, 20", "-5, 50", "20, 110")
    @DisplayName("Rechaza un presupuesto invertido o fuera de 0..100 €")
    fun rechazaPresupuestoInvalido(minimo: Int, maximo: Int) {
        assertThrows<IllegalArgumentException> {
            RoomLogic.validateFilters(Filters(Category.GAME, presupuestoMinimo = minimo, presupuestoMaximo = maximo))
        }
    }

    @Test
    @DisplayName("Acepta un presupuesto de un solo valor en los extremos")
    fun presupuestoExtremos() {
        RoomLogic.validateFilters(Filters(Category.GAME, presupuestoMinimo = 0, presupuestoMaximo = 0))
        RoomLogic.validateFilters(Filters(Category.GAME, presupuestoMinimo = 100, presupuestoMaximo = 100))
    }
}
