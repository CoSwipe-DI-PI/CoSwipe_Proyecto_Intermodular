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

/**
 * Crea el repositorio de salas online, ya envuelto en [SalaService] para validar los datos.
 *
 * @param context Contexto de Android para localizar Firebase.
 * @return El repositorio listo para usar, o `null` si Firebase no está configurado
 * (por ejemplo, si falta `google-services.json`).
 */
fun firebaseRepository(context: Context): RoomRepository? = FirebaseService.from(context)?.let { SalaService(FirebaseRoomRepository(it)) }

/**
 * Repositorio de salas compartidas en tiempo real con Cloud Firestore.
 *
 * Cada sala es un documento de la colección `salas` cuyo ID es el código PIN.
 * Los usuarios se identifican con la autenticación anónima de Firebase.
 *
 * Todos los cambios se hacen dentro de una transacción: se lee la sala, se aplica
 * la regla de [RoomLogic] y se guarda el resultado. Así, si dos participantes votan
 * a la vez, ningún voto se pierde. Si la sala pasa a [Phase.CLOSED], se borra el documento.
 *
 * Los campos del documento se guardan en español (`anfitrionId`, `participantes`,
 * `tarjetas`, `votos`, `jugadores`, `presupuestoMinimo`…) para que coincidan con las
 * reglas de seguridad de Firestore.
 *
 * @param service Acceso a la autenticación y a la base de datos de Firebase.
 */
class FirebaseRoomRepository(private val service: FirebaseService) : RoomRepository {
    private val db = service.db

    /** Referencia al documento de Firestore de una sala. */
    private fun ref(code: String) = db.collection("salas").document(code)
    override suspend fun userId() = service.autenticar()

    /**
     * Crea una sala probando hasta 5 códigos aleatorios hasta encontrar uno libre.
     *
     * Un código ocupado por una sala de otra persona puede dar error de permisos en lugar
     * de "existe"; en ese caso también se prueba con otro código.
     */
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

    /** Lee la sala directamente del servidor (no de la caché) para obtener su estado real. */
    override suspend fun get(code: String): Room? {
        userId(); val snapshot = ref(code).get(Source.SERVER).await()
        return if (snapshot.exists()) snapshot.toRoom() else null
    }

    /**
     * Aplica un cambio a la sala dentro de una transacción de Firestore.
     *
     * Lee la sala, aplica [action] y guarda el resultado solo si ha cambiado.
     * Si la sala pasa a [Phase.CLOSED], borra el documento.
     *
     * @param code Código de la sala.
     * @param action Regla de [RoomLogic] que recibe la sala y el UID del usuario.
     * @return La sala tras el cambio.
     */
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

    /**
     * Escucha los cambios del documento de la sala en tiempo real.
     *
     * Si el documento se borra en el servidor, emite una sala en [Phase.CLOSED].
     * Al dejar de observar, se elimina el listener de Firestore.
     */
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

    /** Registra un voto sin finalizar la sala automáticamente: el anfitrión la finaliza con [finalize]. */
    override suspend fun vote(code: String, contentId: String, vote: Vote) { change(code) { r, u -> RoomLogic.vote(r, u, contentId, vote, autoFinish = false) } }
    override suspend fun finalize(code: String) { change(code) { r, u -> RoomLogic.finalize(r, u) } }
    override suspend fun delete(code: String) { change(code) { r, u -> RoomLogic.delete(r, u) } }
    override suspend fun leave(code: String) { change(code) { r, u -> RoomLogic.leave(r, u) } }
}

/**
 * Convierte una sala en el mapa de campos que se guarda en Firestore.
 *
 * Traduce las fases y categorías a los valores en español del documento
 * (por ejemplo, [Phase.VOTING] → `"VOTACION"`, [Category.MOVIE] → `"PELICULA"`).
 * También guarda las preferencias de juego (jugadores y presupuesto) y qué participantes
 * han terminado de votar (`completados`).
 *
 * @throws IllegalStateException Si la sala está en [Phase.CLOSED], porque esas salas se borran.
 */
