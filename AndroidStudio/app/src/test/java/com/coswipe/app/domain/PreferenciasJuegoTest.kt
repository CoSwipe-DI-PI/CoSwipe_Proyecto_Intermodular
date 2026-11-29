package com.coswipe.app.domain

import com.coswipe.app.data.DemoRoomRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class PreferenciasJuegoTest {
    @Test fun guardaPreferenciasAlIniciar() = runBlocking {
        val repo = DemoRoomRepository()
        val room = repo.create()
        val filters = Filters(Category.GAME, platforms = setOf("PC"), jugadores = 5, presupuestoMinimo = 15, presupuestoMaximo = 95)
        repo.configure(room.code, filters)
        assertEquals(filters, repo.get(room.code)?.filters)
        repo.start(room.code, filters, listOf(Content("game", "Game")))
        assertEquals(filters, repo.get(room.code)?.filters)
    }
    @Test(expected = IllegalArgumentException::class) fun rechazaPresupuestoInvertido() { RoomLogic.validateFilters(Filters(Category.GAME, presupuestoMinimo = 90, presupuestoMaximo = 20)) }
    @Test(expected = IllegalArgumentException::class) fun rechazaNumeroInvalido() { RoomLogic.validateFilters(Filters(Category.GAME, jugadores = 0)) }
}
