package com.coswipe.app.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ValidadorUsuarioTest {
    @Test fun nickValido() = assertTrue(ValidadorUsuario.nickValido("Pepe_99"))
    @Test fun nickCorto() = assertFalse(ValidadorUsuario.nickValido("ab"))
    @Test fun nickConEspacios() = assertFalse(ValidadorUsuario.nickValido("pepe 99"))
    @Test fun nickConTilde() = assertFalse(ValidadorUsuario.nickValido("pepé"))
    @Test fun passwordValida() = assertTrue(ValidadorUsuario.passwordValida("clave1234"))
    @Test fun passwordSinNumero() = assertFalse(ValidadorUsuario.passwordValida("soloLetras"))
    @Test fun passwordCorta() = assertFalse(ValidadorUsuario.passwordValida("a1b2"))
    @Test fun normalizar() = assertEquals("pepe_99", ValidadorUsuario.normalizar("  Pepe_99 "))
}