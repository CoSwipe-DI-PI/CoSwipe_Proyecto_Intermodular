package com.coswipe.componentes

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

@DisplayName("BarraJugador: número de jugadores")
class BarraJugadorTest {
    @Test fun inicial() { assertEquals(2, Jugadores().numero) }
    @ParameterizedTest @CsvSource("5, 5", "1, 1", "10, 10", "15, 10", "0, 1", "-3, 1")
    fun cambiar(pedido: Int, esperado: Int) { assertEquals(esperado, Jugadores().cambiar(pedido).numero) }
    @Test fun sinCambio() { assertEquals(Jugadores(), Jugadores().cambiar(2)) }
    @Test fun inmutable() { val original = Jugadores(); original.cambiar(7); assertEquals(2, original.numero) }
    @ParameterizedTest @ValueSource(ints = [0, 11, -1])
    fun numeroInvalido(numero: Int) { assertThrows<IllegalArgumentException> { Jugadores(numero) } }
    @ParameterizedTest @CsvSource("1, 1", "9, 9", "10, 10+")
    fun etiqueta(numero: Int, texto: String) { assertEquals(texto, Jugadores(numero).etiqueta()) }
}
