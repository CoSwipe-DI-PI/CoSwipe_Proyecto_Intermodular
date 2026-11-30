package com.coswipe.app.utilidades
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.RepeatedTest
import org.junit.jupiter.api.Test
@DisplayName("GeneradorCodigo: códigos PIN de las salas")
class GeneradorCodigoTest {
    @Test fun comprobarLongitud() { assertEquals(6, GeneradorCodigo.generar().length) }
    @RepeatedTest(1000, name = "Generación {currentRepetition} de {totalRepetitions}")
    fun comprobarGeneracionMultiple() { val codigo = GeneradorCodigo.generar(); assertTrue(codigo.all { it in GeneradorCodigo.CARACTERES }); assertTrue(GeneradorCodigo.valido(codigo)) }
    @Test fun sinCaracteresAmbiguos() { assertFalse(GeneradorCodigo.CARACTERES.any { it in "0O1I" }) }
    @Test fun normalizar() { assertEquals("AB23CD", GeneradorCodigo.normalizar(" ab2 3cd ")) }
}
