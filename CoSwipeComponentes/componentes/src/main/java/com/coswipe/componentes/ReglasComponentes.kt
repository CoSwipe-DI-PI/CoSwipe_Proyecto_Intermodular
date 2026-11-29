package com.coswipe.componentes

import java.util.Locale
import kotlin.math.roundToInt

/**
 * Rango de presupuesto en euros que se elige con [BarraDinero].
 *
 * Es inmutable: para cambiarlo se crea una copia con [cambiarMinimo] o [cambiarMaximo].
 * Los límites (0 a 100 €) son los mismos que en la versión de escritorio de CoSwipe.
 *
 * @property minimo Precio mínimo en euros, de 0 a 100. Por defecto, 20.
 * @property maximo Precio máximo en euros, de [minimo] a 100. El valor 100 significa "100 € o más". Por defecto, 80.
 * @throws IllegalArgumentException Si algún valor está fuera de 0..100 o el mínimo es mayor que el máximo.
 */
data class Presupuesto(val minimo: Int = 20, val maximo: Int = 80) {
    init {
        require(minimo in 0..100 && maximo in minimo..100)
    }

    /**
     * Devuelve un presupuesto con un nuevo mínimo.
     *
     * Si el valor se sale de los límites, se ajusta: nunca baja de 0 ni supera el máximo actual.
     *
     * @param nuevo Nuevo precio mínimo en euros.
     * @return Un presupuesto nuevo con el mínimo ajustado y el mismo máximo.
     */
    fun cambiarMinimo(nuevo: Int): Presupuesto {
        val valor = nuevo.coerceIn(0, maximo)
        return Presupuesto(valor, maximo)
    }

    /**
     * Devuelve un presupuesto con un nuevo máximo.
     *
     * Si el valor se sale de los límites, se ajusta: nunca baja del mínimo actual ni supera 100.
     *
     * @param nuevo Nuevo precio máximo en euros.
     * @return Un presupuesto nuevo con el mismo mínimo y el máximo ajustado.
     */
    fun cambiarMaximo(nuevo: Int): Presupuesto {
        val valor = nuevo.coerceIn(minimo, 100)
        return Presupuesto(minimo, valor)
    }

    /** Constantes y utilidades para crear y mostrar presupuestos. */
    companion object {
        /** Valor mínimo posible del presupuesto, en euros. */
        const val VALOR_MIN = 0

        /** Valor máximo posible del presupuesto, en euros. Se muestra como "100+ €". */
        const val VALOR_MAX = 100

        /** Salto entre valores de la barra, en euros. */
        const val PASO = 5

        /**
         * Crea un presupuesto a partir de la posición de la barra al arrastrarla.
         *
         * Redondea cada valor al múltiplo de [PASO] más cercano y lo ajusta a los límites,
         * de modo que el mínimo nunca supere al máximo.
         *
         * @param min Posición del extremo izquierdo de la barra (puede tener decimales).
         * @param max Posición del extremo derecho de la barra (puede tener decimales).
         * @return El presupuesto redondeado, por ejemplo `desdeArrastre(24f, 83f)` → 25..85.
         */
        fun desdeArrastre(min: Float, max: Float): Presupuesto {
            val minimo = ((min / PASO).roundToInt() * PASO).coerceIn(0, 100)
            val maximo = ((max / PASO).roundToInt() * PASO).coerceIn(minimo, 100)
            return Presupuesto(minimo, maximo)
        }

        /**
         * Convierte un valor en euros en el texto que se muestra al usuario.
         *
         * @param valor Valor en euros.
         * @return Por ejemplo, "35 €", o "100+ €" si el valor es el máximo.
         */
        fun etiqueta(valor: Int): String {
            if (valor == VALOR_MAX) {
                return "100+ €"
            }
            return "$valor €"
        }
    }
}

/**
 * Número de jugadores que se elige con [BarraJugador].
 *
 * Es inmutable: para cambiarlo se crea una copia con [cambiar].
 *
 * @property numero Número de jugadores, de 1 a 10. El valor 10 significa "10 o más". Por defecto, 2.
 * @throws IllegalArgumentException Si el número está fuera de 1..10.
 */
data class Jugadores(val numero: Int = 2) {
    init {
        require(numero in 1..10)
    }

    /**
     * Devuelve un nuevo número de jugadores, ajustado al rango de 1 a 10.
     *
     * @param nuevo Número deseado. Si es menor que 1 se usa 1; si es mayor que 10, se usa 10.
     * @return Un objeto nuevo con el número ajustado.
     */
    fun cambiar(nuevo: Int): Jugadores {
        return Jugadores(nuevo.coerceIn(1, 10))
    }

