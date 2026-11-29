package com.coswipe.componentes

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class IndicadorParticipantesSalaTest {
    @Test
    fun inicial() {
        assertEquals(0, EstadoParticipantes().numero)
    }

    @Test
    fun actualizar() {
        assertEquals(5, EstadoParticipantes().cambiar(5).numero)
    }

    @Test
    fun negativoIgnorado() {
        assertEquals(3, EstadoParticipantes(3).cambiar(-2).numero)
    }

}
