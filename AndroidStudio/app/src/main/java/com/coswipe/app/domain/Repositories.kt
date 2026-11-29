package com.coswipe.app.domain

import kotlinx.coroutines.flow.Flow

data class CatalogPage(val items: List<Content>, val nextCursor: Long?)
interface CatalogRepository {
    suspend fun getPage(filters: Filters, cursor: Long? = null): CatalogPage
    suspend fun getContent(filters: Filters): List<Content> = getPage(filters).items
}
interface RoomRepository {
    suspend fun userId(): String
    suspend fun create(alias: String = "Invitado"): Room
    suspend fun join(code: String, alias: String = "Invitado"): Room
    suspend fun get(code: String): Room?
    suspend fun configure(code: String, filters: Filters)
    fun observe(code: String): Flow<Room>
    suspend fun start(code: String, filters: Filters, deck: List<Content>)
    suspend fun vote(code: String, contentId: String, vote: Vote)
    suspend fun finalize(code: String)
    suspend fun delete(code: String)
    suspend fun leave(code: String)
}