    /**
     * Texto del número de jugadores que se muestra al usuario.
     *
     * @return El número como texto, o "10+" si es el máximo.
     */
    fun etiqueta(): String {
        if (numero == 10) {
            return "10+"
        }
        return numero.toString()
    }
}

/**
 * Reglas para validar el código PIN que se escribe en [CampoPin].
 *
 * Funcionan igual para lo que se escribe tecla a tecla, con teclado físico o pegando un texto.
 * Todas las funciones admiten un alfabeto propio en `caracteres`; por defecto, solo números.
 */
object ReglasPin {
    /** Alfabeto por defecto: solo los dígitos del 0 al 9. */
    const val NUMERICO = "0123456789"

    /** Número de caracteres que tiene un PIN completo. */
    const val LONGITUD = 6

    /**
     * Limpia un texto para convertirlo en un PIN.
     *
     * Lo pasa a mayúsculas, elimina los caracteres que no están en [caracteres]
     * (espacios, símbolos, letras no permitidas…) y se queda con los 6 primeros.
     *
     * @param texto Texto escrito o pegado por el usuario.
     * @param caracteres Caracteres permitidos.
     * @return El PIN limpio, por ejemplo `"a1 2b345678"` → `"123456"`. Puede tener menos de 6 caracteres.
     */
    fun normalizar(texto: String, caracteres: String = NUMERICO): String {
        val resultado = StringBuilder()
        for (letra in texto.uppercase(Locale.ROOT)) {
            if (letra in caracteres && resultado.length < LONGITUD) {
                resultado.append(letra)
            }
        }
        return resultado.toString()
    }

    /**
     * Comprueba si un texto es un PIN completo y válido.
     *
     * @param texto PIN a comprobar.
     * @param caracteres Caracteres permitidos.
     * @return El mismo texto si tiene exactamente 6 caracteres permitidos, o una cadena vacía si no.
     */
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

    /**
     * Indica si el usuario ha empezado a escribir un PIN pero todavía no es válido.
     *
     * Se usa para mostrar el campo en rojo. Un campo vacío no se considera incompleto,
     * para no mostrar el error antes de que el usuario empiece a escribir.
     *
     * @param texto PIN escrito hasta el momento.
     * @param caracteres Caracteres permitidos.
     * @return `true` si el texto no está vacío y no es un PIN completo.
     */
    fun incompleto(texto: String, caracteres: String = NUMERICO): Boolean {
        return texto.isNotEmpty() && completo(texto, caracteres).isEmpty()
    }
}

/**
 * Voto emitido con [BotonLikeDislike].
 *
 * Es propio de la librería de componentes para no depender del modelo de la app;
 * la app lo traduce a su propio tipo de voto.
 */
enum class VotoComponente { LIKE, DISLIKE }

/**
 * Último voto pulsado en [BotonLikeDislike].
 *
 * @property voto Último voto, o `null` si todavía no se ha pulsado ningún botón.
 */
data class EstadoVoto(val voto: VotoComponente? = null) {
    /**
     * Devuelve el estado con un nuevo voto.
     *
     * @param nuevo Voto pulsado, o `null` para volver al estado inicial.
     * @return Un estado nuevo con ese voto.
     */
    fun cambiar(nuevo: VotoComponente?): EstadoVoto {
        return EstadoVoto(nuevo)
    }
}

/**
 * Número de participantes que muestra [IndicadorParticipantesSala].
 *
 * @property numero Número de participantes. Nunca es negativo. Por defecto, 0.
 * @throws IllegalArgumentException Si se crea con un número negativo.
 */
data class EstadoParticipantes(val numero: Int = 0) {
    init {
        require(numero >= 0)
    }

    /**
     * Devuelve el estado con un nuevo número de participantes.
     *
     * @param nuevo Número de participantes recibido.
     * @return Un estado nuevo con ese número, o el mismo estado si el número es negativo.
     */
    fun cambiar(nuevo: Int): EstadoParticipantes {
        if (nuevo >= 0) {
            return EstadoParticipantes(nuevo)
        }
        return this
    }
}

/**
 * Estado de conexión que muestra [PanelEstadoSala].
 *
 * @property conectado `true` si la sala está conectada. Por defecto, `false`.
 */
data class EstadoConexion(val conectado: Boolean = false) {
    /**
     * Devuelve el estado con un nuevo valor de conexión.
     *
     * @param nuevo `true` si hay conexión.
     * @return Un estado nuevo con ese valor.
     */
    fun cambiar(nuevo: Boolean): EstadoConexion {
        return EstadoConexion(nuevo)
    }
}
