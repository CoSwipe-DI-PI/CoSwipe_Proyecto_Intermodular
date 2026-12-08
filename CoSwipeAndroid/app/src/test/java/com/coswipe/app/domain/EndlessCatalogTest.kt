package com.coswipe.app.domain

import com.coswipe.app.data.repository.DemoRoomRepository
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Pruebas unitarias de [EndlessCatalog], que recorre el catálogo de TMDB o IGDB
 * página a página para la votación individual (modo demo).
 *
 * En lugar de llamar a las APIs reales, se usa un [CatalogRepository] falso
 * que devuelve páginas fijas.
 */
@DisplayName("EndlessCatalog: recorrido del catálogo por páginas")
class EndlessCatalogTest {

    private val a = Content("a", "A")
    private val b = Content("b", "B")
    private val c = Content("c", "C")

    @Test
    @DisplayName("Salta duplicados entre páginas y vuelve a empezar al llegar al final")
    fun saltaDuplicadosYReinicia() = runBlocking {
        val source = object : CatalogRepository {
            override suspend fun getPage(filters: Filters, cursor: Long?): CatalogPage = when (cursor) {
                null -> CatalogPage(listOf(a, b), 2)
                2L -> CatalogPage(listOf(b), 3)
                3L -> CatalogPage(listOf(c), null)
                else -> error("Cursor inesperado")
            }
        }
        val session = EndlessCatalog(source, Filters())

        assertEquals(listOf(a, b), session.nextBatch())
        assertEquals(listOf(c), session.nextBatch())
        assertEquals(listOf(a, b), session.nextBatch())
    }

    @Test
    @DisplayName("En modo demo se puede seguir votando mazos nuevos hasta el primer \"me gusta\"")
    fun votacionSinFinHastaMeGusta() = runBlocking {
        val repo = DemoRoomRepository()
        val room = repo.create()
        repo.start(room.code, Filters(), listOf(a, b))

        repeat(100) {
            repo.vote(room.code, "a", Vote.PASS)
            repo.vote(room.code, "b", Vote.PASS)
            assertEquals(Phase.VOTING, repo.get(room.code)?.phase)
            repo.replenish(room.code, listOf(a, b))
        }
        repo.vote(room.code, "a", Vote.LIKE)

        assertEquals(a, repo.get(room.code)?.match)
    }

    @Test
    @DisplayName("Si el catálogo está vacío, se puede volver a intentar más tarde")
    fun catalogoVacioSePuedeReintentar() = runBlocking {
        var available = false
        val source = object : CatalogRepository {
            override suspend fun getPage(filters: Filters, cursor: Long?) =
                CatalogPage(if (available) listOf(a) else emptyList(), null)
        }
        val session = EndlessCatalog(source, Filters())

        assertTrue(session.nextBatch().isEmpty())
        available = true
        assertEquals(listOf(a), session.nextBatch())
    }
}
