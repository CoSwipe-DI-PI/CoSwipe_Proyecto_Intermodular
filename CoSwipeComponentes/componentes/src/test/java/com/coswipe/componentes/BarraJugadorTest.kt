package com.coswipe.componentes

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

/**
 * Pruebas unitarias de [Jugadores], el estado del componente [BarraJugador].
 */
@DisplayName("BarraJugador: número de jugadores")
class BarraJugadorTest {

    @Test
    @DisplayName("Por defecto hay 2 jugadores")
    fun inicial() {
        assertEquals(2, Jugadores().numero)
    }

    @ParameterizedTest(name = "Pedir {0} jugadores da {1}")
    @CsvSource("5, 5", "1, 1", "10, 10", "15, 10", "0, 1", "-3, 1")
    @DisplayName("Evento cambiar: ajusta el valor al rango de 1 a 10")
    fun cambiar(pedido: Int, esperado: Int) {
        assertEquals(esperado, Jugadores().cambiar(pedido).numero)
    }

    @Test
    @DisplayName("Poner el mismo valor no cambia el estado")
    fun sinCambio() {
        assertEquals(Jugadores(), Jugadores().cambiar(2))
    }

    @Test
    @DisplayName("El estado original no se modifica (es inmutable)")
    fun inmutable() {
        val original = Jugadores()
        original.cambiar(7)
        assertEquals(2, original.numero)
    }

    @ParameterizedTest(name = "Jugadores({0}) no es válido")
    @ValueSource(ints = [0, 11, -1])
    @DisplayName("No se puede crear con un número fuera de 1..10")
    fun numeroInvalido(numero: Int) {
        assertThrows<IllegalArgumentException> { Jugadores(numero) }
    }

    @ParameterizedTest(name = "{0} jugadores se muestra como \"{1}\"")
    @CsvSource("1, 1", "9, 9", "10, 10+")
    @DisplayName("Etiqueta del número; 10 se muestra como 10+")
    fun etiqueta(numero: Int, texto: String) {
        assertEquals(texto, Jugadores(numero).etiqueta())
    }
}
