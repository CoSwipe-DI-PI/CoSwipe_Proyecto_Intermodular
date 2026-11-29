package com.coswipe.app.servicio

import com.coswipe.app.domain.*
import com.coswipe.app.utilidades.GeneradorCodigo

/** Frontera de negocio para las interfaces, sin exponer Firebase ni Task. */
class SalaService(private val repo: RoomRepository) : RoomRepository by repo {
    private fun codigo(value: String) = GeneradorCodigo.normalizar(value).also {
        require(GeneradorCodigo.valido(it)) { "Introduce un código válido de seis caracteres." }
    }
    override suspend fun create(alias: String) = repo.create(RoomLogic.alias(alias))
    override suspend fun join(code: String, alias: String) = repo.join(codigo(code), RoomLogic.alias(alias))
    override suspend fun get(code: String) = repo.get(codigo(code))
    override fun observe(code: String) = repo.observe(codigo(code))
    override suspend fun configure(code: String, filters: Filters) = repo.configure(codigo(code), RoomLogic.validateFilters(filters))
    override suspend fun start(code: String, filters: Filters, deck: List<Content>) = repo.start(codigo(code), RoomLogic.validateFilters(filters), deck)
    override suspend fun vote(code: String, contentId: String, vote: Vote) = repo.vote(codigo(code), contentId, vote)
    override suspend fun finalize(code: String) = repo.finalize(codigo(code))
    override suspend fun delete(code: String) = repo.delete(codigo(code))
    override suspend fun leave(code: String) = repo.leave(codigo(code))
}
