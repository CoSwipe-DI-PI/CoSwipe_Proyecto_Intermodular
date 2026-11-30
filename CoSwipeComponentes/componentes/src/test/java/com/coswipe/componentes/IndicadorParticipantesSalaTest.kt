package com.coswipe.componentes

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

@DisplayName("IndicadorParticipantesSala: número de participantes")
class IndicadorParticipantesSalaTest {
    @Test fun inicial() { assertEquals(0, EstadoParticipantes().numero) }
    @Test fun actualizar() { assertEquals(5, EstadoParticipantes().cambiar(5).numero) }
    @Test fun volverACero() { assertEquals(0, EstadoParticipantes(4).cambiar(0).numero) }
    @Test fun negativoIgnorado() { assertEquals(3, EstadoParticipantes(3).cambiar(-2).numero) }
    @Test fun negativoDevuelveMismoEstado() { val estado = EstadoParticipantes(3); assertSame(estado, estado.cambiar(-1)) }
    @Test fun crearNegativo() { assertThrows<IllegalArgumentException> { EstadoParticipantes(-1) } }
}
