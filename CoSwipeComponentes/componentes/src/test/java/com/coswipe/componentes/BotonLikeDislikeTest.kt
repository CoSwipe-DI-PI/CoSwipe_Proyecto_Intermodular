package com.coswipe.componentes

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Pruebas unitarias de [EstadoVoto] y [VotoComponente], el estado del componente [BotonLikeDislike].
 */
@DisplayName("BotonLikeDislike: estado del voto")
class BotonLikeDislikeTest {

    @Test
    @DisplayName("Al principio no hay ningún voto")
    fun inicial() {
        assertNull(EstadoVoto().voto)
    }

    @Test
    @DisplayName("Evento \"Me gusta\": el estado pasa a LIKE")
    fun like() {
        assertEquals(VotoComponente.LIKE, EstadoVoto().cambiar(VotoComponente.LIKE).voto)
    }

    @Test
    @DisplayName("Evento \"Pasar\": el estado pasa a DISLIKE")
    fun dislike() {
        assertEquals(VotoComponente.DISLIKE, EstadoVoto().cambiar(VotoComponente.DISLIKE).voto)
    }

    @Test
    @DisplayName("Un voto nuevo sustituye al anterior")
    fun cambiarDeVoto() {
        val estado = EstadoVoto().cambiar(VotoComponente.LIKE).cambiar(VotoComponente.DISLIKE)
        assertEquals(VotoComponente.DISLIKE, estado.voto)
    }

    @Test
    @DisplayName("Se puede volver al estado inicial sin voto")
    fun volverAlInicio() {
        assertNull(EstadoVoto(VotoComponente.LIKE).cambiar(null).voto)
    }

    @Test
    @DisplayName("El estado original no se modifica (es inmutable)")
    fun inmutable() {
        val original = EstadoVoto()
        original.cambiar(VotoComponente.LIKE)
        assertNull(original.voto)
    }

    @Test
    @DisplayName("Solo existen dos tipos de voto: LIKE y DISLIKE")
    fun tiposDeVoto() {
        assertEquals(listOf(VotoComponente.LIKE, VotoComponente.DISLIKE), VotoComponente.entries.toList())
    }
}
