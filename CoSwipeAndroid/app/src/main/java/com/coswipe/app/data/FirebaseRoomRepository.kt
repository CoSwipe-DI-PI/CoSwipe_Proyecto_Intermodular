package com.coswipe.app.data

import android.content.Context
import com.coswipe.app.domain.*
import com.coswipe.app.firebase.FirebaseService
import com.coswipe.app.servicio.SalaService
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

fun firebaseRepository(context: Context): RoomRepository? = FirebaseService.from(context)?.let { SalaService(FirebaseRoomRepository(it)) }

class FirebaseRoomRepository(private val service: FirebaseService) : RoomRepository {
    private val db = service.db
    private fun ref(code: String) = db.collection("salas").document(code)
    override suspend fun userId() = service.autenticar()
    override suspend fun create(alias: String): Room {
        val uid = userId()
        var denied: FirebaseFirestoreException? = null
        repeat(5) {
            val code = RoomLogic.newPin(); val document = ref(code)
            try {
                val result = db.runTransaction { tx ->
                    if (tx.get(document).exists()) null else Room(code, uid, setOf(uid), aliases = mapOf(uid to RoomLogic.alias(alias))).also { tx.set(document, it.toMap()) }
                }.await()
                if (result != null) return result
            } catch (e: FirebaseFirestoreException) {
                // A code may already belong to an active room that this user cannot read.
                if (e.code != FirebaseFirestoreException.Code.PERMISSION_DENIED) throw e
                denied = e
            }
        }
        denied?.let { throw it }
        error("No se pudo generar un código libre.")
    }
    override suspend fun get(code: String): Room? {
        userId(); val snapshot = ref(code).get(Source.SERVER).await()
        return if (snapshot.exists()) snapshot.toRoom() else null
    }
    private suspend fun change(code: String, action: (Room, String) -> Room): Room {
        val uid = userId(); val document = ref(code)
        return db.runTransaction { tx ->
            val before = tx.get(document).toRoom(); val after = action(before, uid)
            if (after != before) {
                if (after.phase == Phase.CLOSED) tx.delete(document) else tx.set(document, after.toMap())
            }
            after
        }.await()
    }
    override suspend fun join(code: String, alias: String) = change(code) { room, uid -> RoomLogic.join(room, uid, alias) }
    override fun observe(code: String) = callbackFlow {
        val registration = ref(code).addSnapshotListener { snapshot, error ->
            if (error != null) close(error)
            else if (snapshot != null) {
                if (snapshot.exists()) runCatching { snapshot.toRoom() }.onSuccess { trySend(it) }.onFailure { close(it) }
                else if (!snapshot.metadata.isFromCache) trySend(Room(code, "", emptySet(), phase = Phase.CLOSED))
            }
        }
        awaitClose { registration.remove() }
    }
    override suspend fun configure(code: String, filters: Filters) { change(code) { r, u -> RoomLogic.configure(r, u, filters) } }
    override suspend fun start(code: String, filters: Filters, deck: List<Content>) { change(code) { r, u -> RoomLogic.start(r, u, filters, deck) } }
    override suspend fun vote(code: String, contentId: String, vote: Vote) { change(code) { r, u -> RoomLogic.vote(r, u, contentId, vote, autoFinish = false) } }
    override suspend fun finalize(code: String) { change(code) { r, u -> RoomLogic.finalize(r, u) } }
    override suspend fun delete(code: String) { change(code) { r, u -> RoomLogic.delete(r, u) } }
    override suspend fun leave(code: String) { change(code) { r, u -> RoomLogic.leave(r, u) } }
}

private fun Room.toMap(): Map<String, Any> = mapOf(
    "codigo" to code, "anfitrionId" to hostId, "fechaCreacion" to createdAt,
    "participantes" to aliases, "estado" to when (phase) { Phase.LOBBY -> "ESPERANDO"; Phase.VOTING -> "VOTACION"; Phase.FINALIZED -> "FINALIZADA"; Phase.CLOSED -> error("No se guarda una sala eliminada") },
    "tipoContenido" to when (filters.category) { Category.MOVIE -> "PELICULA"; Category.TV -> "SERIE"; Category.GAME -> "VIDEOJUEGO" },
    "generos" to filters.genres.toList(), "plataformas" to filters.platforms.toList(),
    "tarjetas" to deck.map { c -> mapOf("id" to c.id, "title" to c.title, "description" to c.description, "imageUrl" to c.imageUrl, "rating" to c.rating, "platforms" to c.platforms, "genres" to c.genres, "sample" to c.sample, "englishTitle" to c.englishTitle, "englishDescription" to c.englishDescription) },
    "tarjetaIds" to deck.map { it.id }, "votos" to votes.mapValues { (_, choices) -> choices.mapValues { it.value.name } },
    "completados" to members.filter(::finished).associateWith { true }
)
private fun Any?.asMap(): Map<*, *> = this as? Map<*, *> ?: emptyMap<Any, Any>()
private fun Any?.strings(): List<String> = (this as? List<*>)?.filterIsInstance<String>().orEmpty()
private fun DocumentSnapshot.toRoom(): Room {
    check(exists()) { "La sala no existe." }
    val deck = (get("tarjetas") as? List<*>).orEmpty().map { raw ->
        val c = raw.asMap()
        Content(c["id"] as String, c["title"] as String, c["description"] as? String ?: "", c["imageUrl"] as? String ?: "", (c["rating"] as? Number)?.toDouble(), c["platforms"].strings(), c["genres"].strings(), c["sample"] == true, c["englishTitle"] as? String ?: "", c["englishDescription"] as? String ?: "")
    }
    val votes = get("votos").asMap().entries.associate { (uid, raw) ->
        uid as String to raw.asMap().entries.associate { (id, v) -> id as String to Vote.valueOf(v as String) }
    }
    val aliases = get("participantes").asMap().entries.associate { (k,v) -> k as String to v as String }
    val category = when (getString("tipoContenido")) { "PELICULA" -> Category.MOVIE; "SERIE" -> Category.TV; "VIDEOJUEGO" -> Category.GAME; else -> error("Categoría inválida.") }
    val phase = when (getString("estado")) { "ESPERANDO" -> Phase.LOBBY; "VOTACION" -> Phase.VOTING; "FINALIZADA" -> Phase.FINALIZED; else -> error("Estado inválido.") }
    return Room(id, getString("anfitrionId") ?: error("Sala inválida."), aliases.keys, Filters(category, get("generos").strings().toSet(), get("plataformas").strings().toSet()), phase, deck, votes, aliases, getLong("fechaCreacion") ?: error("Fecha inválida."))
}
