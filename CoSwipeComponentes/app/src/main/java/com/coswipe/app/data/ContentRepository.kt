package com.coswipe.app.data

import com.coswipe.app.BuildConfig
import com.coswipe.app.domain.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Obtiene el contenido de las tarjetas desde las APIs de TMDB e IGDB.
 *
 * - **Películas y series:** API v3 de TMDB (`/discover`), ordenadas por popularidad,
 *   con disponibilidad en plataformas de streaming por suscripción en España.
 * - **Videojuegos:** API v4 de IGDB (`/games`), solo juegos con valoración superior a 70 y con portada.
 *
 * Los tokens de acceso (`TMDB_TOKEN`, `IGDB_CLIENT_ID` e `IGDB_TOKEN`) se leen de
 * `local.properties` a través de [BuildConfig].
 */
class ContentRepository : CatalogRepository {
    /** Elige la API según la categoría y hace la petición en el hilo de entrada/salida. */
    override suspend fun getPage(filters: Filters, cursor: Long?): CatalogPage = withContext(Dispatchers.IO) {
        if (filters.category == Category.GAME) games(filters, cursor) else tmdb(filters, cursor?.toInt() ?: 1)
    }

    /**
     * Hace una petición HTTP y devuelve el cuerpo de la respuesta.
     *
     * Si hay [body], la petición es POST (la usa IGDB); si no, GET (la usa TMDB).
     * Espera como máximo 12 segundos para conectar y otros 12 para leer.
     *
     * @param url Dirección de la API.
     * @param headers Cabeceras, por ejemplo la de autorización con el token.
     * @param body Consulta a enviar, o `null` para una petición GET.
     * @return El texto JSON de la respuesta.
     * @throws IllegalStateException Si la API responde con un código HTTP de error.
     */
    private fun request(url: String, headers: Map<String, String>, body: String? = null): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 12000; connection.readTimeout = 12000
            connection.setRequestProperty("Accept", "application/json")
            for ((key, value) in headers) {
                connection.setRequestProperty(key, value)
            }
            if (body != null) {
                connection.requestMethod = "POST"; connection.doOutput = true
                connection.setRequestProperty("Content-Type", "text/plain")
                connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val status = connection.responseCode
            check(status in 200..299) { "El catálogo respondió con HTTP $status. Revisa la conexión y las credenciales." }
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally { connection.disconnect() }
    }

    /** Codifica un texto para usarlo en una URL. */
    private fun encode(value: String) = URLEncoder.encode(value, "UTF-8")

    /** Convierte un array JSON en una lista de sus objetos, ignorando lo que no sea objeto. */
    private fun JSONArray.objects(): List<JSONObject> {
        val result = mutableListOf<JSONObject>()
        for (i in 0 until length()) {
            val item = optJSONObject(i)
            if (item != null) {
                result.add(item)
            }
        }
        return result
    }

    /** Lee un campo de texto del JSON, devolviendo una cadena vacía si es nulo o no existe. */
    private fun JSONObject.string(key: String) = if (isNull(key)) "" else optString(key, "")

    /** Lee una valoración del JSON, o `null` si no existe o es 0. */
    private fun JSONObject.rating(key: String): Double? {
        val value = optDouble(key, Double.NaN)
        if (value.isFinite() && value > 0.0) {
            return value
        }
        return null
    }

