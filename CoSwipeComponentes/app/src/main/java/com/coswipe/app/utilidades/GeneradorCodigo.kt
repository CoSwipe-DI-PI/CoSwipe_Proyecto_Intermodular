package com.coswipe.app.utilidades

import java.security.SecureRandom
import java.util.Locale

/**
 * Genera y valida los códigos PIN con los que los usuarios se unen a una sala.
 *
 * Los códigos tienen 6 caracteres de un alfabeto sin caracteres que se confunden
 * al leerlos o dictarlos (no incluye `I`, `O`, `0` ni `1`).
 * Con 32 caracteres posibles hay más de mil millones de combinaciones.
 */
object GeneradorCodigo {
    /** Caracteres permitidos en un código: letras mayúsculas y números, sin I, O, 0 ni 1. */
    const val CARACTERES = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    /** Generador aleatorio seguro, para que los códigos no se puedan predecir. */
    private val random = SecureRandom()

    /**
     * Genera un código aleatorio de 6 caracteres.
     *
     * No comprueba si ya está en uso: de eso se encarga el repositorio al crear la sala.
     *
     * @return Un código nuevo, por ejemplo `"K7MQ2X"`.
     */
    fun generar(): String = buildString { repeat(6) { append(CARACTERES[random.nextInt(CARACTERES.length)]) } }

    /**
     * Limpia un código escrito por el usuario: quita los espacios y lo pasa a mayúsculas.
     *
     * Por ejemplo, `" k7m q2x "` se convierte en `"K7MQ2X"`. No comprueba si es válido.
     *
     * @param codigo Código tal como lo escribió el usuario.
     * @return El código normalizado.
     */
    fun normalizar(codigo: String): String = codigo.filterNot { it.isWhitespace() }.uppercase(Locale.ROOT)

    /**
     * Comprueba si un código tiene el formato correcto.
     *
     * Debe llamarse después de [normalizar], porque no acepta minúsculas ni espacios.
     *
     * @param codigo Código a comprobar.
     * @return `true` si tiene exactamente 6 caracteres y todos están en [CARACTERES].
     */
    fun valido(codigo: String): Boolean = codigo.length == 6 && codigo.all { it in CARACTERES }
}
