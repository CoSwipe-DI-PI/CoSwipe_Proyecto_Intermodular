package com.coswipe.componentes

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class CampoPinTest {
    @Test
    fun vacio() {
        assertEquals("", ReglasPin.completo(""))
        assertFalse(ReglasPin.incompleto(""))
    }

    @Test
    fun completo() {
        assertEquals("123456", ReglasPin.completo("123456"))
    }

    @Test
    fun corto() {
        assertEquals("", ReglasPin.completo("123"))
        assertTrue(ReglasPin.incompleto("123"))
    }

    @Test
    fun filtraCaracteresYLimita() {
        assertEquals("123456", ReglasPin.normalizar("a1 2b345678"))
    }

    @Test
    fun alfanumerico() {
        assertEquals("AB23CD", ReglasPin.normalizar("ab2 3cd", "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"))
    }

    @Test
    fun rechazaCodigoInvalido() {
        assertEquals("", ReglasPin.completo("ABC123"))
    }

}
