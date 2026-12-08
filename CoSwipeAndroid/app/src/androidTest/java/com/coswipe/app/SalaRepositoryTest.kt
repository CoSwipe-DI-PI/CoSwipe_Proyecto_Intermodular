package com.coswipe.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.coswipe.app.data.repository.firebaseRepository
import com.coswipe.app.domain.*
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Prueba opt-in: crea una sala en el proyecto Firebase configurado. */
@RunWith(AndroidJUnit4::class)
class SalaRepositoryTest {
    @Test fun comprobarGestionCompletaSala() = runBlocking {
        assumeTrue("Activar explícitamente firebaseIntegration=true", InstrumentationRegistry.getArguments().getString("firebaseIntegration") == "true")
        withTimeout(120_000L) {
            val repo = requireNotNull(firebaseRepository(InstrumentationRegistry.getInstrumentation().targetContext))
            val sala = repo.create("QA anfitrión")
            try {
                assertEquals(6, sala.code.length)
                assertEquals(Phase.LOBBY, repo.get(sala.code)?.phase)
                val f = Filters(Category.TV, platforms = setOf("Netflix"))
                repo.configure(sala.code, f)
                assertEquals(f, repo.get(sala.code)?.filters)
                assertTrue(runCatching { repo.finalize(sala.code) }.exceptionOrNull() is IllegalArgumentException)
                repo.start(sala.code, f, listOf(Content("qa_card", "Tarjeta ficticia", sample = true)))
                assertEquals(Phase.VOTING, repo.get(sala.code)?.phase)
                repo.vote(sala.code, "qa_card", Vote.LIKE)
                assertTrue(repo.get(sala.code)!!.allFinished)
                repo.finalize(sala.code)
                assertEquals(Phase.FINALIZED, repo.get(sala.code)?.phase)
                assertEquals(listOf("qa_card"), repo.get(sala.code)?.matches?.map { it.id })
            } finally {
                // Si falla durante VOTACION la regla impide borrado: completar o limpiar desde consola de pruebas.
                val estado = repo.get(sala.code)?.phase
                if (estado == Phase.LOBBY || estado == Phase.FINALIZED) repo.delete(sala.code)
            }
            assertNull(repo.get(sala.code))
        }
    }
}
