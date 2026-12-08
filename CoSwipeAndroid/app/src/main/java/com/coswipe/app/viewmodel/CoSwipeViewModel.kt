package com.coswipe.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.coswipe.app.data.local.Preferences
import com.coswipe.app.data.repository.ContentRepository
import com.coswipe.app.data.repository.DemoRoomRepository
import com.coswipe.app.data.repository.firebaseRepository
import com.coswipe.app.domain.*
import com.coswipe.app.servicio.SalaService
import com.coswipe.app.utilidades.GeneradorCodigo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * Activa las salas compartidas en tiempo real con Firebase.
 *
 * Mientras sea `false`, la app funciona solo en modo local (demo): un único usuario
 * vota tarjetas obtenidas de TMDB o IGDB sin conexión con otros participantes.
 */
// No activar hasta implementar y validar el cierre automático en el servidor.
private const val ONLINE_ROOMS_ENABLED = false
/**
 * Estado de la interfaz que observan las pantallas de Compose.
 *
 * Es inmutable: el [CoSwipeViewModel] crea una copia nueva en cada cambio y las
 * pantallas se recomponen automáticamente.
 *
 * @property pin Código de sala que el usuario está escribiendo para unirse.
 * @property alias Nombre visible que ha introducido el usuario.
 * @property room Sala actual, o `null` si el usuario no está en ninguna.
 * @property uid Identificador del usuario actual.
 * @property filters Filtros que el anfitrión está eligiendo en la pantalla de configuración.
 * @property busy `true` mientras se ejecuta una operación; evita lanzar dos a la vez.
 * @property loadingScreen `true` si hay que mostrar la pantalla de carga completa.
 * @property error Mensaje de error a mostrar, o `null` si no hay ninguno.
 */
