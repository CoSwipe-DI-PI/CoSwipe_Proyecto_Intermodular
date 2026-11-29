package com.coswipe.componentes

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class BotonLikeDislikeTest {
    @Test
    fun inicial() {
        assertNull(EstadoVoto().voto)
    }

    @Test
    fun like() {
        assertEquals(VotoComponente.LIKE, EstadoVoto().cambiar(VotoComponente.LIKE).voto)
    }

    @Test
    fun dislike() {
        assertEquals(VotoComponente.DISLIKE, EstadoVoto().cambiar(VotoComponente.DISLIKE).voto)
    }

}
