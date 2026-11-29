package com.coswipe.app.domain

import com.coswipe.app.utilidades.GeneradorCodigo
/**
 * Idioma de la interfaz de la app.
 *
 * Determina si se muestran el título y la sinopsis en español
 * ([Content.title], [Content.description]) o en inglés
 * ([Content.englishTitle], [Content.englishDescription]).
 */
enum class Language { ES, EN }
/**
 * Tipo de contenido que se vota en una sala.
 *
 * También decide de qué API se obtienen las tarjetas:
 * [MOVIE] y [TV] se obtienen de TMDB, y [GAME] de IGDB.
 *
 * @property label Nombre de la categoría que se muestra en la interfaz.
 */
enum class Category(val label: String) { MOVIE("Películas"), TV("Series"), GAME("Videojuegos") }
/**
 * Fase del ciclo de vida de una sala.
 *
 * El orden normal es [LOBBY] → [VOTING] → [FINALIZED]. Desde [LOBBY] o
 * [FINALIZED], la sala puede pasar a [CLOSED].
 */
enum class Phase { LOBBY, VOTING, FINALIZED, CLOSED }

/** Voto de un participante sobre una tarjeta. */
enum class Vote { LIKE, PASS }
/**
 * Filtros que elige el anfitrión en la pantalla de configuración de la sala.
 *
 * Se traducen a parámetros de búsqueda de TMDB o IGDB para generar las tarjetas.
 * Los valores permitidos para cada categoría están en [Options].
 *
 * @property category Tipo de contenido que se va a votar.
 * @property genres Géneros elegidos. Si está vacío, no se filtra por género.
 * En videojuegos también incluye los modos de juego "Cooperativo" y "Multijugador".
 * @property platforms Plataformas elegidas (servicios de streaming o consolas).
 * Si está vacío, no se filtra por plataforma.
 */
data class Filters(val category: Category = Category.MOVIE, val genres: Set<String> = emptySet(), val platforms: Set<String> = emptySet())
/**
 * Película, serie o videojuego que se muestra en una tarjeta de swipe.
 *
 * Se crea a partir de la respuesta de TMDB o IGDB y se guarda dentro del mazo
 * de la sala en Firestore.
 *
 * @property id Identificador único con prefijo de tipo: `movie_<id>` y `tv_<id>` para TMDB,
 * `game_<id>` para IGDB.
 * @property title Título en español (en videojuegos, el nombre original de IGDB).
 * @property description Sinopsis en español (en videojuegos, el resumen de IGDB).
 * @property imageUrl URL del póster o la portada, o cadena vacía si no hay imagen.
 * @property rating Valoración media de 0 a 10, o `null` si no tiene valoraciones.
 * @property platforms Plataformas donde está disponible. En películas y series solo se rellena
 * con las plataformas filtradas en las que se puede ver por suscripción en España.
 * @property genres Géneros del contenido.
 * @property sample `true` si es contenido de ejemplo y no procede de las APIs.
 * @property englishTitle Título en inglés (solo películas y series).
 * @property englishDescription Sinopsis en inglés (solo películas y series).
 */
data class Content(
    val id: String = "", val title: String = "", val description: String = "",
    val imageUrl: String = "", val rating: Double? = null,
    val platforms: List<String> = emptyList(), val genres: List<String> = emptyList(),
    val sample: Boolean = false,
    val englishTitle: String = "", val englishDescription: String = ""
)
/**
 * Sala de votación en la que varios usuarios eligen juntos una película,
 * serie o videojuego.
 *
 * Es inmutable: cada cambio (unirse, votar, cambiar de fase…) crea una copia nueva
 * mediante [RoomLogic].
 *
 * @property code Código PIN de 6 caracteres para unirse a la sala.
 * @property hostId UID del anfitrión, el usuario que creó la sala.
 * @property members UIDs de todos los participantes, incluido el anfitrión.
 * @property filters Filtros elegidos por el anfitrión para generar las tarjetas.
 * @property phase Fase actual de la sala.
 * @property deck Mazo de tarjetas a votar. Todos los participantes lo votan en el mismo orden.
 * @property votes Votos de cada participante: UID → (ID del contenido → voto).
 * @property aliases Nombre visible de cada participante: UID → alias.
 * @property createdAt Fecha de creación en milisegundos desde 1970 (epoch).
 */
