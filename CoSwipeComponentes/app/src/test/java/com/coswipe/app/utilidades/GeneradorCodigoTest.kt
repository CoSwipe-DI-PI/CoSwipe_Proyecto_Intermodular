package com.coswipe.app.utilidades

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.RepeatedTest
import org.junit.jupiter.api.Test

/**
 * Pruebas unitarias de [GeneradorCodigo], que crea y valida los códigos PIN de las salas.
 */
@DisplayName("GeneradorCodigo: códigos PIN de las salas")
class GeneradorCodigoTest {

    @Test
    @DisplayName("El código generado tiene 6 caracteres")
    fun comprobarLongitud() {
        assertEquals(6, GeneradorCodigo.generar().length)
    }

    @RepeatedTest(1000, name = "Generación {currentRepetition} de {totalRepetitions}")
    @DisplayName("Todos los códigos generados son válidos")
    fun comprobarGeneracionMultiple() {
        val codigo = GeneradorCodigo.generar()
        assertTrue(codigo.all { it in GeneradorCodigo.CARACTERES })
        assertTrue(GeneradorCodigo.valido(codigo))
    }

    @Test
    @DisplayName("No usa caracteres que se confunden (0, O, 1, I)")
    fun sinCaracteresAmbiguos() {
        assertFalse(GeneradorCodigo.CARACTERES.any { it in "0O1I" })
    }

    @Test
    @DisplayName("Normalizar quita los espacios y pasa a mayúsculas")
    fun normalizar() {
        assertEquals("AB23CD", GeneradorCodigo.normalizar(" ab2 3cd "))
    }
}
