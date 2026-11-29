package com.coswipe.componentes

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

/**
 * Pruebas unitarias de [Presupuesto], el estado del componente [BarraDinero].
 */
@DisplayName("BarraDinero: presupuesto en euros")
class BarraDineroTest {

    @Nested
    @DisplayName("Estado inicial y límites")
    inner class EstadoInicial {

        @Test
        @DisplayName("Por defecto el rango va de 20 € a 80 €")
        fun valoresIniciales() {
            assertEquals(Presupuesto(20, 80), Presupuesto())
        }

        @Test
        @DisplayName("Los límites son de 0 € a 100 € en pasos de 5 €")
        fun constantes() {
            assertEquals(0, Presupuesto.VALOR_MIN)
            assertEquals(100, Presupuesto.VALOR_MAX)
            assertEquals(5, Presupuesto.PASO)
        }

        @Test
        @DisplayName("Se puede crear un rango de un solo valor en los extremos")
        fun extremosValidos() {
            assertEquals(0, Presupuesto(0, 0).maximo)
            assertEquals(100, Presupuesto(100, 100).minimo)
        }

        @ParameterizedTest(name = "Presupuesto({0}, {1}) no es válido")
        @CsvSource("-5, 80", "20, 110", "60, 40")
        @DisplayName("No se puede crear un rango fuera de límites o invertido")
        fun rangoInvalido(minimo: Int, maximo: Int) {
            assertThrows<IllegalArgumentException> { Presupuesto(minimo, maximo) }
        }
    }

    @Nested
    @DisplayName("Evento: cambiar el mínimo")
    inner class CambiarMinimo {

        @Test
        @DisplayName("Cambia el mínimo y mantiene el máximo")
        fun cambiaMinimo() {
            assertEquals(Presupuesto(30, 80), Presupuesto().cambiarMinimo(30))
        }

        @Test
        @DisplayName("El mínimo no puede superar al máximo")
        fun minimoNoSuperaMaximo() {
            assertEquals(80, Presupuesto().cambiarMinimo(90).minimo)
        }

        @Test
        @DisplayName("El mínimo no puede bajar de 0 €")
        fun minimoNoBajaDeCero() {
            assertEquals(0, Presupuesto().cambiarMinimo(-20).minimo)
        }

        @Test
        @DisplayName("Poner el mismo valor no cambia el estado")
        fun sinCambio() {
            assertEquals(Presupuesto(), Presupuesto().cambiarMinimo(20))
        }

        @Test
        @DisplayName("El estado original no se modifica (es inmutable)")
        fun inmutable() {
            val original = Presupuesto()
            original.cambiarMinimo(50)
            assertEquals(20, original.minimo)
        }
    }

    @Nested
    @DisplayName("Evento: cambiar el máximo")
    inner class CambiarMaximo {

        @Test
        @DisplayName("Cambia el máximo y mantiene el mínimo")
        fun cambiaMaximo() {
            assertEquals(Presupuesto(20, 60), Presupuesto().cambiarMaximo(60))
        }

        @Test
        @DisplayName("El máximo no puede bajar del mínimo")
        fun maximoNoBajaDeMinimo() {
            assertEquals(20, Presupuesto().cambiarMaximo(0).maximo)
        }

        @Test
        @DisplayName("El máximo no puede superar 100 €")
        fun maximoNoSuperaCien() {
            assertEquals(100, Presupuesto().cambiarMaximo(150).maximo)
        }
    }

    @Nested
    @DisplayName("Evento: arrastrar la barra")
    inner class Arrastrar {

        @ParameterizedTest(name = "Arrastrar a {0}..{1} da {2}..{3}")
        @CsvSource("24, 83, 25, 85", "0, 100, 0, 100", "2.4, 2.6, 0, 5", "-10, 120, 0, 100", "60, 40, 60, 60")
        @DisplayName("Redondea a múltiplos de 5 y respeta los límites")
        fun desdeArrastre(min: Float, max: Float, minimoEsperado: Int, maximoEsperado: Int) {
            assertEquals(Presupuesto(minimoEsperado, maximoEsperado), Presupuesto.desdeArrastre(min, max))
        }
    }

    @ParameterizedTest(name = "{0} se muestra como \"{1}\"")
    @CsvSource("0, 0 €", "35, 35 €", "95, 95 €", "100, 100+ €")
    @DisplayName("Etiqueta de cada valor; 100 se muestra como 100+")
    fun etiqueta(valor: Int, texto: String) {
        assertEquals(texto, Presupuesto.etiqueta(valor))
    }
}
