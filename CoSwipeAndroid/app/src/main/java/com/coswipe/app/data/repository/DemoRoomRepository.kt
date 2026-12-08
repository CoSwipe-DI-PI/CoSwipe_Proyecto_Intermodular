package com.coswipe.app.data.repository

import com.coswipe.app.domain.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Repositorio de salas en memoria para el modo local (demo), sin Firebase ni conexión.
 *
 * Las salas solo existen en este dispositivo y se pierden al cerrar la app.
 * Hay un único usuario fijo (`demo-user`), que siempre es el anfitrión.
 * Las reglas de cada operación son las mismas que en Firebase, porque usa [RoomLogic].
 *
 * Las operaciones están protegidas con un [Mutex] para que dos cambios simultáneos
 * no se pisen entre sí.
 */
class DemoRoomRepository : RoomRepository {

    /** Salas guardadas en memoria: código → sala. Al cambiar, avisa a quien la observe. */
    private val state = MutableStateFlow<Map<String, Room>>(emptyMap())

    /** Bloqueo para que las modificaciones se hagan de una en una. */
    private val mutex = Mutex()

    /** Identificador fijo del único usuario del modo demo. */
    private val uid = "demo-user"
    override suspend fun userId() = uid
    override suspend fun create(alias: String): Room = mutex.withLock {
        var code = RoomLogic.newPin()
        while (code in state.value) code = RoomLogic.newPin()
        Room(code, uid, setOf(uid), aliases = mapOf(uid to RoomLogic.alias(alias))).also { state.value = state.value + (code to it) }
    }

    /**
     * Aplica un cambio a una sala y guarda el resultado.
     *
     * @param code Código de la sala.
     * @param transform Función de [RoomLogic] que devuelve la sala modificada.
     * @return La sala tras el cambio.
     * @throws IllegalStateException Si la sala no existe.
     */
    private suspend fun change(code: String, transform: (Room) -> Room): Room = mutex.withLock {
        val current = state.value[code] ?: error("No existe esa sala de demostración.")
        transform(current).also { state.value = state.value + (code to it) }
    }
    override suspend fun join(code: String, alias: String) = change(code) { RoomLogic.join(it, uid, alias) }
    override suspend fun get(code: String) = state.value[code]?.takeUnless { it.phase == Phase.CLOSED }
    override suspend fun configure(code: String, filters: Filters) { change(code) { RoomLogic.configure(it, uid, filters) } }
    override suspend fun finalize(code: String) { change(code) { RoomLogic.finalize(it, uid) } }
    override suspend fun delete(code: String) { change(code) { RoomLogic.delete(it, uid) } }
    override fun observe(code: String) = state.map { it[code] ?: error("Sala no encontrada.") }
    override suspend fun start(code: String, filters: Filters, deck: List<Content>) { change(code) { RoomLogic.start(it, uid, filters, deck) } }

    /**
     * Registra un voto. A diferencia de Firebase, la votación termina sola en cuanto
     * hay un "me gusta", pero no al acabarse el mazo: entonces se cargan más tarjetas
     * con [replenish].
     */
    override suspend fun vote(code: String, contentId: String, vote: Vote) { change(code) { RoomLogic.vote(it, uid, contentId, vote, finishOnExhaustion = false) } }

    /**
     * Sustituye el mazo terminado por tarjetas nuevas para seguir votando.
     * Solo existe en el modo demo.
     *
     * @param code Código de la sala.
     * @param deck Nuevas tarjetas obtenidas con `EndlessCatalog`.
     * @return La sala con el nuevo mazo y los votos borrados.
     * @throws IllegalArgumentException Si la sala no cumple las condiciones de [RoomLogic.replenishLocal].
     */
    suspend fun replenish(code: String, deck: List<Content>): Room = change(code) { RoomLogic.replenishLocal(it, uid, deck) }
    override suspend fun leave(code: String) { change(code) { RoomLogic.leave(it, uid) } }
}