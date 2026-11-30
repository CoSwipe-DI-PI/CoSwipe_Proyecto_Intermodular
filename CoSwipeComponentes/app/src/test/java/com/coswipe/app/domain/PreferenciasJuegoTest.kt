package com.coswipe.app.domain

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

import com.coswipe.app.data.DemoRoomRepository
import kotlinx.coroutines.runBlocking
@DisplayName("Preferencias de juego: jugadores y presupuesto")
class PreferenciasJuegoTest {
    @Test fun valoresPorDefecto() { val filtros = Filters(); assertEquals(2, filtros.jugadores); assertEquals(20, filtros.presupuestoMinimo); assertEquals(80, filtros.presupuestoMaximo) }
    @Test fun guardaPreferenciasAlIniciar() = runBlocking {
        val repo = DemoRoomRepository()
        val room = repo.create()
        val filters = Filters(Category.GAME, platforms = setOf("PC"), jugadores = 5, presupuestoMinimo = 15, presupuestoMaximo = 95)
        repo.configure(room.code, filters)
        assertEquals(filters, repo.get(room.code)?.filters)
        repo.start(room.code, filters, listOf(Content("game", "Game")))
        assertEquals(filters, repo.get(room.code)?.filters)
    }
    @ParameterizedTest @ValueSource(ints = [1, 2, 10])
    fun jugadoresValidos(jugadores: Int) { assertEquals(jugadores, RoomLogic.validateFilters(Filters(Category.GAME, jugadores = jugadores)).jugadores) }
    @ParameterizedTest @ValueSource(ints = [0, 11, -1])
    fun rechazaNumeroInvalido(jugadores: Int) { assertThrows<IllegalArgumentException> { RoomLogic.validateFilters(Filters(Category.GAME, jugadores = jugadores)) } }
    @ParameterizedTest @CsvSource("90, 20", "-5, 50", "20, 110")
    fun rechazaPresupuestoInvalido(minimo: Int, maximo: Int) { assertThrows<IllegalArgumentException> { RoomLogic.validateFilters(Filters(Category.GAME, presupuestoMinimo = minimo, presupuestoMaximo = maximo)) } }
    @Test fun presupuestoExtremos() { RoomLogic.validateFilters(Filters(Category.GAME, presupuestoMinimo = 0, presupuestoMaximo = 0)); RoomLogic.validateFilters(Filters(Category.GAME, presupuestoMinimo = 100, presupuestoMaximo = 100)) }
}
