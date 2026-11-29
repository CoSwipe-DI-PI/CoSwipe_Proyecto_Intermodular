package com.coswipe.app.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNull
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

/**
 * Pruebas unitarias de [RoomLogic]: las reglas de negocio de las salas de votación.
 *
 * Escenario común: una sala con un anfitrión (`host`) y un invitado (`guest`)
 * y un mazo de dos tarjetas ([a] y [b]).
 */
@DisplayName("RoomLogic: reglas de las salas")
class RoomLogicTest {

    private val initial = Room("AB23CD", "host", setOf("host"))
    private val a = Content("a", "A")
    private val b = Content("b", "B")
    private val joined = RoomLogic.join(initial, "guest", "Lucía")
    private val started = RoomLogic.start(joined, "host", Filters(), listOf(a, b))

    @Nested
    @DisplayName("Código PIN y alias")
    inner class PinYAlias {

        @Test
        @DisplayName("Un PIN válido tiene 6 caracteres permitidos")
        fun pinValido() {
            assertTrue(RoomLogic.validPin("AB23CD"))
        }

        @ParameterizedTest(name = "\"{0}\" no es un PIN válido")
        @ValueSource(strings = ["AB23C", "AB23CDE", "AB01CD", "ab23cd", ""])
        @DisplayName("Rechaza PIN con longitud incorrecta o caracteres no permitidos")
        fun pinInvalido(pin: String) {
            assertFalse(RoomLogic.validPin(pin))
        }

        @Test
        @DisplayName("Un alias vacío se convierte en \"Invitado\"")
        fun aliasVacio() {
            assertEquals("Invitado", RoomLogic.alias("   "))
        }

        @Test
        @DisplayName("El alias se guarda sin espacios al principio ni al final")
        fun aliasSinEspacios() {
            assertEquals("Lucía", RoomLogic.alias("  Lucía  "))
        }

        @Test
        @DisplayName("Rechaza un alias de más de 24 caracteres")
        fun aliasDemasiadoLargo() {
            assertThrows<IllegalArgumentException> { RoomLogic.alias("a".repeat(25)) }
        }
    }

    @Nested
    @DisplayName("Unirse y salir de la sala")
    inner class UnirseYSalir {

        @Test
        @DisplayName("El invitado se une con su alias")
        fun invitadoSeUne() {
            assertEquals(setOf("host", "guest"), joined.members)
            assertEquals("Lucía", joined.aliases["guest"])
        }

        @Test
        @DisplayName("Volver a unirse no cambia la sala")
        fun unirseEsIdempotente() {
            assertEquals(started, RoomLogic.join(started, "guest"))
        }

        @Test
        @DisplayName("No se puede unir nadie nuevo después de empezar la votación")
        fun noSePuedeUnirTrasEmpezar() {
            assertThrows<IllegalArgumentException> { RoomLogic.join(started, "late") }
        }

        @Test
        @DisplayName("No se pueden unir más de 20 participantes")
        fun salaLlena() {
            val llena = (1..19).fold(initial) { sala, i -> RoomLogic.join(sala, "user$i") }
            assertEquals(20, llena.members.size)
            assertThrows<IllegalArgumentException> { RoomLogic.join(llena, "user20") }
        }

        @Test
        @DisplayName("Si un invitado sale en espera, se le quita de la sala")
        fun invitadoSaleEnEspera() {
            val sala = RoomLogic.leave(joined, "guest")
            assertEquals(setOf("host"), sala.members)
            assertNull(sala.aliases["guest"])
        }

        @Test
        @DisplayName("Si el anfitrión sale en espera, la sala se cierra")
        fun anfitrionSaleEnEspera() {
            assertEquals(Phase.CLOSED, RoomLogic.leave(joined, "host").phase)
        }

        @Test
        @DisplayName("Salir durante la votación no cambia la sala")
        fun salirDuranteVotacion() {
            assertEquals(started, RoomLogic.leave(started, "guest"))
        }
    }

