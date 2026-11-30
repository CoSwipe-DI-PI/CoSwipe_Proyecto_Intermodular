package com.coswipe.componentes

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

@DisplayName("BarraDinero: presupuesto en euros")
class BarraDineroTest {
    @Nested @DisplayName("Estado inicial y límites")
    inner class EstadoInicial {
        @Test fun valoresIniciales() { assertEquals(Presupuesto(20, 80), Presupuesto()) }
        @Test fun constantes() { assertEquals(0, Presupuesto.VALOR_MIN); assertEquals(100, Presupuesto.VALOR_MAX); assertEquals(5, Presupuesto.PASO) }
        @Test fun extremosValidos() { assertEquals(0, Presupuesto(0, 0).maximo); assertEquals(100, Presupuesto(100, 100).minimo) }
        @ParameterizedTest @CsvSource("-5, 80", "20, 110", "60, 40")
        fun rangoInvalido(minimo: Int, maximo: Int) { assertThrows<IllegalArgumentException> { Presupuesto(minimo, maximo) } }
    }
    @Nested @DisplayName("Evento: cambiar el mínimo")
    inner class CambiarMinimo {
        @Test fun cambiaMinimo() { assertEquals(Presupuesto(30, 80), Presupuesto().cambiarMinimo(30)) }
        @Test fun minimoNoSuperaMaximo() { assertEquals(80, Presupuesto().cambiarMinimo(90).minimo) }
        @Test fun minimoNoBajaDeCero() { assertEquals(0, Presupuesto().cambiarMinimo(-20).minimo) }
        @Test fun sinCambio() { assertEquals(Presupuesto(), Presupuesto().cambiarMinimo(20)) }
        @Test fun inmutable() { val original = Presupuesto(); original.cambiarMinimo(50); assertEquals(20, original.minimo) }
    }
    @Nested @DisplayName("Evento: cambiar el máximo")
    inner class CambiarMaximo {
        @Test fun cambiaMaximo() { assertEquals(Presupuesto(20, 60), Presupuesto().cambiarMaximo(60)) }
        @Test fun maximoNoBajaDeMinimo() { assertEquals(20, Presupuesto().cambiarMaximo(0).maximo) }
        @Test fun maximoNoSuperaCien() { assertEquals(100, Presupuesto().cambiarMaximo(150).maximo) }
    }
    @Nested @DisplayName("Evento: arrastrar la barra")
    inner class Arrastrar {
        @ParameterizedTest @CsvSource("24, 83, 25, 85", "0, 100, 0, 100", "2.4, 2.6, 0, 5", "-10, 120, 0, 100", "60, 40, 60, 60")
        fun desdeArrastre(min: Float, max: Float, minimoEsperado: Int, maximoEsperado: Int) { assertEquals(Presupuesto(minimoEsperado, maximoEsperado), Presupuesto.desdeArrastre(min, max)) }
    }
    @ParameterizedTest @CsvSource("0, 0 €", "35, 35 €", "95, 95 €", "100, 100+ €")
    fun etiqueta(valor: Int, texto: String) { assertEquals(texto, Presupuesto.etiqueta(valor)) }
}