    /**
     * Obtiene una página de películas o series de TMDB.
     *
     * Pasos:
     * 1. Traduce los géneros y plataformas elegidos a los IDs de TMDB.
     * 2. Busca en `/discover`, ordenado por popularidad en la región de España, en español.
     * 3. Repite la búsqueda en inglés para tener el título y la sinopsis en los dos idiomas.
     * 4. Si se han elegido plataformas, comprueba para cada título en qué plataformas de
     *    suscripción está disponible en España y descarta los que no estén en ninguna.
     *
     * @param f Filtros de la sala.
     * @param page Número de página (empieza en 1; TMDB permite como máximo 500).
     * @return La página de contenido y el número de la siguiente, o `null` si es la última.
     * @throws IllegalStateException Si falta `TMDB_TOKEN` en `local.properties`.
     * @throws IllegalArgumentException Si se piden géneros que TMDB no tiene para series.
     */
    private fun tmdb(f: Filters, page: Int): CatalogPage {
        check(BuildConfig.TMDB_TOKEN.isNotBlank()) { "Configura TMDB_TOKEN en local.properties." }
        val headers = mapOf("Authorization" to "Bearer ${BuildConfig.TMDB_TOKEN}")
        val movie = f.category == Category.MOVIE
        val type = if (movie) "movie" else "tv"
        val genreIds = if (movie) mapOf("Acción" to "28", "Comedia" to "35", "Drama" to "18", "Terror" to "27", "Ciencia ficción" to "878", "Suspense" to "53", "Animación" to "16", "Romance" to "10749")
        else mapOf("Acción" to "10759", "Comedia" to "35", "Drama" to "18", "Ciencia ficción" to "10765", "Suspense" to "9648", "Animación" to "16")
        require(f.genres.all { it in genreIds }) { "TMDB no tiene esos géneros exactos para series. Usa otros filtros." }
        val providerIds = mapOf("Netflix" to "8", "Prime Video" to "119", "Disney+" to "337", "Max" to "1899", "Apple TV" to "350")
        val query = buildList {
            add("include_adult=false"); add("sort_by=popularity.desc"); add("watch_region=ES")
            if (f.genres.isNotEmpty()) add("with_genres=${encode(f.genres.mapNotNull(genreIds::get).joinToString("|"))}")
            if (f.platforms.isNotEmpty()) {
                add("with_watch_providers=${encode(f.platforms.mapNotNull(providerIds::get).joinToString("|"))}")
                add("with_watch_monetization_types=flatrate")
            }
        }.joinToString("&")
        val base = "https://api.themoviedb.org/3/discover/$type?$query&page=$page"
        val response = JSONObject(request("$base&language=es-ES", headers))
        val results = response.optJSONArray("results") ?: JSONArray()
        val next = if (page < response.optInt("total_pages", page).coerceAtMost(500)) (page + 1).toLong() else null
        if (results.length() == 0) return CatalogPage(emptyList(), next)
        val english = JSONObject(request("$base&language=en-US", headers)).optJSONArray("results") ?: JSONArray()
        val englishById = english.objects().associateBy { it.optLong("id", -1) }
        val items = mutableListOf<Content>()
        for (item in results.objects()) {
            val id = item.optLong("id", -1)
            val title = item.string(if (movie) "title" else "name")
            if (id < 0 || title.isBlank()) continue
            val platforms = if (f.platforms.isEmpty()) emptyList() else {
                val providers = JSONObject(request("https://api.themoviedb.org/3/$type/$id/watch/providers", headers))
                    .optJSONObject("results")?.optJSONObject("ES")?.optJSONArray("flatrate")?.objects().orEmpty()
                val ids = providers.map { it.optInt("provider_id") }.toSet()
                val matches = mutableListOf<String>()
                for (platform in f.platforms) {
                    if (providerIds[platform]?.toIntOrNull() in ids) {
                        matches.add(platform)
                    }
                }
                if (matches.isEmpty()) continue
                matches
            }
            val localized = englishById[id] ?: JSONObject(request("https://api.themoviedb.org/3/$type/$id?language=en-US", headers))
            val poster = item.string("poster_path")
            var imageUrl = ""
            if (poster.startsWith("/")) {
                imageUrl = "https://image.tmdb.org/t/p/w500$poster"
            }
            val content = Content(
                id = "${type}_$id",
                title = title,
                description = item.string("overview"),
                imageUrl = imageUrl,
                rating = item.rating("vote_average"),
                platforms = platforms,
                englishTitle = localized.string(if (movie) "title" else "name"),
                englishDescription = localized.string("overview")
            )
            items.add(content)
        }
        return CatalogPage(items.distinctBy { it.id }, next)
    }