    @Nested
    @DisplayName("Configurar e iniciar")
    inner class ConfigurarEIniciar {

        @Test
        @DisplayName("Un invitado no puede configurar la sala")
        fun invitadoNoConfigura() {
            assertThrows<IllegalArgumentException> { RoomLogic.configure(joined, "guest", Filters()) }
        }

        @Test
        @DisplayName("Un invitado no puede iniciar la votación")
        fun invitadoNoInicia() {
            assertThrows<IllegalArgumentException> { RoomLogic.start(joined, "guest", Filters(), listOf(a)) }
        }

        @Test
        @DisplayName("Rechaza plataformas que no corresponden a la categoría")
        fun plataformaDeOtraCategoria() {
            val filtros = Filters(Category.MOVIE, platforms = setOf("PlayStation"))
            assertThrows<IllegalArgumentException> { RoomLogic.validateFilters(filtros) }
        }

        @Test
        @DisplayName("Rechaza géneros que no existen para series")
        fun generoNoValidoEnSeries() {
            val filtros = Filters(Category.TV, genres = setOf("Terror"))
            assertThrows<IllegalArgumentException> { RoomLogic.validateFilters(filtros) }
        }

        @Test
        @DisplayName("No se puede iniciar con un mazo vacío")
        fun mazoVacio() {
            assertThrows<IllegalArgumentException> { RoomLogic.start(joined, "host", Filters(), emptyList()) }
        }

        @Test
        @DisplayName("No se puede iniciar con tarjetas repetidas")
        fun mazoConRepetidas() {
            assertThrows<IllegalArgumentException> { RoomLogic.start(joined, "host", Filters(), listOf(a, a)) }
        }

        @Test
        @DisplayName("Al iniciar, la sala pasa a votación sin votos")
        fun iniciarPasaAVotacion() {
            assertEquals(Phase.VOTING, started.phase)
            assertEquals(listOf(a, b), started.deck)
            assertTrue(started.votes.isEmpty())
        }
    }