private fun Room.toMap(): Map<String, Any> = mapOf(
    "codigo" to code, "anfitrionId" to hostId, "fechaCreacion" to createdAt,
    "participantes" to aliases, "estado" to when (phase) { Phase.LOBBY -> "ESPERANDO"; Phase.VOTING -> "VOTACION"; Phase.FINALIZED -> "FINALIZADA"; Phase.CLOSED -> error("No se guarda una sala eliminada") },
    "tipoContenido" to when (filters.category) { Category.MOVIE -> "PELICULA"; Category.TV -> "SERIE"; Category.GAME -> "VIDEOJUEGO" },
    "generos" to filters.genres.toList(), "plataformas" to filters.platforms.toList(),
    "jugadores" to filters.jugadores, "presupuestoMinimo" to filters.presupuestoMinimo, "presupuestoMaximo" to filters.presupuestoMaximo,
    "tarjetas" to deck.map { c -> mapOf("id" to c.id, "title" to c.title, "description" to c.description, "imageUrl" to c.imageUrl, "rating" to c.rating, "platforms" to c.platforms, "genres" to c.genres, "sample" to c.sample, "englishTitle" to c.englishTitle, "englishDescription" to c.englishDescription) },
    "tarjetaIds" to deck.map { it.id }, "votos" to votes.mapValues { (_, choices) -> choices.mapValues { it.value.name } },
    "completados" to members.filter(::finished).associateWith { true }
)

/** Convierte un valor de Firestore en mapa, o en un mapa vacío si no lo es. */
private fun Any?.asMap(): Map<*, *> = this as? Map<*, *> ?: emptyMap<Any, Any>()

/** Convierte un valor de Firestore en lista de textos, ignorando lo que no sea texto. */
private fun Any?.strings(): List<String> = (this as? List<*>)?.filterIsInstance<String>().orEmpty()

/**
 * Convierte un documento de Firestore en una [Room]. Es la operación inversa de [toMap].
 *
 * Si faltan los campos de jugadores o presupuesto (salas creadas con versiones anteriores),
 * usa los valores por defecto (2 jugadores, de 20 € a 80 €) y los ajusta a sus límites.
 *
 * @throws IllegalStateException Si el documento no existe o le faltan campos
 * obligatorios o tienen valores no válidos (categoría, estado, anfitrión o fecha).
 */
private fun DocumentSnapshot.toRoom(): Room {
    check(exists()) { "La sala no existe." }
    val deck = (get("tarjetas") as? List<*>).orEmpty().map { raw ->
        val c = raw.asMap()
        Content(
            id = c["id"] as String,
            title = c["title"] as String,
            description = texto(c["description"]),
            imageUrl = texto(c["imageUrl"]),
            rating = (c["rating"] as? Number)?.toDouble(),
            platforms = c["platforms"].strings(),
            genres = c["genres"].strings(),
            sample = c["sample"] == true,
            englishTitle = texto(c["englishTitle"]),
            englishDescription = texto(c["englishDescription"])
        )
    }
    val votes = mutableMapOf<String, Map<String, Vote>>()
    for ((uid, raw) in get("votos").asMap()) {
        val choices = mutableMapOf<String, Vote>()
        for ((contentId, vote) in raw.asMap()) {
            choices[contentId as String] = Vote.valueOf(vote as String)
        }
        votes[uid as String] = choices
    }
    val aliases = mutableMapOf<String, String>()
    for ((key, value) in get("participantes").asMap()) {
        aliases[key as String] = value as String
    }
    val category = when (getString("tipoContenido")) { "PELICULA" -> Category.MOVIE; "SERIE" -> Category.TV; "VIDEOJUEGO" -> Category.GAME; else -> error("Categoría inválida.") }
    val phase = when (getString("estado")) { "ESPERANDO" -> Phase.LOBBY; "VOTACION" -> Phase.VOTING; "FINALIZADA" -> Phase.FINALIZED; else -> error("Estado inválido.") }
    val hostId = getString("anfitrionId") ?: error("Sala inválida.")
    val createdAt = getLong("fechaCreacion") ?: error("Fecha inválida.")
    val jugadores = (getLong("jugadores") ?: 2L).coerceIn(1L, 10L).toInt()
    val minimo = (getLong("presupuestoMinimo") ?: 20L).coerceIn(0L, 100L).toInt()
    val maximo = (getLong("presupuestoMaximo") ?: 80L).coerceIn(minimo.toLong(), 100L).toInt()
    val filters = Filters(
        category = category,
        genres = get("generos").strings().toSet(),
        platforms = get("plataformas").strings().toSet(),
        jugadores = jugadores,
        presupuestoMinimo = minimo,
        presupuestoMaximo = maximo
    )
    return Room(
        code = id,
        hostId = hostId,
        members = aliases.keys,
        filters = filters,
        phase = phase,
        deck = deck,
        votes = votes,
        aliases = aliases,
        createdAt = createdAt
    )
}

/**
 * Lee un texto de Firestore.
 *
 * @param valor Valor leído del documento.
 * @return El texto, o una cadena vacía si el valor no existe o no es texto.
 */
private fun texto(valor: Any?): String {
    if (valor is String) {
        return valor
    }
    return ""
}
