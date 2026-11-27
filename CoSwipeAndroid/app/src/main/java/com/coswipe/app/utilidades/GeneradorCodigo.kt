package com.coswipe.app.utilidades

import java.security.SecureRandom
import java.util.Locale

object GeneradorCodigo {
    const val CARACTERES = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private val random = SecureRandom()
    fun generar(): String = buildString { repeat(6) { append(CARACTERES[random.nextInt(CARACTERES.length)]) } }
    fun normalizar(codigo: String): String = codigo.filterNot { it.isWhitespace() }.uppercase(Locale.ROOT)
    fun valido(codigo: String): Boolean = codigo.length == 6 && codigo.all { it in CARACTERES }
}
