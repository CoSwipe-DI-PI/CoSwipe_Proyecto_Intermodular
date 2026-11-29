package com.coswipe.app.domain

import kotlinx.coroutines.flow.Flow

/**
 * Página de resultados del catálogo, obtenida de TMDB (películas y series)
 * o de IGDB (videojuegos).
 *
 * El catálogo se pide por páginas porque ambas APIs devuelven los resultados
 * paginados. Para obtener la siguiente página se pasa [nextCursor] a
 * [CatalogRepository.getPage].
 *
 * @property items Tarjetas de esta página, ya convertidas a [Content] y sin duplicados.
 * Puede estar vacía aunque haya más páginas (por ejemplo, si ningún título de la
 * página está disponible en las plataformas elegidas).
 * @property nextCursor Cursor para pedir la página siguiente, o `null` si se ha llegado
 * al final del catálogo. Su significado depende de la API:
 * - **TMDB:** número de la página siguiente (empieza en 1, máximo 500).
 * - **IGDB:** ID del último juego recibido; la siguiente página trae juegos con un ID menor.
 */
data class CatalogPage(val items: List<Content>, val nextCursor: Long?)

/**
 * Fuente del contenido que se muestra en las tarjetas de swipe.
 *
 * Según la [Category] de los [Filters], los datos se obtienen de una API distinta:
 * - **Películas y series:** API de TMDB (The Movie Database), ordenadas por popularidad
 *   en la región de España, con título y sinopsis en español y en inglés.
 * - **Videojuegos:** API de IGDB (Internet Game Database), solo juegos con valoración
 *   superior a 70 y con portada.
 *
 * Los filtros elegidos por el anfitrión en la pantalla de configuración de la sala
 * (géneros y plataformas) se traducen a los parámetros de cada API.
 *
 * Implementación principal: `ContentRepository`.
 */
interface CatalogRepository {
    /**
     * Obtiene una página de contenido que cumple los filtros indicados.
     *
     * - En **películas y series**, las plataformas se buscan en los proveedores
     *   de streaming por suscripción de TMDB para España (Netflix, Prime Video, Disney+…).
     * - En **videojuegos**, los géneros "Cooperativo" y "Multijugador" se aplican como
     *   modos de juego de IGDB y el resto como géneros. La valoración se convierte
     *   a escala de 0 a 10.
     *
     * Hace llamadas de red, así que debe llamarse desde una corrutina. La implementación
     * ya cambia al hilo de entrada/salida.
     *
     * @param filters Categoría, géneros y plataformas elegidos para la sala.
     * @param cursor Valor de [CatalogPage.nextCursor] de la página anterior,
     * o `null` para pedir la primera página.
     * @return La página de contenido y el cursor para continuar.
     * @throws IllegalStateException Si faltan los tokens de TMDB o IGDB en `local.properties`,
     * o si la API responde con un código HTTP de error.
     * @throws IllegalArgumentException Si se piden géneros que TMDB no admite para series
     * (por ejemplo, "Terror" o "Romance").
     * @throws java.io.IOException Si no hay conexión o la petición supera el tiempo de espera.
     */
    suspend fun getPage(filters: Filters, cursor: Long? = null): CatalogPage

    /**
     * Obtiene solo la primera página de contenido que cumple los filtros.
     *
     * Atajo de [getPage] para cuando no hace falta paginar, por ejemplo al generar
     * el mazo inicial de una sala.
     *
     * @param filters Categoría, géneros y plataformas elegidos para la sala.
     * @return Contenidos de la primera página (puede estar vacía).
     * @throws IllegalStateException En los mismos casos que [getPage].
     */
    suspend fun getContent(filters: Filters): List<Content> = getPage(filters).items
}

/**
 * Gestiona las salas de votación por swipe y su ciclo de vida.
 *
 * Una sala se identifica por un código PIN que los participantes usan para unirse
 * y pasa por estas fases ([Phase]):
 * 1. [Phase.LOBBY]: sala en espera. Se pueden unir participantes y el anfitrión configura los filtros.
 * 2. [Phase.VOTING]: cada participante desliza las tarjetas del mazo (me gusta / paso).
 * 3. [Phase.FINALIZED]: votación terminada. Si todos han dado "me gusta" a un mismo
 *    contenido, ese es el resultado ([Room.match]).
 * 4. [Phase.CLOSED]: sala eliminada.
 *
 * Solo el anfitrión (quien crea la sala) puede configurarla, iniciarla, finalizarla y eliminarla.
 * Las reglas de cada operación están en [RoomLogic].
 *
 * Implementaciones:
 * - `FirebaseRoomRepository`: salas compartidas en tiempo real, guardadas en la colección
 *   `salas` de Firestore.
 * - `DemoRoomRepository`: salas en memoria para un solo usuario, sin conexión.
 */
interface RoomRepository {
    /**
     * Devuelve el identificador del usuario actual.
     *
     * En Firebase, si no hay sesión, inicia una sesión anónima automáticamente.
     *
     * @return El UID del usuario.
     */
    suspend fun userId(): String

