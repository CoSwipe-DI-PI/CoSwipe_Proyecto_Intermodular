package com.coswipe.app.domain

import com.coswipe.app.utilidades.GeneradorCodigo

enum class Language { ES, EN }
enum class Category(val label: String) { MOVIE("Películas"), TV("Series"), GAME("Videojuegos") }
enum class Phase { LOBBY, VOTING, FINALIZED, CLOSED }
enum class Vote { LIKE, PASS }
data class Filters(
    val category: Category = Category.MOVIE, val genres: Set<String> = emptySet(),
    val platforms: Set<String> = emptySet(), val jugadores: Int = 2,
    val presupuestoMinimo: Int = 20, val presupuestoMaximo: Int = 80
)
data class Content(
    val id: String = "", val title: String = "", val description: String = "",
    val imageUrl: String = "", val rating: Double? = null,
    val platforms: List<String> = emptyList(), val genres: List<String> = emptyList(),
    val sample: Boolean = false,
    val englishTitle: String = "", val englishDescription: String = ""
)
data class Room(
    val code: String, val hostId: String, val members: Set<String>,
    val filters: Filters = Filters(), val phase: Phase = Phase.LOBBY,
    val deck: List<Content> = emptyList(), val votes: Map<String, Map<String, Vote>> = emptyMap(),
    val aliases: Map<String, String> = members.associateWith { "Invitado" },
    val createdAt: Long = System.currentTimeMillis()
) {
    fun nextFor(uid: String): Content? = deck.firstOrNull { it.id !in votes[uid].orEmpty() }
    fun finished(uid: String): Boolean = deck.isNotEmpty() && nextFor(uid) == null
    val allFinished: Boolean get() = members.isNotEmpty() && members.all(::finished)
    val unanimousMatch: Content? get() = if (members.isEmpty()) null else deck.firstOrNull { item ->
        members.all { votes[it]?.get(item.id) == Vote.LIKE }
    }
    val match: Content? get() = if (phase == Phase.FINALIZED) unanimousMatch else null
    val matches: List<Content> get() = listOfNotNull(match)
    fun progress(uid: String): Float = if (deck.isEmpty()) 0f else deck.count { it.id in votes[uid].orEmpty() }.toFloat() / deck.size
}
object RoomLogic {
    fun validPin(pin: String) = GeneradorCodigo.valido(pin)
    fun newPin() = GeneradorCodigo.generar()
    fun alias(value: String): String = value.trim().ifBlank { "Invitado" }.also {
        require(it.length <= 24 && it.none { c -> c.isISOControl() }) { "El alias debe tener entre 1 y 24 caracteres válidos." }
    }
    fun validateFilters(filters: Filters): Filters {
        require(filters.platforms.size <= 10 && filters.platforms.all { it in Options.platforms(filters.category) }) { "Plataformas no válidas." }
        require(filters.genres.all { it in Options.genres(filters.category) }) { "Géneros no válidos." }
        require(filters.jugadores in 1..10) { "Número de jugadores no válido." }
        require(filters.presupuestoMinimo in 0..100 && filters.presupuestoMaximo in filters.presupuestoMinimo..100) { "Presupuesto no válido." }
        return filters
    }
    fun join(room: Room, uid: String, name: String = "Invitado"): Room {
        if (uid in room.members && room.phase != Phase.CLOSED) return room
        require(room.phase == Phase.LOBBY) { "La votación ya ha empezado o la sala está cerrada." }
        require(room.members.size < 20) { "La sala está llena." }
        return room.copy(members = room.members + uid, aliases = room.aliases + (uid to alias(name)))
    }
    fun configure(room: Room, uid: String, filters: Filters): Room {
        require(uid == room.hostId && room.phase == Phase.LOBBY) { "Solo el anfitrión puede configurar una sala en espera." }
        return room.copy(filters = validateFilters(filters))
    }
    fun start(room: Room, uid: String, filters: Filters, deck: List<Content>): Room {
        val configured = configure(room, uid, filters)
        require(deck.isNotEmpty() && deck.size <= 20 && deck.map { it.id }.distinct().size == deck.size && deck.all { it.id.isNotBlank() }) { "No hay un catálogo válido." }
        return configured.copy(phase = Phase.VOTING, deck = deck, votes = emptyMap())
    }
    fun vote(room: Room, uid: String, contentId: String, vote: Vote, autoFinish: Boolean = true, finishOnExhaustion: Boolean = true): Room {
        require(room.phase == Phase.VOTING && uid in room.members) { "No puedes votar en esta sala." }
        require(room.nextFor(uid)?.id == contentId) { "La tarjeta ya no está disponible para votar." }
        val updated = room.copy(votes = room.votes + (uid to (room.votes[uid].orEmpty() + (contentId to vote))))
        return if (autoFinish && (updated.unanimousMatch != null || (finishOnExhaustion && updated.allFinished)))
            updated.copy(phase = Phase.FINALIZED) else updated
    }
    // Local-only rolling deck. Remote rooms retain the existing fixed-deck protocol.
    fun replenishLocal(room: Room, uid: String, deck: List<Content>): Room {
        require(room.phase == Phase.VOTING && room.members == setOf(uid) && room.hostId == uid && room.allFinished && room.unanimousMatch == null)
        require(deck.isNotEmpty() && deck.size <= 20 && deck.map { it.id }.distinct().size == deck.size && deck.all { it.id.isNotBlank() }) { "No hay un catálogo válido." }
        return room.copy(deck = deck, votes = emptyMap())
    }
    fun finalize(room: Room, uid: String): Room {
        require(uid == room.hostId && room.phase == Phase.VOTING && room.allFinished) { "Solo el anfitrión puede finalizar cuando todos hayan votado." }
        return room.copy(phase = Phase.FINALIZED)
    }
    fun leave(room: Room, uid: String): Room {
        require(uid in room.members) { "No perteneces a la sala." }
        return when {
            room.phase == Phase.LOBBY && uid == room.hostId -> room.copy(phase = Phase.CLOSED)
            room.phase == Phase.LOBBY -> room.copy(members = room.members - uid, aliases = room.aliases - uid)
            else -> room // salida local: mantiene el censo de votación y permite volver con el mismo UID
        }
    }
    fun delete(room: Room, uid: String): Room {
        require(uid == room.hostId && room.phase in listOf(Phase.LOBBY, Phase.FINALIZED)) { "Solo el anfitrión puede eliminar una sala en espera o finalizada." }
        return room.copy(phase = Phase.CLOSED)
    }
}
object Options {
    val screenGenres = listOf("Acción", "Comedia", "Drama", "Terror", "Ciencia ficción", "Suspense", "Animación", "Romance")
    val gameGenres = listOf("Cooperativo", "Multijugador", "RPG", "Acción", "Shooter", "Indie", "Estrategia", "Deportes")
    val streaming = listOf("Netflix", "Prime Video", "Disney+", "Max", "Apple TV")
    val gaming = listOf("PlayStation", "Xbox", "PC", "Android", "Nintendo")
    fun genres(category: Category) = when (category) { Category.GAME -> gameGenres; Category.TV -> screenGenres.filterNot { it == "Terror" || it == "Romance" }; Category.MOVIE -> screenGenres }
    fun platforms(category: Category) = if (category == Category.GAME) gaming else streaming
}