    /**
     * Obtiene una página de videojuegos de IGDB.
     *
     * Construye una consulta en el lenguaje de IGDB (Apicalypse) con estas condiciones:
     * valoración superior a 70, con portada, y los géneros, modos de juego y plataformas elegidos.
     * "Cooperativo" y "Multijugador" se buscan como modos de juego; cada plataforma
     * ("PlayStation", "Nintendo"…) agrupa varias consolas de IGDB.
     *
     * Las preferencias de jugadores y presupuesto se guardan en la sala, pero todavía
     * no se usan en esta consulta.
     *
     * La paginación es por ID: se piden 20 juegos ordenados de mayor a menor ID, y la
     * página siguiente empieza por debajo del último ID recibido.
     *
     * @param f Filtros de la sala.
     * @param cursor ID del último juego de la página anterior, o `null` para la primera.
     * @return La página de juegos (valoración convertida a escala de 0 a 10) y el cursor siguiente.
     * @throws IllegalStateException Si faltan `IGDB_CLIENT_ID` o `IGDB_TOKEN` en `local.properties`.
     */
    private fun games(f: Filters, cursor: Long?): CatalogPage {
        check(BuildConfig.IGDB_TOKEN.isNotBlank() && BuildConfig.IGDB_CLIENT_ID.isNotBlank()) { "Configura IGDB_CLIENT_ID e IGDB_TOKEN en local.properties." }
        val genreIds = mapOf("RPG" to 12, "Acción" to 4, "Shooter" to 5, "Indie" to 32, "Estrategia" to 15, "Deportes" to 14)
        val modeIds = mapOf("Cooperativo" to 3, "Multijugador" to 2)
        val platformIds = mapOf(
            "PlayStation" to listOf(7, 8, 9, 38, 46, 48, 167),
            "Xbox" to listOf(11, 12, 49, 169),
            "PC" to listOf(6), "Android" to listOf(34),
            "Nintendo" to listOf(4, 5, 18, 19, 20, 21, 22, 24, 33, 37, 41, 130, 508)
        )
        val conditions = mutableListOf("rating > 70", "cover != null")
        val kinds = f.genres.mapNotNull(genreIds::get); val modes = f.genres.mapNotNull(modeIds::get)
        if (kinds.isNotEmpty()) conditions += "genres = (${kinds.joinToString(",")})"
        if (modes.isNotEmpty()) conditions += "game_modes = (${modes.joinToString(",")})"
        val platforms = f.platforms.flatMap { platformIds[it].orEmpty() }.distinct()
        if (platforms.isNotEmpty()) conditions += "platforms = (${platforms.joinToString(",")})"
        // Keyset pagination: a stable ID order avoids offset limits and skipped IDs.
        if (cursor != null) conditions += "id < $cursor"
        val query = "fields name, summary, rating, cover.url, platforms.name; where ${conditions.joinToString(" & ")}; sort id desc; limit 20;"
        val json = JSONArray(request("https://api.igdb.com/v4/games", mapOf("Client-ID" to BuildConfig.IGDB_CLIENT_ID, "Authorization" to "Bearer ${BuildConfig.IGDB_TOKEN}"), query))
        val items = mutableListOf<Content>()
        for (item in json.objects()) {
            val id = item.optLong("id", -1)
            val title = item.string("name")
            if (id < 0 || title.isBlank()) continue
            val raw = item.optJSONObject("cover")?.string("url").orEmpty()
            val image = if (raw.startsWith("//")) "https:${raw.replace("t_thumb", "t_cover_big")}" else if (raw.startsWith("https://")) raw.replace("t_thumb", "t_cover_big") else ""
            val names = mutableListOf<String>()
            val platformArray = item.optJSONArray("platforms")
            if (platformArray != null) {
                for (platform in platformArray.objects()) {
                    val name = platform.string("name")
                    if (name.isNotBlank()) names.add(name)
                }
            }
            items.add(Content(
                id = "game_$id",
                title = title,
                description = item.string("summary"),
                imageUrl = image,
                rating = item.rating("rating")?.div(10),
                platforms = names
            ))
        }
        val lastId = json.objects().map { it.optLong("id", -1) }.filter { it > 0 }.minOrNull()
        val next = lastId?.takeIf { json.length() >= 20 && (cursor == null || it < cursor) }
        return CatalogPage(items.distinctBy { it.id }, next)
    }
}