data class UiState(
    val pin: String = "", val alias: String = "", val room: Room? = null, val uid: String = "",
    val filters: Filters = Filters(), val busy: Boolean = false, val loadingScreen: Boolean = false,
    val error: String? = null
) {
    val online get() = ONLINE_ROOMS_ENABLED
    val isHost get() = room?.hostId == uid
    /**
     * Pantalla que hay que mostrar según el estado actual. La usa la navegación.
     *
     * - `loading`: operación en curso.
     * - `home`: sin sala (crear o unirse).
     * - `closed`: la sala se ha cerrado.
     * - `setup`: el anfitrión configura los filtros.
     * - `lobby`: un invitado espera a que empiece la votación.
     * - `voting`: el usuario está deslizando tarjetas.
     * - `waiting`: (online) el usuario ha terminado y espera a los demás.
     * - `more`: (local) se ha acabado el mazo y se cargan más tarjetas.
     * - `results`: votación finalizada, se muestra el resultado.
     */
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
/**
 * ViewModel principal de CoSwipe. Conecta las pantallas con los datos.
 *
 * Expone el estado de la interfaz en [state] y ofrece una función por cada acción
 * del usuario: crear o unirse a una sala, elegir filtros, iniciar la votación,
 * votar, salir…
 *
 * Usa dos fuentes de datos:
 * - Un [RoomRepository] para las salas: local (`DemoRoomRepository`) o Firebase,
 *   según [ONLINE_ROOMS_ENABLED]. En ambos casos pasa por [SalaService], que valida los datos.
 * - Un [CatalogRepository] (`ContentRepository`) para obtener las tarjetas de TMDB e IGDB.
 *
 * En modo local, la votación no tiene fin: cuando el usuario termina el mazo sin dar
 * "me gusta" a nada, se cargan más tarjetas con [EndlessCatalog].
 *
 * Los errores no se lanzan: se guardan en [UiState.error] para mostrarlos en pantalla.
 *
 * @param application Contexto de la aplicación, necesario para Firebase y las preferencias.
 */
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
    /** Estado actual de la interfaz. Las pantallas lo observan con `collectAsState()`. */
    val state = _state.asStateFlow()
    /** Idioma elegido por el usuario y guardado en las preferencias. Por defecto, español. */
    val language = preferences.language.catch { emit(Language.ES) }.stateIn(viewModelScope, SharingStarted.Eagerly, Language.ES)
    /** Devuelve el repositorio de salas activo: Firebase si está habilitado, o el local. */
    private fun repository(): RoomRepository = if (_state.value.online) onlineRepository ?: error("Firebase no está configurado.") else demoRepository
    /**
     * Cambia y guarda el idioma de la interfaz.
     *
     * @param value Nuevo idioma.
     */
    fun setLanguage(value: Language) { viewModelScope.launch { try { preferences.setLanguage(value) } catch (e: Exception) { if (e is CancellationException) throw e; report(e) } } }

    /**
     * Actualiza el código de sala mientras el usuario lo escribe.
     *
     * Lo pasa a mayúsculas, quita espacios y símbolos y lo limita a 6 caracteres.
     *
     * @param value Texto introducido.
     */
    fun setPin(value: String) { _state.update { it.copy(pin = GeneradorCodigo.normalizar(value).filter { c -> c in 'A'..'Z' || c in '0'..'9' }.take(6)) } }

    /**
     * Actualiza el alias mientras el usuario lo escribe.
     *
     * Lo limita a 24 caracteres y quita los caracteres de control.
     *
     * @param value Texto introducido.
     */
    fun setAlias(value: String) { _state.update { it.copy(alias = value.take(24).filterNot { c -> c.isISOControl() }) } }

    /**
     * Cambia la categoría en la pantalla de configuración.
     *
     * Reinicia los géneros y plataformas, porque cada categoría tiene los suyos.
     * No hace nada si hay una operación en curso.
     *
     * @param category Nueva categoría (películas, series o videojuegos).
     */
    fun setCategory(category: Category) { _state.update { if (it.busy || it.filters.category == category) it else it.copy(filters = Filters(category)) } }

    /**
     * Marca o desmarca un género en la pantalla de configuración.
     *
     * @param genre Género pulsado.
     */
    fun toggleGenre(genre: String) { _state.update { if (it.busy) it else it.copy(filters = it.filters.copy(genres = toggle(it.filters.genres, genre))) } }

    /**
     * Marca o desmarca una plataforma en la pantalla de configuración.
     *
     * @param platform Plataforma pulsada.
     */
    fun togglePlatform(platform: String) { _state.update { if (it.busy) it else it.copy(filters = it.filters.copy(platforms = toggle(it.filters.platforms, platform))) } }

    /** Añade el valor al conjunto si no está, o lo quita si ya está. */
    private fun toggle(values: Set<String>, value: String) = if (value in values) values - value else values + value

    /** Oculta el mensaje de error actual. */
    fun dismissError() { _state.update { it.copy(error = null) } }

    /** Guarda el mensaje de una excepción en el estado para mostrarlo en pantalla. */
    private fun report(e: Throwable) { _state.update { it.copy(error = e.localizedMessage ?: "Se ha producido un error.") } }

    /**
     * Ejecuta una acción en segundo plano controlando el estado de carga y los errores.
     *
     * Si ya hay otra acción en curso, la ignora. Mientras se ejecuta, [UiState.busy] es `true`.
     * Cualquier excepción se muestra como error en lugar de cerrar la app.
     *
     * @param loading Si es `true`, muestra la pantalla de carga completa.
     * @param block Acción a ejecutar.
     */
    private fun runAction(loading: Boolean = false, block: suspend () -> Unit) {
        if (_state.value.busy) return
        _state.update { it.copy(busy = true, loadingScreen = loading, error = null) }
        viewModelScope.launch {
            try { block() } catch (e: CancellationException) { throw e } catch (e: Exception) { report(e) }
            finally { _state.update { it.copy(busy = false, loadingScreen = false) } }
        }
    }

    /** Crea una sala nueva con el alias introducido. El usuario actual será el anfitrión. */
    fun create() = runAction(true) { val repo = repository(); val uid = repo.userId(); attach(repo, repo.create(_state.value.alias), uid) }

    /**
     * Une al usuario a la sala del código introducido.
     *
     * Si el código no tiene un formato válido, muestra un error sin llamar al repositorio.
     */
    fun join() {
        val pin = _state.value.pin
        if (!RoomLogic.validPin(pin)) { _state.update { it.copy(error = "Introduce los seis caracteres del código (sin I, O, 0 ni 1).") }; return }
        runAction(true) { val repo = repository(); val uid = repo.userId(); attach(repo, repo.join(pin, _state.value.alias), uid) }
    }

    /**
     * Guarda la sala en el estado y empieza a observar sus cambios en tiempo real.
     *
     * Cancela la observación de la sala anterior, si la había.
     */
    private fun attach(repo: RoomRepository, room: Room, uid: String) {
        observer?.cancel()
        _state.update { it.copy(room = room, uid = uid, filters = room.filters) }
        observer = viewModelScope.launch {
            repo.observe(room.code).catch { e -> report(e) }.collect { latest ->
                _state.update { if (it.room?.code == latest.code) it.copy(room = latest) else it }
            }
        }
    }

    /** Vuelve a entrar en la sala actual y reanuda la observación (por ejemplo, tras perder la conexión). */
    fun reconnect() = runAction(true) {
        val s = _state.value; val room = s.room ?: return@runAction
        val repo = repository(); attach(repo, repo.join(room.code, s.alias), s.uid)
    }

    /** Guarda los filtros elegidos por el anfitrión en la sala. */
    fun saveConfiguration() = runAction {
        val s = _state.value; val room = s.room ?: error("No hay sala activa.")
        repository().configure(room.code, s.filters)
    }

    /** Finaliza la votación para mostrar el resultado. Solo puede hacerlo el anfitrión. */
    fun finish() = runAction {
        val room = _state.value.room ?: error("No hay sala activa.")
        repository().finalize(room.code)
    }

    /** Elimina la sala actual y vuelve a la pantalla de inicio. Solo puede hacerlo el anfitrión. */
    fun deleteRoom() = runAction {
        val room = _state.value.room ?: error("No hay sala activa.")
        repository().delete(room.code); reset()
    }

    /**
     * Obtiene las tarjetas de TMDB o IGDB según los filtros e inicia la votación.
     *
     * Si no hay resultados para esos filtros, muestra un error pidiendo cambiarlos.
     */
    fun start() = runAction(true) {
        val s = _state.value; val room = s.room ?: error("No hay sala activa.")
        val session = EndlessCatalog(catalog, s.filters)
        val items = if (s.online) catalog.getContent(s.filters) else session.nextBatch()
        check(items.isNotEmpty()) { "No hay resultados para esa combinación. Cambia los filtros." }
        repository().start(room.code, s.filters, items)
        if (!s.online) { endlessCatalog = session; catalogRoom = room.code }
        repository().get(room.code)?.let { latest -> _state.update { it.copy(room = latest) } }
    }

    /**
     * Registra el swipe del usuario sobre una tarjeta.
     *
     * En modo local, si el usuario termina el mazo sin coincidencia, carga más tarjetas.
     *
     * @param id ID de la tarjeta votada.
     * @param vote [Vote.LIKE] (derecha) o [Vote.PASS] (izquierda).
     */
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

    /** Vuelve a intentar cargar más tarjetas si falló la carga anterior (modo local). */
    fun retryCatalog() = runAction(true) {
        val room = repository().get(_state.value.room?.code ?: error("No hay sala activa.")) ?: error("Sala no encontrada.")
        if (!_state.value.online && room.phase == Phase.VOTING && room.finished(_state.value.uid)) loadMore(room)
    }

    /**
     * Pide la siguiente tanda de tarjetas al catálogo y rellena el mazo (solo modo local).
     *
     * @param room Sala cuyo mazo se ha terminado.
     * @throws IllegalStateException Si el catálogo no devuelve más resultados.
     */
    private suspend fun loadMore(room: Room) {
        val session = endlessCatalog?.takeIf { catalogRoom == room.code }
            ?: EndlessCatalog(catalog, room.filters).also { endlessCatalog = it; catalogRoom = room.code }
        val items = session.nextBatch()
        check(items.isNotEmpty()) { "No hay resultados para esa combinación. Cambia los filtros." }
        val latest = demoStore.replenish(room.code, items)
        _state.update { it.copy(room = latest) }
    }

    /**
     * Sale de la sala actual y vuelve a la pantalla de inicio.
     *
     * En modo local, si la sala ya ha finalizado, la elimina en lugar de solo salir.
     */
    fun leave() = runAction {
        val room = _state.value.room
        if (room != null && room.phase != Phase.CLOSED) {
            if (!ONLINE_ROOMS_ENABLED && room.phase == Phase.FINALIZED) repository().delete(room.code)
            else repository().leave(room.code)
        }
        reset()
    }

    /** Deja de observar la sala y vuelve al estado inicial, conservando el alias. */
    fun reset() {
        observer?.cancel(); observer = null
        endlessCatalog = null; catalogRoom = null
        _state.update { UiState(alias = it.alias) }
    }
}
