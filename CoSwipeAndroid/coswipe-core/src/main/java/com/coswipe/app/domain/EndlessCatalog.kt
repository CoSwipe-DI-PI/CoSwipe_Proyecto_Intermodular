package com.coswipe.app.domain

/**
 * Recorre el catálogo de TMDB o IGDB página a página para que la votación
 * en modo local no se acabe nunca.
 *
 * Cada llamada a [nextBatch] devuelve la siguiente tanda de tarjetas que aún no se
 * han mostrado. Cuando se llega al final del catálogo, vuelve a empezar desde la
 * primera página, porque un catálogo finito no puede ofrecer títulos nuevos para siempre.
 *
 * Solo se usa en salas locales (un único usuario). Las salas online usan un mazo fijo.
 *
 * @param repository Fuente del catálogo (normalmente, `ContentRepository`).
 * @param filters Filtros de la sala: categoría, géneros y plataformas.
 */
/** A local session walks the real catalog, skipping repeated IDs until the catalog ends. */
class EndlessCatalog(private val repository: CatalogRepository, private val filters: Filters) {

    /** Cursor de la siguiente página a pedir, o `null` para empezar por la primera. */
    private var cursor: Long? = null

    /** `true` cuando la última página recibida era la final del catálogo. */
    private var atEnd = false

    /** IDs de las tarjetas ya mostradas en esta vuelta, para no repetirlas. */
    private val seen = mutableSetOf<String>()

    /**
     * Devuelve la siguiente tanda de tarjetas que aún no se han mostrado.
     *
     * Pide páginas al catálogo hasta encontrar alguna tarjeta nueva. Descarta
     * las repetidas y las que no tienen ID. Si llega al final, empieza otra vuelta
     * desde la primera página.
     *
     * @return Tarjetas nuevas, o una lista vacía si el catálogo no tiene ningún resultado
     * para estos filtros (en ese caso se puede volver a llamar más tarde para reintentar).
     * @throws IllegalStateException Si la API devuelve el mismo cursor y el catálogo no avanza.
     */
    suspend fun nextBatch(): List<Content> {
        var restarted = false
        while (true) {
            if (atEnd) {
                // A finite catalog cannot offer unique titles forever. Start another round.
                if (seen.isEmpty() || restarted) {
                    seen.clear()
                    cursor = null
                    atEnd = false
                    return emptyList()
                }
                seen.clear()
                cursor = null
                atEnd = false
                restarted = true
            }
            val page = repository.getPage(filters, cursor)
            val next = page.nextCursor
            check(next == null || next != cursor) { "El catálogo no pudo avanzar." }
            val fresh = page.items.distinctBy { it.id }.filter { it.id.isNotBlank() && it.id !in seen }
            cursor = next
            atEnd = next == null
            if (fresh.isNotEmpty()) {
                seen.addAll(fresh.map { it.id })
                return fresh
            }
        }
    }
}