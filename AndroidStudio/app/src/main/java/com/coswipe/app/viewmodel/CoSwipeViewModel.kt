package com.coswipe.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.coswipe.app.data.*
import com.coswipe.app.domain.*
import com.coswipe.app.servicio.SalaService
import com.coswipe.app.utilidades.GeneradorCodigo
import com.coswipe.componentes.ReglasPin
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// No activar hasta implementar y validar el cierre automático en el servidor.
private const val ONLINE_ROOMS_ENABLED = false

data class UiState(
    val pin: String = "", val room: Room? = null, val uid: String = "",
    val filters: Filters = Filters(), val busy: Boolean = false, val loadingScreen: Boolean = false,
    val error: String? = null
) {
    val online get() = ONLINE_ROOMS_ENABLED
    val isHost get() = room?.hostId == uid
    val route: String get() = when {
        loadingScreen -> "loading"
        room == null -> "home"
        room.phase == Phase.CLOSED -> "closed"
        room.phase == Phase.LOBBY && isHost -> "setup"
        room.phase == Phase.LOBBY -> "lobby"
        room.phase == Phase.FINALIZED -> "results"
        room.finished(uid) -> if (online) "waiting" else "more"
        else -> "voting"
    }
}
class CoSwipeViewModel(application: Application) : AndroidViewModel(application) {
    private val demoStore = DemoRoomRepository()
    private val demoRepository = SalaService(demoStore)
    private var endlessCatalog: EndlessCatalog? = null
    private var catalogRoom: String? = null
    private val onlineRepository by lazy { if (ONLINE_ROOMS_ENABLED) firebaseRepository(application) else null }
    private val catalog: CatalogRepository = ContentRepository()
    private val preferences = Preferences(application)
    private var observer: Job? = null
    private val _state = MutableStateFlow(UiState())
    val state = _state.asStateFlow()
    val language = preferences.language.catch { emit(Language.ES) }.stateIn(viewModelScope, SharingStarted.Eagerly, Language.ES)
    private fun repository(): RoomRepository = if (_state.value.online) onlineRepository ?: error("Firebase no está configurado.") else demoRepository
    fun setLanguage(value: Language) { viewModelScope.launch { try { preferences.setLanguage(value) } catch (e: Exception) { if (e is CancellationException) throw e; report(e) } } }
    fun setPin(value: String) { _state.update { it.copy(pin = ReglasPin.normalizar(value, GeneradorCodigo.CARACTERES)) } }
    fun setCategory(category: Category) { _state.update { if (it.busy || it.filters.category == category) it else it.copy(filters = Filters(category)) } }
    fun toggleGenre(genre: String) { _state.update { if (it.busy) it else it.copy(filters = it.filters.copy(genres = toggle(it.filters.genres, genre))) } }
    fun togglePlatform(platform: String) { _state.update { if (it.busy) it else it.copy(filters = it.filters.copy(platforms = toggle(it.filters.platforms, platform))) } }
    fun setJugadores(numero: Int) {
        val actual = _state.value
        if (!actual.busy && actual.filters.category == Category.GAME) {
            val filtros = actual.filters.copy(jugadores = numero.coerceIn(1, 10))
            _state.update { it.copy(filters = filtros) }
        }
    }

    fun setPresupuesto(minimo: Int, maximo: Int) {
        val actual = _state.value
        if (!actual.busy && actual.filters.category == Category.GAME) {
            val min = minimo.coerceIn(0, 100)
            val max = maximo.coerceIn(min, 100)
            val filtros = actual.filters.copy(presupuestoMinimo = min, presupuestoMaximo = max)
            _state.update { it.copy(filters = filtros) }
        }
    }

