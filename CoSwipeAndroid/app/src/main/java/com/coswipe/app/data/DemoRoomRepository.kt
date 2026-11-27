package com.coswipe.app.data

import com.coswipe.app.domain.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class DemoRoomRepository : RoomRepository {
    private val state = MutableStateFlow<Map<String, Room>>(emptyMap())
    private val mutex = Mutex()
    private val uid = "demo-user"
    override suspend fun userId() = uid
    override suspend fun create(alias: String): Room = mutex.withLock {
        var code = RoomLogic.newPin()
        while (code in state.value) code = RoomLogic.newPin()
        Room(code, uid, setOf(uid), aliases = mapOf(uid to RoomLogic.alias(alias))).also { state.value = state.value + (code to it) }
    }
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
    override suspend fun vote(code: String, contentId: String, vote: Vote) { change(code) { RoomLogic.vote(it, uid, contentId, vote, finishOnExhaustion = false) } }
    suspend fun replenish(code: String, deck: List<Content>): Room = change(code) { RoomLogic.replenishLocal(it, uid, deck) }
    override suspend fun leave(code: String) { change(code) { RoomLogic.leave(it, uid) } }
}
