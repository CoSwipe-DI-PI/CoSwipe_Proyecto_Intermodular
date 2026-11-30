package com.coswipe.componentes

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

@DisplayName("CampoPin: reglas del código PIN")
class CampoPinTest {
    private val alfabetoSala = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    @Test fun constantes() { assertEquals(6, ReglasPin.LONGITUD); assertEquals("0123456789", ReglasPin.NUMERICO) }
    @Nested @DisplayName("Normalizar lo escrito o pegado")
    inner class Normalizar {
        @Test fun filtraCaracteresYLimita() { assertEquals("123456", ReglasPin.normalizar("a1 2b345678")) }
        @Test fun sinCaracteresValidos() { assertEquals("", ReglasPin.normalizar("abc -")) }
        @Test fun textoCorto() { assertEquals("123", ReglasPin.normalizar("123")) }
        @Test fun alfanumerico() { assertEquals("AB23CD", ReglasPin.normalizar("ab2 3cd", alfabetoSala)) }
        @Test fun eliminaCaracteresAmbiguos() { assertEquals("ABCD", ReglasPin.normalizar("ab0 1cd", alfabetoSala)) }
    }
    @Nested @DisplayName("Comprobar si está completo")
    inner class Completo {
        @Test fun completo() { assertEquals("123456", ReglasPin.completo("123456")) }
        @ParameterizedTest @ValueSource(strings = ["", "123", "12345", "1234567", "12345A", "ABC123"])
        fun incompletoOInvalido(texto: String) { assertEquals("", ReglasPin.completo(texto)) }
        @Test fun alfabetoPropio() { assertEquals("AB23CD", ReglasPin.completo("AB23CD", alfabetoSala)); assertEquals("", ReglasPin.completo("123456", alfabetoSala)) }
    }
    @Nested @DisplayName("Mostrar el error de PIN incompleto")
    inner class Incompleto {
        @Test fun vacio() { assertFalse(ReglasPin.incompleto("")) }
        @Test fun corto() { assertTrue(ReglasPin.incompleto("123")) }
        @Test fun completoSinError() { assertFalse(ReglasPin.incompleto("123456")) }
        @Test fun conCaracterNoPermitido() { assertTrue(ReglasPin.incompleto("12345A")) }
    }
}
