package com.coswipe.componentes

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class BarraJugadorTest {
    @Test
    fun inicial() {
        assertEquals(2, Jugadores().numero)
    }

    @Test
    fun cambiaJugadores() {
        assertEquals(5, Jugadores().cambiar(5).numero)
    }

    @Test
    fun limiteMaximo() {
        assertEquals(10, Jugadores().cambiar(15).numero)
    }

    @Test
    fun limiteMinimo() {
        assertEquals(1, Jugadores().cambiar(0).numero)
    }

    @Test
    fun sinCambio() {
        assertEquals(Jugadores(), Jugadores().cambiar(2))
    }

    @Test
    fun etiquetaAbierta() {
        assertEquals("10+", Jugadores(10).etiqueta())
    }

}
