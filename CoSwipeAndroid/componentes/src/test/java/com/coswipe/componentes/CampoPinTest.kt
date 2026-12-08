package com.coswipe.componentes

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

/**
 * Pruebas unitarias de [ReglasPin], las reglas que aplica el componente [CampoPin].
 */
@DisplayName("CampoPin: reglas del código PIN")
class CampoPinTest {

    /** Alfabeto de los códigos de sala de CoSwipe: sin I, O, 0 ni 1. */
    private val alfabetoSala = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    @Test
    @DisplayName("Un PIN tiene 6 caracteres y por defecto solo admite números")
    fun constantes() {
        assertEquals(6, ReglasPin.LONGITUD)
        assertEquals("0123456789", ReglasPin.NUMERICO)
    }

    @Nested
    @DisplayName("Normalizar lo escrito o pegado")
    inner class Normalizar {

        @Test
        @DisplayName("Quita letras y espacios y se queda con 6 caracteres")
        fun filtraCaracteresYLimita() {
            assertEquals("123456", ReglasPin.normalizar("a1 2b345678"))
        }

        @Test
        @DisplayName("Un texto sin caracteres válidos queda vacío")
        fun sinCaracteresValidos() {
            assertEquals("", ReglasPin.normalizar("abc -"))
        }

        @Test
        @DisplayName("Un texto corto se mantiene tal cual")
        fun textoCorto() {
            assertEquals("123", ReglasPin.normalizar("123"))
        }

        @Test
        @DisplayName("Con otro alfabeto, pasa a mayúsculas")
        fun alfanumerico() {
            assertEquals("AB23CD", ReglasPin.normalizar("ab2 3cd", alfabetoSala))
        }

        @Test
        @DisplayName("Con el alfabeto de sala, elimina 0 y 1 porque no están permitidos")
        fun eliminaCaracteresAmbiguos() {
            assertEquals("ABCD", ReglasPin.normalizar("ab0 1cd", alfabetoSala))
        }
    }

    @Nested
    @DisplayName("Comprobar si está completo")
    inner class Completo {

        @Test
        @DisplayName("Seis números es un PIN completo")
        fun completo() {
            assertEquals("123456", ReglasPin.completo("123456"))
        }

        @ParameterizedTest(name = "\"{0}\" no es un PIN completo")
        @ValueSource(strings = ["", "123", "12345", "1234567", "12345A", "ABC123"])
        @DisplayName("Rechaza códigos cortos, largos o con caracteres no permitidos")
        fun incompletoOInvalido(texto: String) {
            assertEquals("", ReglasPin.completo(texto))
        }

        @Test
        @DisplayName("Con el alfabeto de sala acepta letras y rechaza el 1")
        fun alfabetoPropio() {
            assertEquals("AB23CD", ReglasPin.completo("AB23CD", alfabetoSala))
            assertEquals("", ReglasPin.completo("123456", alfabetoSala))
        }
    }

    @Nested
    @DisplayName("Mostrar el error de PIN incompleto")
    inner class Incompleto {

        @Test
        @DisplayName("Un campo vacío no muestra error")
        fun vacio() {
            assertFalse(ReglasPin.incompleto(""))
        }

        @Test
        @DisplayName("Un código empezado muestra error")
        fun corto() {
            assertTrue(ReglasPin.incompleto("123"))
        }

        @Test
        @DisplayName("Un código completo no muestra error")
        fun completoSinError() {
            assertFalse(ReglasPin.incompleto("123456"))
        }

        @Test
        @DisplayName("Seis caracteres con alguno no permitido muestra error")
        fun conCaracterNoPermitido() {
            assertTrue(ReglasPin.incompleto("12345A"))
        }
    }
}
