package com.coswipe.app.servicio

import com.coswipe.app.domain.*
import com.coswipe.app.utilidades.GeneradorCodigo

/**
 * Capa de servicio entre la interfaz de usuario y el repositorio de salas.
 *
 * Implementa [RoomRepository] delegando en otro repositorio (Firebase o demo),
 * pero antes de cada operación limpia y valida los datos que introduce el usuario.
 * Así, los errores de formato se detectan con un mensaje claro antes de llegar a
 * Firestore, y las pantallas no dependen de Firebase.
 *
 * Validaciones que añade:
 * - **Código de sala:** se quitan los espacios y se pasa a mayúsculas
 *   (por ejemplo, `"ab3 k9p"` → `"AB3K9P"`) y se comprueba que tenga 6 caracteres válidos.
 * - **Alias:** se limpia con [RoomLogic.alias] (de 1 a 24 caracteres; si está vacío, "Invitado").
 * - **Filtros:** se comprueban con [RoomLogic.validateFilters] antes de configurar o iniciar la sala.
 *
 * [userId] no se sobrescribe y se delega directamente en el repositorio.
 *
 * @param repo Repositorio real que guarda las salas, por ejemplo `FirebaseRoomRepository`.
 * @throws IllegalArgumentException Cualquier operación la lanza si el código, el alias
 * o los filtros no son válidos.
 */
class SalaService(private val repo: RoomRepository) : RoomRepository by repo {
    /**
     * Normaliza y valida un código de sala introducido por el usuario.
     *
     * @param value Código tal como lo escribió el usuario.
     * @return El código sin espacios y en mayúsculas.
     * @throws IllegalArgumentException Si no tiene 6 caracteres válidos.
     */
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
