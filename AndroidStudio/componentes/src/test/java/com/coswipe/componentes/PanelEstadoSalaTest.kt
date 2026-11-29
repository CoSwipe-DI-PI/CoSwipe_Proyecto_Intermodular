package com.coswipe.componentes

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class PanelEstadoSalaTest {
    @Test
    fun inicial() {
        assertFalse(EstadoConexion().conectado)
    }

    @Test
    fun conectado() {
        assertTrue(EstadoConexion().cambiar(true).conectado)
    }

    @Test
    fun desconectado() {
        assertFalse(EstadoConexion(true).cambiar(false).conectado)
    }

}
