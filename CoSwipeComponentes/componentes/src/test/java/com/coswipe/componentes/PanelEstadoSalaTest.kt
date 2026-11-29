package com.coswipe.componentes

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Pruebas unitarias de [EstadoConexion], el estado del componente [PanelEstadoSala].
 */
@DisplayName("PanelEstadoSala: estado de conexión")
class PanelEstadoSalaTest {

    @Test
    @DisplayName("Al principio la sala está desconectada")
    fun inicial() {
        assertFalse(EstadoConexion().conectado)
    }

    @Test
    @DisplayName("Evento: se conecta")
    fun conectado() {
        assertTrue(EstadoConexion().cambiar(true).conectado)
    }

    @Test
    @DisplayName("Evento: se pierde la conexión")
    fun desconectado() {
        assertFalse(EstadoConexion(true).cambiar(false).conectado)
    }

    @Test
    @DisplayName("Recibir el mismo valor no cambia el estado")
    fun mismoValor() {
        assertTrue(EstadoConexion(true).cambiar(true).conectado)
    }

    @Test
    @DisplayName("Puede reconectarse después de perder la conexión")
    fun reconexion() {
        val estado = EstadoConexion().cambiar(true).cambiar(false).cambiar(true)
        assertTrue(estado.conectado)
    }
}
