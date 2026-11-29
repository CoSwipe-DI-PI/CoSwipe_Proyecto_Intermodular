package com.coswipe.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import com.coswipe.app.domain.Language
import com.coswipe.app.domain.Category

/**
 * Idioma actual de la interfaz, accesible desde cualquier pantalla sin pasarlo como parámetro.
 * Por defecto, español.
 */
val LocalLanguage = staticCompositionLocalOf { Language.ES }

/** Función para cambiar el idioma de la interfaz, accesible desde cualquier pantalla. */
val LocalSetLanguage = staticCompositionLocalOf<(Language) -> Unit> { {} }

/**
 * Devuelve el texto en el idioma actual de la interfaz.
 *
 * Ejemplo: `tr("Salir", "Exit")`.
 *
 * @param es Texto en español.
 * @param en Texto en inglés.
 * @return El texto que corresponde al idioma actual.
 */
@Composable fun tr(es: String, en: String): String = if (LocalLanguage.current == Language.EN) en else es

/**
 * Devuelve el nombre de una categoría traducido al idioma actual.
 *
 * @param category Categoría de contenido.
 * @return Por ejemplo, "Películas" o "Movies".
 */
@Composable fun categoryLabel(category: Category): String = when (category) {
    Category.MOVIE -> tr("Películas", "Movies")
    Category.TV -> tr("Series", "TV shows")
    Category.GAME -> tr("Videojuegos", "Video games")
}

/** Traducción al inglés de los géneros y modos de juego que no se escriben igual en los dos idiomas. */
private val genres = mapOf("Acción" to "Action", "Comedia" to "Comedy", "Terror" to "Horror", "Ciencia ficción" to "Sci-fi", "Suspense" to "Thriller", "Animación" to "Animation", "Romance" to "Romance", "Cooperativo" to "Co-op", "Multijugador" to "Multiplayer", "Estrategia" to "Strategy", "Deportes" to "Sports")

/**
 * Traduce el nombre de un género o una plataforma al idioma actual.
 *
 * Los valores se guardan en español. Las plataformas no se traducen porque son nombres propios.
 *
 * @param value Valor en español, tal como aparece en `Options`.
 * @return El valor traducido, o el original si no tiene traducción.
 */
@Composable fun optionLabel(value: String): String = if (LocalLanguage.current == Language.EN) genres[value] ?: value else value

/** Traducción al inglés de los mensajes de error que lanza la app (en español). */
private val errors = mapOf(
    "No existe esa sala de demostración." to "No room with that code exists on this device.",
    "Sala no encontrada." to "Room not found.",
    "El catálogo no pudo avanzar." to "The catalog could not advance.",
    "No hay sala activa." to "No active room.",
    "Introduce los seis caracteres del código (sin I, O, 0 ni 1)." to "Enter the six characters of the code (without I, O, 0 or 1).",
    "Introduce un código válido de seis caracteres." to "Enter a valid six-character code.",
    "No hay resultados para esa combinación. Cambia los filtros." to "No results for these filters. Try different filters.",
    "Configura TMDB_TOKEN en local.properties." to "Set TMDB_TOKEN in local.properties.",
    "Configura IGDB_CLIENT_ID e IGDB_TOKEN en local.properties." to "Set IGDB_CLIENT_ID and IGDB_TOKEN in local.properties.",
    "TMDB no tiene esos géneros exactos para series. Usa otros filtros." to "TMDB does not offer those exact TV genres. Try different filters.",
    "El alias debe tener entre 1 y 24 caracteres válidos." to "The nickname must have 1 to 24 valid characters.",
    "Número de jugadores no válido." to "Invalid player count.",
    "Presupuesto no válido." to "Invalid budget.",
    "Plataformas no válidas." to "Invalid platforms.", "Géneros no válidos." to "Invalid genres.",
    "La votación ya ha empezado o la sala está cerrada." to "Voting has started or the room is closed.",
    "La sala está llena." to "The room is full.",
    "Solo el anfitrión puede configurar una sala en espera." to "Only the host can configure a waiting room.",
    "No hay un catálogo válido." to "No valid catalog is available.",
    "No puedes votar en esta sala." to "You cannot vote in this room.",
    "La tarjeta ya no está disponible para votar." to "This card is no longer available to vote on.",
    "Solo el anfitrión puede finalizar cuando todos hayan votado." to "Only the host can finish after everyone votes.",
    "No perteneces a la sala." to "You are not a member of this room.",
    "Solo el anfitrión puede eliminar una sala en espera o finalizada." to "Only the host can delete a waiting or finished room.",
    "Firebase no está configurado." to "Firebase is not configured.",
    "No se pudo iniciar la sesión anónima." to "Anonymous sign-in failed.",
    "No se pudo generar un código libre." to "Could not generate a free room code.",
    "La sala no existe." to "The room does not exist.",
    "Categoría inválida." to "Invalid category.", "Estado inválido." to "Invalid status.", "Sala inválida." to "Invalid room.", "Fecha inválida." to "Invalid date."
)

/**
 * Convierte un mensaje de error de la app en un texto para mostrar al usuario en su idioma.
 *
 * - Los errores HTTP de TMDB o IGDB se muestran con un mensaje sobre la conexión y las credenciales.
 * - Los errores conocidos se traducen con la tabla [errors].
 * - Cualquier otro error se sustituye por un mensaje genérico, para no mostrar detalles técnicos.
 *
 * @param value Mensaje original de la excepción.
 * @return Mensaje para mostrar en el diálogo de error.
 */
@Composable fun errorLabel(value: String): String {
    val en = LocalLanguage.current == Language.EN
    val http = Regex("HTTP (\\d{3})").find(value)?.groupValues?.get(1)
    if (http != null) return if (en) "The catalog returned HTTP $http. Check the connection and credentials." else "El catálogo respondió con HTTP $http. Revisa la conexión y las credenciales."
    if (value in errors) return if (en) errors.getValue(value) else value
    return if (en) "An unexpected error occurred. Check the connection and try again." else "Se ha producido un error. Comprueba la conexión y vuelve a intentarlo."
}
