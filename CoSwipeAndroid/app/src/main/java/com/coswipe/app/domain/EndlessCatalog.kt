package com.coswipe.app.domain

/** A local session walks the real catalog, skipping repeated IDs until the catalog ends. */
class EndlessCatalog(private val repository: CatalogRepository, private val filters: Filters) {
    private var cursor: Long? = null
    private var atEnd = false
    private val seen = mutableSetOf<String>()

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