data class Room(
    val code: String, val hostId: String, val members: Set<String>,
    val filters: Filters = Filters(), val phase: Phase = Phase.LOBBY,
    val deck: List<Content> = emptyList(), val votes: Map<String, Map<String, Vote>> = emptyMap(),
    val aliases: Map<String, String> = members.associateWith { "Invitado" },
    val createdAt: Long = System.currentTimeMillis()
) {
    /**
     * Devuelve la siguiente tarjeta que le toca votar a un participante.
     *
     * @param uid UID del participante.
     * @return La primera tarjeta del mazo que aún no ha votado, o `null` si ya las ha votado todas.
     */
    fun nextFor(uid: String): Content? = deck.firstOrNull { it.id !in votes[uid].orEmpty() }
    /**
     * Indica si un participante ha votado todas las tarjetas del mazo.
     *
     * @param uid UID del participante.
     * @return `true` si hay mazo y no le quedan tarjetas pendientes.
     */
    fun finished(uid: String): Boolean = deck.isNotEmpty() && nextFor(uid) == null
    /** `true` si todos los participantes han terminado de votar. */
    val allFinished: Boolean get() = members.isNotEmpty() && members.all(::finished)
    /**
     * Primera tarjeta del mazo a la que todos los participantes han dado [Vote.LIKE],
     * o `null` si no hay ninguna. Se calcula en cualquier fase.
     */
    val unanimousMatch: Content? get() = if (members.isEmpty()) null else deck.firstOrNull { item ->
        members.all { votes[it]?.get(item.id) == Vote.LIKE }
    }
    /**
     * Resultado final de la sala: el contenido elegido por todos.
     *
     * Solo tiene valor cuando la sala está en [Phase.FINALIZED]. Antes devuelve `null`,
     * aunque ya exista coincidencia, para no desvelar el resultado durante la votación.
     */
    val match: Content? get() = if (phase == Phase.FINALIZED) unanimousMatch else null
    /** [match] en forma de lista: vacía si no hay resultado o con un único elemento. */
    val matches: List<Content> get() = listOfNotNull(match)
    /**
     * Calcula el progreso de votación de un participante.
     *
     * @param uid UID del participante.
     * @return Fracción de tarjetas votadas, de `0.0` a `1.0`. Devuelve `0.0` si no hay mazo.
     */
    fun progress(uid: String): Float = if (deck.isEmpty()) 0f else deck.count { it.id in votes[uid].orEmpty() }.toFloat() / deck.size
}
/**
 * Reglas de negocio de las salas.
 *
 * Cada función recibe la sala actual y devuelve una copia modificada, o lanza
 * [IllegalArgumentException] si la operación no está permitida. Así, las mismas reglas
 * se aplican tanto en Firebase como en el modo demo.
 *
 * Límites: 20 participantes por sala, 20 tarjetas por mazo, 10 plataformas por filtro
 * y alias de 24 caracteres como máximo.
 */
