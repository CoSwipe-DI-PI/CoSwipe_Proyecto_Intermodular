package com.coswipe.componentes

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

@DisplayName("BotonLikeDislike: estado del voto")
class BotonLikeDislikeTest {
    @Test fun inicial() { assertNull(EstadoVoto().voto) }
    @Test fun like() { assertEquals(VotoComponente.LIKE, EstadoVoto().cambiar(VotoComponente.LIKE).voto) }
    @Test fun dislike() { assertEquals(VotoComponente.DISLIKE, EstadoVoto().cambiar(VotoComponente.DISLIKE).voto) }
    @Test fun cambiarDeVoto() { val estado = EstadoVoto().cambiar(VotoComponente.LIKE).cambiar(VotoComponente.DISLIKE); assertEquals(VotoComponente.DISLIKE, estado.voto) }
    @Test fun volverAlInicio() { assertNull(EstadoVoto(VotoComponente.LIKE).cambiar(null).voto) }
    @Test fun inmutable() { val original = EstadoVoto(); original.cambiar(VotoComponente.LIKE); assertNull(original.voto) }
    @Test fun tiposDeVoto() { assertEquals(listOf(VotoComponente.LIKE, VotoComponente.DISLIKE), VotoComponente.entries.toList()) }
}