    /**
     * Crea una sala nueva en fase [Phase.LOBBY] con el usuario actual como anfitrión
     * y único participante.
     *
     * Genera un código PIN que no esté ya en uso.
     *
     * @param alias Nombre visible del anfitrión (de 1 a 24 caracteres; si está vacío, "Invitado").
     * @return La sala creada, con el código que hay que compartir con los demás.
     * @throws IllegalArgumentException Si el alias no es válido.
     * @throws IllegalStateException Si no se consigue generar un código libre.
     */
    suspend fun create(alias: String = "Invitado"): Room

    /**
     * Une al usuario actual a una sala existente.
     *
     * Si el usuario ya es participante, devuelve la sala sin cambios, lo que permite
     * volver a entrar tras salir de la app.
     *
     * @param code Código PIN de la sala.
     * @param alias Nombre visible del usuario (de 1 a 24 caracteres; si está vacío, "Invitado").
     * @return La sala con el usuario añadido.
     * @throws IllegalArgumentException Si la votación ya ha empezado, la sala está cerrada,
     * ya tiene 20 participantes o el alias no es válido.
     */
    suspend fun join(code: String, alias: String = "Invitado"): Room

    /**
     * Consulta el estado actual de una sala una sola vez, sin suscribirse a cambios.
     *
     * Para seguir los cambios en tiempo real, usa [observe].
     *
     * @param code Código PIN de la sala.
     * @return La sala, o `null` si no existe o ha sido eliminada.
     */
    suspend fun get(code: String): Room?

    /**
     * Guarda los filtros elegidos en la pantalla de configuración de la sala:
     * categoría (películas, series o videojuegos), géneros, plataformas y, en videojuegos,
     * número de jugadores y presupuesto.
     *
     * @param code Código PIN de la sala.
     * @param filters Filtros para generar las tarjetas. Solo se admiten los géneros y
     * plataformas de [Options] para esa categoría, con un máximo de 10 plataformas.
     * @throws IllegalArgumentException Si el usuario no es el anfitrión, la sala no está
     * en [Phase.LOBBY] o los filtros no son válidos.
     */
    suspend fun configure(code: String, filters: Filters)

    /**
     * Observa la sala en tiempo real.
     *
     * Emite un nuevo [Room] cada vez que cambia algo: alguien se une, vota, cambia la fase…
     * Si la sala se elimina, emite una sala en fase [Phase.CLOSED] para que la interfaz
     * pueda salir de ella.
     *
     * @param code Código PIN de la sala.
     * @return Un [Flow] con el estado actualizado de la sala.
     */
    fun observe(code: String): Flow<Room>

    /**
     * Inicia la votación: guarda los filtros y el mazo de tarjetas y pasa la sala
     * a [Phase.VOTING]. Borra cualquier voto anterior.
     *
     * Todos los participantes votan el mismo mazo y en el mismo orden.
     *
     * @param code Código PIN de la sala.
     * @param filters Filtros con los que se obtuvo el mazo desde TMDB o IGDB.
     * @param deck Tarjetas que se van a votar: entre 1 y 20, con IDs únicos y no vacíos.
     * @throws IllegalArgumentException Si el usuario no es el anfitrión, la sala no está
     * en [Phase.LOBBY] o el mazo no es válido.
     */
    suspend fun start(code: String, filters: Filters, deck: List<Content>)

    /**
     * Registra el voto (swipe) del usuario actual sobre una tarjeta.
     *
     * Las tarjetas se votan en orden: solo se puede votar la siguiente pendiente
     * del usuario ([Room.nextFor]). En el modo demo, la votación termina sola
     * en cuanto hay un contenido que ha gustado a todos.
     *
     * @param code Código PIN de la sala.
     * @param contentId ID de la tarjeta votada (por ejemplo, `movie_550` o `game_1942`).
     * @param vote [Vote.LIKE] si desliza a la derecha, [Vote.PASS] si la descarta.
     * @throws IllegalArgumentException Si la sala no está en votación, el usuario no
     * pertenece a ella o la tarjeta no es la que le toca votar.
     */
    suspend fun vote(code: String, contentId: String, vote: Vote)

    /**
     * Cierra la votación y pasa la sala a [Phase.FINALIZED] para mostrar el resultado.
     *
     * @param code Código PIN de la sala.
     * @throws IllegalArgumentException Si el usuario no es el anfitrión, la sala no está
     * en votación o algún participante no ha terminado de votar.
     */
    suspend fun finalize(code: String)

    /**
     * Elimina la sala y todos sus datos (en Firebase, borra el documento de Firestore).
     *
     * Los participantes que la estén observando reciben la fase [Phase.CLOSED].
     *
     * @param code Código PIN de la sala.
     * @throws IllegalArgumentException Si el usuario no es el anfitrión o la sala está
     * en mitad de la votación.
     */
    suspend fun delete(code: String)

    /**
     * Saca al usuario actual de la sala. El efecto depende de la fase:
     * - En [Phase.LOBBY], si sale el **anfitrión**, la sala se cierra para todos.
     * - En [Phase.LOBBY], si sale un **invitado**, se le quita de la lista de participantes.
     * - Durante o después de la votación, la sala no cambia: se conservan sus votos
     *   y puede volver a entrar con [join].
     *
     * @param code Código PIN de la sala.
     * @throws IllegalArgumentException Si el usuario no pertenece a la sala.
     */
    suspend fun leave(code: String)
}
