package com.coswipe.app.utilidades

import org.junit.Assert.*
import org.junit.Test
class GeneradorCodigoTest {
    @Test fun comprobarLongitud() { assertEquals(6, GeneradorCodigo.generar().length) }
    @Test fun comprobarCaracteresPermitidos() { assertTrue(GeneradorCodigo.generar().all { it in GeneradorCodigo.CARACTERES }) }
    @Test fun comprobarGeneracionMultiple() { repeat(1000) { assertTrue(GeneradorCodigo.valido(GeneradorCodigo.generar())) } }
}