    @Nested
    @DisplayName("Votación")
    inner class Votacion {

        @Test
        @DisplayName("Si todos dan \"me gusta\" a la misma tarjeta, la votación termina")
        fun coincidenciaTerminaVotacion() {
            var room = RoomLogic.vote(started, "host", "a", Vote.LIKE)
            assertEquals(Phase.VOTING, room.phase)
            assertNull(room.match)

            room = RoomLogic.vote(room, "guest", "a", Vote.LIKE)
            assertEquals(Phase.FINALIZED, room.phase)
            assertEquals(a, room.match)
            assertFalse(room.allFinished)
            assertEquals(listOf(a), room.matches)
        }

        @Test
        @DisplayName("Una tarjeta rechazada por alguien no termina la votación")
        fun rechazoNoTermina() {
            var room = RoomLogic.vote(started, "host", "a", Vote.LIKE)
            room = RoomLogic.vote(room, "guest", "a", Vote.PASS)
            assertEquals(Phase.VOTING, room.phase)
            assertNull(room.match)

            room = RoomLogic.vote(room, "host", "b", Vote.LIKE)
            room = RoomLogic.vote(room, "guest", "b", Vote.LIKE)
            assertEquals(b, room.match)
            assertEquals(Phase.FINALIZED, room.phase)
        }

        @Test
        @DisplayName("Si se acaba el mazo sin coincidencia, la sala finaliza sin resultado")
        fun mazoAgotadoSinCoincidencia() {
            var room = RoomLogic.vote(started, "host", "a", Vote.PASS)
            room = RoomLogic.vote(room, "guest", "a", Vote.LIKE)
            room = RoomLogic.vote(room, "host", "b", Vote.LIKE)
            room = RoomLogic.vote(room, "guest", "b", Vote.PASS)
            assertEquals(Phase.FINALIZED, room.phase)
            assertNull(room.match)
        }

        @Test
        @DisplayName("En una sala de un solo usuario, el primer \"me gusta\" es el resultado")
        fun salaIndividual() {
            val solo = RoomLogic.start(initial, "host", Filters(), listOf(a, b))
            val room = RoomLogic.vote(solo, "host", "a", Vote.LIKE)
            assertEquals(Phase.FINALIZED, room.phase)
            assertEquals(a, room.match)
            assertFalse(room.allFinished)
        }

        @Test
        @DisplayName("No se puede votar dos veces la misma tarjeta")
        fun noVotarDosVeces() {
            val room = RoomLogic.vote(started, "host", "a", Vote.LIKE)
            assertThrows<IllegalArgumentException> { RoomLogic.vote(room, "host", "a", Vote.PASS) }
        }

        @Test
        @DisplayName("No se puede saltar tarjetas: hay que votarlas en orden")
        fun votarEnOrden() {
            assertThrows<IllegalArgumentException> { RoomLogic.vote(started, "host", "b", Vote.LIKE) }
        }

        @Test
        @DisplayName("Alguien que no es de la sala no puede votar")
        fun noMiembroNoVota() {
            assertThrows<IllegalArgumentException> { RoomLogic.vote(started, "intruso", "a", Vote.LIKE) }
        }

        @Test
        @DisplayName("Sin finalización automática, la sala sigue en votación aunque haya coincidencia")
        fun sinFinalizacionAutomatica() {
            var room = RoomLogic.vote(started, "host", "a", Vote.LIKE, autoFinish = false)
            room = RoomLogic.vote(room, "guest", "a", Vote.LIKE, autoFinish = false)
            assertEquals(Phase.VOTING, room.phase)
            assertNull(room.match)
            assertEquals(a, room.unanimousMatch)
        }

        @Test
        @DisplayName("El progreso es la fracción de tarjetas votadas")
        fun progreso() {
            val room = RoomLogic.vote(started, "guest", "a", Vote.PASS)
            assertEquals(0.5f, room.progress("guest"), 0.001f)
            assertEquals(0f, room.progress("host"), 0.001f)
        }
    }

    @Nested
    @DisplayName("Finalizar y eliminar")
    inner class FinalizarYEliminar {

        @Test
        @DisplayName("No se puede finalizar si alguien no ha terminado de votar")
        fun noFinalizarAntesDeTiempo() {
            assertThrows<IllegalArgumentException> { RoomLogic.finalize(started, "host") }
        }

        @Test
        @DisplayName("No se puede finalizar una sala que no ha empezado")
        fun noFinalizarSinVotacion() {
            assertThrows<IllegalArgumentException> { RoomLogic.finalize(initial, "host") }
        }

        @Test
        @DisplayName("El anfitrión finaliza cuando todos han votado")
        fun anfitrionFinaliza() {
            var room = started
            for (uid in listOf("host", "guest")) {
                room = RoomLogic.vote(room, uid, "a", Vote.PASS, autoFinish = false)
                room = RoomLogic.vote(room, uid, "b", Vote.PASS, autoFinish = false)
            }
            assertTrue(room.allFinished)
            assertEquals(Phase.FINALIZED, RoomLogic.finalize(room, "host").phase)
        }

        @Test
        @DisplayName("El anfitrión puede eliminar una sala en espera")
        fun eliminarEnEspera() {
            assertEquals(Phase.CLOSED, RoomLogic.delete(joined, "host").phase)
        }

        @Test
        @DisplayName("No se puede eliminar una sala en mitad de la votación")
        fun noEliminarEnVotacion() {
            assertThrows<IllegalArgumentException> { RoomLogic.delete(started, "host") }
        }

        @Test
        @DisplayName("Un invitado no puede eliminar la sala")
        fun invitadoNoElimina() {
            assertThrows<IllegalArgumentException> { RoomLogic.delete(joined, "guest") }
        }
    }
}