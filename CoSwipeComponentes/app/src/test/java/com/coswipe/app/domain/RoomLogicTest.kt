package com.coswipe.app.domain

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

@DisplayName("RoomLogic: reglas de las salas")
class RoomLogicTest {
    private val initial = Room("AB23CD", "host", setOf("host"))
    private val a = Content("a", "A")
    private val b = Content("b", "B")
    private val joined = RoomLogic.join(initial, "guest", "Lucía")
    private val started = RoomLogic.start(joined, "host", Filters(), listOf(a, b))
    @Nested @DisplayName("Código PIN y alias")
    inner class PinYAlias {
        @Test fun pinValido() { assertTrue(RoomLogic.validPin("AB23CD")) }
        @ParameterizedTest @ValueSource(strings = ["AB23C", "AB23CDE", "AB01CD", "ab23cd", ""])
        fun pinInvalido(pin: String) { assertFalse(RoomLogic.validPin(pin)) }
        @Test fun aliasVacio() { assertEquals("Invitado", RoomLogic.alias("   ")) }
        @Test fun aliasSinEspacios() { assertEquals("Lucía", RoomLogic.alias("  Lucía  ")) }
        @Test fun aliasDemasiadoLargo() { assertThrows<IllegalArgumentException> { RoomLogic.alias("a".repeat(25)) } }
    }
    @Nested @DisplayName("Unirse y salir de la sala")
    inner class UnirseYSalir {
        @Test fun invitadoSeUne() { assertEquals(setOf("host", "guest"), joined.members); assertEquals("Lucía", joined.aliases["guest"]) }
        @Test fun unirseEsIdempotente() { assertEquals(started, RoomLogic.join(started, "guest")) }
        @Test fun noSePuedeUnirTrasEmpezar() { assertThrows<IllegalArgumentException> { RoomLogic.join(started, "late") } }
        @Test fun salaLlena() { val llena = (1..19).fold(initial) { sala, i -> RoomLogic.join(sala, "user$i") }; assertEquals(20, llena.members.size); assertThrows<IllegalArgumentException> { RoomLogic.join(llena, "user20") } }
        @Test fun invitadoSaleEnEspera() { val sala = RoomLogic.leave(joined, "guest"); assertEquals(setOf("host"), sala.members); assertNull(sala.aliases["guest"]) }
        @Test fun anfitrionSaleEnEspera() { assertEquals(Phase.CLOSED, RoomLogic.leave(joined, "host").phase) }
        @Test fun salirDuranteVotacion() { assertEquals(started, RoomLogic.leave(started, "guest")) }
    }
    @Nested @DisplayName("Configurar e iniciar")
    inner class ConfigurarEIniciar {
        @Test fun invitadoNoConfigura() { assertThrows<IllegalArgumentException> { RoomLogic.configure(joined, "guest", Filters()) } }
        @Test fun invitadoNoInicia() { assertThrows<IllegalArgumentException> { RoomLogic.start(joined, "guest", Filters(), listOf(a)) } }
        @Test fun plataformaDeOtraCategoria() { assertThrows<IllegalArgumentException> { RoomLogic.validateFilters(Filters(Category.MOVIE, platforms = setOf("PlayStation"))) } }
        @Test fun generoNoValidoEnSeries() { assertThrows<IllegalArgumentException> { RoomLogic.validateFilters(Filters(Category.TV, genres = setOf("Terror"))) } }
        @Test fun mazoVacio() { assertThrows<IllegalArgumentException> { RoomLogic.start(joined, "host", Filters(), emptyList()) } }
        @Test fun mazoConRepetidas() { assertThrows<IllegalArgumentException> { RoomLogic.start(joined, "host", Filters(), listOf(a, a)) } }
        @Test fun iniciarPasaAVotacion() { assertEquals(Phase.VOTING, started.phase); assertEquals(listOf(a, b), started.deck); assertTrue(started.votes.isEmpty()) }
    }
    @Nested @DisplayName("Votación")
    inner class Votacion {
        @Test fun coincidenciaTerminaVotacion() {
            var room = RoomLogic.vote(started, "host", "a", Vote.LIKE)
            assertEquals(Phase.VOTING, room.phase); assertNull(room.match)
            room = RoomLogic.vote(room, "guest", "a", Vote.LIKE)
            assertEquals(Phase.FINALIZED, room.phase); assertEquals(a, room.match); assertFalse(room.allFinished); assertEquals(listOf(a), room.matches)
        }
        @Test fun rechazoNoTermina() {
            var room = RoomLogic.vote(started, "host", "a", Vote.LIKE)
            room = RoomLogic.vote(room, "guest", "a", Vote.PASS)
            assertEquals(Phase.VOTING, room.phase); assertNull(room.match)
            room = RoomLogic.vote(room, "host", "b", Vote.LIKE)
            room = RoomLogic.vote(room, "guest", "b", Vote.LIKE)
            assertEquals(b, room.match); assertEquals(Phase.FINALIZED, room.phase)
        }
        @Test fun mazoAgotadoSinCoincidencia() {
            var room = RoomLogic.vote(started, "host", "a", Vote.PASS)
            room = RoomLogic.vote(room, "guest", "a", Vote.LIKE)
            room = RoomLogic.vote(room, "host", "b", Vote.LIKE)
            room = RoomLogic.vote(room, "guest", "b", Vote.PASS)
            assertEquals(Phase.FINALIZED, room.phase); assertNull(room.match)
        }
        @Test fun salaIndividual() { val solo = RoomLogic.start(initial, "host", Filters(), listOf(a, b)); val room = RoomLogic.vote(solo, "host", "a", Vote.LIKE); assertEquals(Phase.FINALIZED, room.phase); assertEquals(a, room.match); assertFalse(room.allFinished) }
        @Test fun noVotarDosVeces() { val room = RoomLogic.vote(started, "host", "a", Vote.LIKE); assertThrows<IllegalArgumentException> { RoomLogic.vote(room, "host", "a", Vote.PASS) } }
        @Test fun votarEnOrden() { assertThrows<IllegalArgumentException> { RoomLogic.vote(started, "host", "b", Vote.LIKE) } }
        @Test fun noMiembroNoVota() { assertThrows<IllegalArgumentException> { RoomLogic.vote(started, "intruso", "a", Vote.LIKE) } }
        @Test fun sinFinalizacionAutomatica() { var room = RoomLogic.vote(started, "host", "a", Vote.LIKE, autoFinish = false); room = RoomLogic.vote(room, "guest", "a", Vote.LIKE, autoFinish = false); assertEquals(Phase.VOTING, room.phase); assertNull(room.match); assertEquals(a, room.unanimousMatch) }
        @Test fun progreso() { val room = RoomLogic.vote(started, "guest", "a", Vote.PASS); assertEquals(0.5f, room.progress("guest"), 0.001f); assertEquals(0f, room.progress("host"), 0.001f) }
    }
    @Nested @DisplayName("Finalizar y eliminar")
    inner class FinalizarYEliminar {
        @Test fun noFinalizarAntesDeTiempo() { assertThrows<IllegalArgumentException> { RoomLogic.finalize(started, "host") } }
        @Test fun noFinalizarSinVotacion() { assertThrows<IllegalArgumentException> { RoomLogic.finalize(initial, "host") } }
        @Test fun anfitrionFinaliza() { var room = started; for (uid in listOf("host", "guest")) { room = RoomLogic.vote(room, uid, "a", Vote.PASS, autoFinish = false); room = RoomLogic.vote(room, uid, "b", Vote.PASS, autoFinish = false) }; assertTrue(room.allFinished); assertEquals(Phase.FINALIZED, RoomLogic.finalize(room, "host").phase) }
        @Test fun eliminarEnEspera() { assertEquals(Phase.CLOSED, RoomLogic.delete(joined, "host").phase) }
        @Test fun noEliminarEnVotacion() { assertThrows<IllegalArgumentException> { RoomLogic.delete(started, "host") } }
        @Test fun invitadoNoElimina() { assertThrows<IllegalArgumentException> { RoomLogic.delete(joined, "guest") } }
    }
}