    private fun toggle(values: Set<String>, value: String) = if (value in values) values - value else values + value
    fun dismissError() { _state.update { it.copy(error = null) } }
    private fun report(e: Throwable) { _state.update { it.copy(error = e.localizedMessage ?: "Se ha producido un error.") } }
    private fun runAction(loading: Boolean = false, block: suspend () -> Unit) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true, loadingScreen = loading, error = null) }
        viewModelScope.launch {
            try { block() } catch (e: CancellationException) { throw e } catch (e: Exception) { report(e) }
            finally { _state.update { it.copy(busy = false, loadingScreen = false) } }
        }
    }
    fun create() = runAction(true) {
        val repo = repository()
        val uid = repo.userId()
        val room = repo.create()
        attach(repo, room, uid)
    }
    fun join() {
        val pin = _state.value.pin
        if (!RoomLogic.validPin(pin)) { _state.update { it.copy(error = "Introduce los seis caracteres del código (sin I, O, 0 ni 1).") }; return }
        runAction(true) { val repo = repository(); val uid = repo.userId(); attach(repo, repo.join(pin), uid) }
    }
    private fun attach(repo: RoomRepository, room: Room, uid: String) {
        observer?.cancel()
        _state.update { it.copy(room = room, uid = uid, filters = room.filters) }
        observer = viewModelScope.launch {
            repo.observe(room.code).catch { e -> report(e) }.collect { latest ->
                _state.update { if (it.room?.code == latest.code) it.copy(room = latest) else it }
            }
        }
    }
    fun reconnect() = runAction(true) {
        val s = _state.value; val room = s.room ?: return@runAction
        val repo = repository(); attach(repo, repo.join(room.code), s.uid)
    }
    fun saveConfiguration() = runAction {
        val s = _state.value; val room = s.room ?: error("No hay sala activa.")
        repository().configure(room.code, s.filters)
    }
    fun finish() = runAction {
        val room = _state.value.room ?: error("No hay sala activa.")
        repository().finalize(room.code)
    }
    fun deleteRoom() = runAction {
        val room = _state.value.room ?: error("No hay sala activa.")
        repository().delete(room.code); reset()
    }
    fun start() = runAction(true) {
        val s = _state.value; val room = s.room ?: error("No hay sala activa.")
        val session = EndlessCatalog(catalog, s.filters)
        val items = if (s.online) catalog.getContent(s.filters) else session.nextBatch()
        check(items.isNotEmpty()) { "No hay resultados para esa combinación. Cambia los filtros." }
        repository().start(room.code, s.filters, items)
        if (!s.online) { endlessCatalog = session; catalogRoom = room.code }
        repository().get(room.code)?.let { latest -> _state.update { it.copy(room = latest) } }
    }
    fun vote(id: String, vote: Vote) = runAction {
        val room = _state.value.room ?: error("No hay sala activa.")
        val repo = repository()
        repo.vote(room.code, id, vote)
        if (!_state.value.online) {
            val latest = repo.get(room.code) ?: error("Sala no encontrada.")
            _state.update { it.copy(room = latest, loadingScreen = latest.phase == Phase.VOTING && latest.finished(it.uid)) }
            if (latest.phase == Phase.VOTING && latest.finished(_state.value.uid)) loadMore(latest)
        }
    }
    fun retryCatalog() = runAction(true) {
        val room = repository().get(_state.value.room?.code ?: error("No hay sala activa.")) ?: error("Sala no encontrada.")
        if (!_state.value.online && room.phase == Phase.VOTING && room.finished(_state.value.uid)) loadMore(room)
    }
    private suspend fun loadMore(room: Room) {
        val session = endlessCatalog?.takeIf { catalogRoom == room.code }
            ?: EndlessCatalog(catalog, room.filters).also { endlessCatalog = it; catalogRoom = room.code }
        val items = session.nextBatch()
        check(items.isNotEmpty()) { "No hay resultados para esa combinación. Cambia los filtros." }
        val latest = demoStore.replenish(room.code, items)
        _state.update { it.copy(room = latest) }
    }
    fun leave() = runAction {
        val room = _state.value.room
        if (room != null && room.phase != Phase.CLOSED) {
            if (!ONLINE_ROOMS_ENABLED && room.phase == Phase.FINALIZED) repository().delete(room.code)
            else repository().leave(room.code)
        }
        reset()
    }
    fun reset() {
        observer?.cancel(); observer = null
        endlessCatalog = null; catalogRoom = null
        _state.update { UiState() }
    }
}
