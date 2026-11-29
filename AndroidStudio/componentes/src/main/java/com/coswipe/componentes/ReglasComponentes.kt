package com.coswipe.componentes

import java.util.Locale
import kotlin.math.roundToInt

/** Valores del presupuesto, con límites iguales a los de escritorio. */
data class Presupuesto(val minimo: Int = 20, val maximo: Int = 80) {
    init {
        require(minimo in 0..100 && maximo in minimo..100)
    }

    fun cambiarMinimo(nuevo: Int): Presupuesto {
        val valor = nuevo.coerceIn(0, maximo)
        return Presupuesto(valor, maximo)
    }

    fun cambiarMaximo(nuevo: Int): Presupuesto {
        val valor = nuevo.coerceIn(minimo, 100)
        return Presupuesto(minimo, valor)
    }

    companion object {
        const val VALOR_MIN = 0
        const val VALOR_MAX = 100
        const val PASO = 5

        fun desdeArrastre(min: Float, max: Float): Presupuesto {
            val minimo = ((min / PASO).roundToInt() * PASO).coerceIn(0, 100)
            val maximo = ((max / PASO).roundToInt() * PASO).coerceIn(minimo, 100)
            return Presupuesto(minimo, maximo)
        }

        fun etiqueta(valor: Int): String {
            if (valor == VALOR_MAX) {
                return "100+ €"
            }
            return "$valor €"
        }
    }
}

data class Jugadores(val numero: Int = 2) {
    init {
        require(numero in 1..10)
    }

    fun cambiar(nuevo: Int): Jugadores {
        return Jugadores(nuevo.coerceIn(1, 10))
    }

    fun etiqueta(): String {
        if (numero == 10) {
            return "10+"
        }
        return numero.toString()
    }
}

/** Valida tanto lo escrito como lo pegado en el campo. */
object ReglasPin {
    const val NUMERICO = "0123456789"
    const val LONGITUD = 6

    fun normalizar(texto: String, caracteres: String = NUMERICO): String {
        val resultado = StringBuilder()
        for (letra in texto.uppercase(Locale.ROOT)) {
            if (letra in caracteres && resultado.length < LONGITUD) {
                resultado.append(letra)
            }
        }
        return resultado.toString()
    }

    fun completo(texto: String, caracteres: String = NUMERICO): String {
        if (texto.length != LONGITUD) {
            return ""
        }
        for (letra in texto) {
            if (letra !in caracteres) {
                return ""
            }
        }
        return texto
    }

    fun incompleto(texto: String, caracteres: String = NUMERICO): Boolean {
        return texto.isNotEmpty() && completo(texto, caracteres).isEmpty()
    }
}

enum class VotoComponente { LIKE, DISLIKE }

data class EstadoVoto(val voto: VotoComponente? = null) {
    fun cambiar(nuevo: VotoComponente?): EstadoVoto {
        return EstadoVoto(nuevo)
    }
}

data class EstadoParticipantes(val numero: Int = 0) {
    init {
        require(numero >= 0)
    }

    fun cambiar(nuevo: Int): EstadoParticipantes {
        if (nuevo >= 0) {
            return EstadoParticipantes(nuevo)
        }
        return this
    }
}

data class EstadoConexion(val conectado: Boolean = false) {
    fun cambiar(nuevo: Boolean): EstadoConexion {
        return EstadoConexion(nuevo)
    }
}
