package com.coswipe.componentes

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Pruebas unitarias de [EstadoParticipantes], el estado del componente [IndicadorParticipantesSala].
 */
@DisplayName("IndicadorParticipantesSala: número de participantes")
class IndicadorParticipantesSalaTest {

    @Test
    @DisplayName("Al principio hay 0 participantes")
    fun inicial() {
        assertEquals(0, EstadoParticipantes().numero)
    }

    @Test
    @DisplayName("Evento: llega un número nuevo y se actualiza")
    fun actualizar() {
        assertEquals(5, EstadoParticipantes().cambiar(5).numero)
    }

    @Test
    @DisplayName("Puede volver a 0 si todos salen de la sala")
    fun volverACero() {
        assertEquals(0, EstadoParticipantes(4).cambiar(0).numero)
    }

    @Test
    @DisplayName("Un número negativo se ignora y se mantiene el anterior")
    fun negativoIgnorado() {
        assertEquals(3, EstadoParticipantes(3).cambiar(-2).numero)
    }

    @Test
    @DisplayName("Al ignorar un negativo devuelve el mismo estado, sin crear otro")
    fun negativoDevuelveMismoEstado() {
        val estado = EstadoParticipantes(3)
        assertSame(estado, estado.cambiar(-1))
    }

    @Test
    @DisplayName("No se puede crear con un número negativo")
    fun crearNegativo() {
        assertThrows<IllegalArgumentException> { EstadoParticipantes(-1) }
    }
}