object RoomLogic {
    /**
     * Comprueba si un código PIN tiene un formato válido.
     *
     * @param pin Código a comprobar.
     * @return `true` si tiene 6 caracteres permitidos por [com.coswipe.app.utilidades.GeneradorCodigo].
     */
    fun validPin(pin: String) = GeneradorCodigo.valido(pin)
    /**
     * Genera un código PIN aleatorio de 6 caracteres.
     *
     * No comprueba si ya está en uso; de eso se encarga el repositorio.
     */
    fun newPin() = GeneradorCodigo.generar()
    /**
     * Limpia y valida el alias de un participante.
     *
     * @param value Alias introducido por el usuario.
     * @return El alias sin espacios al principio ni al final, o "Invitado" si queda vacío.
     * @throws IllegalArgumentException Si supera 24 caracteres o contiene caracteres de control.
     */
    fun alias(value: String): String = value.trim().ifBlank { "Invitado" }.also {
        require(it.length <= 24 && it.none { c -> c.isISOControl() }) { "El alias debe tener entre 1 y 24 caracteres válidos." }
    }
    /**
     * Comprueba que los filtros solo usan géneros y plataformas permitidos para su categoría.
     *
     * @param filters Filtros elegidos en la pantalla de configuración.
     * @return Los mismos filtros, si son válidos.
     * @throws IllegalArgumentException Si hay más de 10 plataformas, o alguna plataforma
     * o género no está en [Options] para esa categoría.
     */
    fun validateFilters(filters: Filters): Filters {
        require(filters.platforms.size <= 10 && filters.platforms.all { it in Options.platforms(filters.category) }) { "Plataformas no válidas." }
        require(filters.genres.all { it in Options.genres(filters.category) }) { "Géneros no válidos." }
        return filters
    }
    /**
     * Añade un participante a la sala.
     *
     * Si el usuario ya pertenece a la sala y no está cerrada, la devuelve sin cambios
     * para que pueda volver a entrar en cualquier fase.
     *
     * @param room Sala actual.
     * @param uid UID del usuario que se une.
     * @param name Alias del usuario.
     * @return La sala con el nuevo participante.
     * @throws IllegalArgumentException Si la sala no está en [Phase.LOBBY], ya tiene
     * 20 participantes o el alias no es válido.
     */
    fun join(room: Room, uid: String, name: String = "Invitado"): Room {
        if (uid in room.members && room.phase != Phase.CLOSED) return room
        require(room.phase == Phase.LOBBY) { "La votación ya ha empezado o la sala está cerrada." }
        require(room.members.size < 20) { "La sala está llena." }
        return room.copy(members = room.members + uid, aliases = room.aliases + (uid to alias(name)))
    }
    /**
     * Guarda los filtros de la sala.
     *
     * @param room Sala actual.
     * @param uid UID del usuario que hace el cambio.
     * @param filters Nuevos filtros.
     * @return La sala con los filtros actualizados.
     * @throws IllegalArgumentException Si el usuario no es el anfitrión, la sala no está
     * en [Phase.LOBBY] o los filtros no son válidos.
     */
    fun configure(room: Room, uid: String, filters: Filters): Room {
        require(uid == room.hostId && room.phase == Phase.LOBBY) { "Solo el anfitrión puede configurar una sala en espera." }
        return room.copy(filters = validateFilters(filters))
    }
    /**
     * Inicia la votación: guarda filtros y mazo, borra los votos y pasa a [Phase.VOTING].
     *
     * @param room Sala actual.
     * @param uid UID del usuario que inicia la votación.
     * @param filters Filtros con los que se generó el mazo.
     * @param deck Tarjetas obtenidas de TMDB o IGDB.
     * @return La sala en fase de votación.
     * @throws IllegalArgumentException Si el usuario no es el anfitrión, la sala no está
     * en [Phase.LOBBY], o el mazo está vacío, tiene más de 20 tarjetas o tiene IDs
     * vacíos o repetidos.
     */
    fun start(room: Room, uid: String, filters: Filters, deck: List<Content>): Room {
        val configured = configure(room, uid, filters)
        require(deck.isNotEmpty() && deck.size <= 20 && deck.map { it.id }.distinct().size == deck.size && deck.all { it.id.isNotBlank() }) { "No hay un catálogo válido." }
        return configured.copy(phase = Phase.VOTING, deck = deck, votes = emptyMap())
    }
    /**
     * Registra el voto de un participante sobre su siguiente tarjeta.
     *
     * Las tarjetas se votan en orden: solo se admite el voto de la tarjeta que
     * devuelve [Room.nextFor].
     *
     * @param room Sala actual.
     * @param uid UID del participante que vota.
     * @param contentId ID de la tarjeta votada.
     * @param vote Voto emitido.
     * @param autoFinish Si es `true`, la sala pasa sola a [Phase.FINALIZED] cuando hay
     * una coincidencia unánime. En Firebase es `false`, porque el anfitrión finaliza a mano.
     * @param finishOnExhaustion Si es `true` (y [autoFinish] también), finaliza además
     * cuando todos han votado todas las tarjetas aunque no haya coincidencia. En el modo
     * demo es `false`, porque el mazo se rellena con [replenishLocal].
     * @return La sala con el voto añadido y, si corresponde, finalizada.
     * @throws IllegalArgumentException Si la sala no está en votación, el usuario no
     * pertenece a ella o la tarjeta no es la que le toca.
     */
    fun vote(room: Room, uid: String, contentId: String, vote: Vote, autoFinish: Boolean = true, finishOnExhaustion: Boolean = true): Room {
        require(room.phase == Phase.VOTING && uid in room.members) { "No puedes votar en esta sala." }
        require(room.nextFor(uid)?.id == contentId) { "La tarjeta ya no está disponible para votar." }
        val updated = room.copy(votes = room.votes + (uid to (room.votes[uid].orEmpty() + (contentId to vote))))
        return if (autoFinish && (updated.unanimousMatch != null || (finishOnExhaustion && updated.allFinished)))
            updated.copy(phase = Phase.FINALIZED) else updated
    }
    /**
     * Sustituye el mazo por uno nuevo en una sala local (modo demo) para seguir votando
     * sin fin.
     *
     * Solo se usa cuando el único participante ha votado todo el mazo sin dar "me gusta"
     * a nada. Las salas de Firebase mantienen siempre el mismo mazo.
     *
     * @param room Sala actual.
     * @param uid UID del usuario, que debe ser el anfitrión y el único participante.
     * @param deck Nuevas tarjetas, con las mismas condiciones que en [start].
     * @return La sala con el nuevo mazo y los votos borrados.
     * @throws IllegalArgumentException Si no se cumplen esas condiciones o el mazo no es válido.
     */
    // Local-only rolling deck. Remote rooms retain the existing fixed-deck protocol.
    fun replenishLocal(room: Room, uid: String, deck: List<Content>): Room {
        require(room.phase == Phase.VOTING && room.members == setOf(uid) && room.hostId == uid && room.allFinished && room.unanimousMatch == null)
        require(deck.isNotEmpty() && deck.size <= 20 && deck.map { it.id }.distinct().size == deck.size && deck.all { it.id.isNotBlank() }) { "No hay un catálogo válido." }
        return room.copy(deck = deck, votes = emptyMap())
    }
    /**
     * Cierra la votación y pasa la sala a [Phase.FINALIZED] para mostrar el resultado.
     *
     * @param room Sala actual.
     * @param uid UID del usuario que finaliza.
     * @return La sala finalizada.
     * @throws IllegalArgumentException Si el usuario no es el anfitrión, la sala no está
     * en votación o algún participante no ha terminado de votar.
     */
    fun finalize(room: Room, uid: String): Room {
        require(uid == room.hostId && room.phase == Phase.VOTING && room.allFinished) { "Solo el anfitrión puede finalizar cuando todos hayan votado." }
        return room.copy(phase = Phase.FINALIZED)
    }
    /**
     * Saca a un participante de la sala. El efecto depende de la fase:
     * - En [Phase.LOBBY], si sale el anfitrión, la sala pasa a [Phase.CLOSED] para todos.
     * - En [Phase.LOBBY], si sale un invitado, se le quita de participantes y alias.
     * - En otras fases no cambia nada: se conservan sus votos y puede volver a entrar.
     *
     * @param room Sala actual.
     * @param uid UID del participante que sale.
     * @return La sala tras la salida.
     * @throws IllegalArgumentException Si el usuario no pertenece a la sala.
     */
    fun leave(room: Room, uid: String): Room {
        require(uid in room.members) { "No perteneces a la sala." }
        return when {
            room.phase == Phase.LOBBY && uid == room.hostId -> room.copy(phase = Phase.CLOSED)
            room.phase == Phase.LOBBY -> room.copy(members = room.members - uid, aliases = room.aliases - uid)
            else -> room // salida local: mantiene el censo de votación y permite volver con el mismo UID
        }
    }
    /**
     * Marca la sala como eliminada ([Phase.CLOSED]). En Firebase esto borra el documento.
     *
     * @param room Sala actual.
     * @param uid UID del usuario que elimina la sala.
     * @return La sala cerrada.
     * @throws IllegalArgumentException Si el usuario no es el anfitrión o la sala está
     * en mitad de la votación.
     */
    fun delete(room: Room, uid: String): Room {
        require(uid == room.hostId && room.phase in listOf(Phase.LOBBY, Phase.FINALIZED)) { "Solo el anfitrión puede eliminar una sala en espera o finalizada." }
        return room.copy(phase = Phase.CLOSED)
    }
}
/**
 * Opciones que se muestran en la pantalla de configuración de la sala.
 *
 * Son también la lista de valores válidos que comprueba [RoomLogic.validateFilters].
 * Cada opción tiene su equivalente en los IDs de TMDB o IGDB dentro de `ContentRepository`.
 */
object Options {
    val screenGenres = listOf("Acción", "Comedia", "Drama", "Terror", "Ciencia ficción", "Suspense", "Animación", "Romance")
    val gameGenres = listOf("Cooperativo", "Multijugador", "RPG", "Acción", "Shooter", "Indie", "Estrategia", "Deportes")
    val streaming = listOf("Netflix", "Prime Video", "Disney+", "Max", "Apple TV")
    val gaming = listOf("PlayStation", "Xbox", "PC", "Android", "Nintendo")
    fun genres(category: Category) = when (category) { Category.GAME -> gameGenres; Category.TV -> screenGenres.filterNot { it == "Terror" || it == "Romance" }; Category.MOVIE -> screenGenres }
    fun platforms(category: Category) = if (category == Category.GAME) gaming else streaming
}
