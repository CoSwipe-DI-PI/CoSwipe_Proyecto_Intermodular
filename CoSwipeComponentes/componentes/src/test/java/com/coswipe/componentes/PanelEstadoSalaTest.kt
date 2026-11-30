package com.coswipe.componentes

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

@DisplayName("PanelEstadoSala: estado de conexión")
class PanelEstadoSalaTest {
    @Test fun inicial() { assertFalse(EstadoConexion().conectado) }
    @Test fun conectado() { assertTrue(EstadoConexion().cambiar(true).conectado) }
    @Test fun desconectado() { assertFalse(EstadoConexion(true).cambiar(false).conectado) }
    @Test fun mismoValor() { assertTrue(EstadoConexion(true).cambiar(true).conectado) }
    @Test fun reconexion() { val estado = EstadoConexion().cambiar(true).cambiar(false).cambiar(true); assertTrue(estado.conectado) }
}
