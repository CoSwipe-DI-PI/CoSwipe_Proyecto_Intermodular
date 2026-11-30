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
@DisplayName("EndlessCatalog: recorrido del catálogo por páginas")
class EndlessCatalogTest {
    private val a = Content("a", "A")
    private val b = Content("b", "B")
    private val c = Content("c", "C")
    @Test fun saltaDuplicadosYReinicia() = runBlocking {
        val source = object : CatalogRepository {
            override suspend fun getPage(filters: Filters, cursor: Long?): CatalogPage = when (cursor) {
                null -> CatalogPage(listOf(a, b), 2)
                2L -> CatalogPage(listOf(b), 3)
                3L -> CatalogPage(listOf(c), null)
                else -> error("Cursor inesperado")
            }
        }
        val session = EndlessCatalog(source, Filters())
        assertEquals(listOf(a, b), session.nextBatch()); assertEquals(listOf(c), session.nextBatch()); assertEquals(listOf(a, b), session.nextBatch())
    }
    @Test fun votacionSinFinHastaMeGusta() = runBlocking {
        val repo = DemoRoomRepository(); val room = repo.create(); repo.start(room.code, Filters(), listOf(a, b))
        repeat(100) { repo.vote(room.code, "a", Vote.PASS); repo.vote(room.code, "b", Vote.PASS); assertEquals(Phase.VOTING, repo.get(room.code)?.phase); repo.replenish(room.code, listOf(a, b)) }
        repo.vote(room.code, "a", Vote.LIKE); assertEquals(a, repo.get(room.code)?.match)
    }
    @Test fun catalogoVacioSePuedeReintentar() = runBlocking {
        var available = false
        val source = object : CatalogRepository { override suspend fun getPage(filters: Filters, cursor: Long?) = CatalogPage(if (available) listOf(a) else emptyList(), null) }
        val session = EndlessCatalog(source, Filters()); assertTrue(session.nextBatch().isEmpty()); available = true; assertEquals(listOf(a), session.nextBatch())
    }
}
