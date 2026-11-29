package com.coswipe.componentes

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class BarraDineroTest {
    @Test
    fun valoresIniciales() {
        assertEquals(Presupuesto(20,80), Presupuesto())
    }

    @Test
    fun cambiaMinimo() {
        assertEquals(Presupuesto(30,80), Presupuesto().cambiarMinimo(30))
    }

    @Test
    fun cambiaMaximo() {
        assertEquals(Presupuesto(20,60), Presupuesto().cambiarMaximo(60))
    }

    @Test
    fun minimoNoSuperaMaximo() {
        assertEquals(80, Presupuesto().cambiarMinimo(90).minimo)
    }

    @Test
    fun maximoNoBajaDeMinimo() {
        assertEquals(20, Presupuesto().cambiarMaximo(0).maximo)
    }

    @Test
    fun maximoNoSuperaCien() {
        assertEquals(100, Presupuesto().cambiarMaximo(150).maximo)
    }

    @Test
    fun sinCambio() {
        assertEquals(Presupuesto(), Presupuesto().cambiarMinimo(20))
    }

    @Test
    fun minimoNoBajaDeCero() {
        assertEquals(0, Presupuesto().cambiarMinimo(-20).minimo)
    }

    @Test
    fun pasoDeCinco() {
        assertEquals(Presupuesto(25,85), Presupuesto.desdeArrastre(24f,83f))
    }

    @Test
    fun etiquetaAbierta() {
        assertEquals("100+ €", Presupuesto.etiqueta(100))
    }

}
