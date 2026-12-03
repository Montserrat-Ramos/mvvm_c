package com.uniconet.app.presentation.foro

import com.uniconet.app.MainDispatcherRule
import com.uniconet.app.domain.model.Anuncio
import com.uniconet.app.domain.model.ComentarioForo
import com.uniconet.app.fakes.FakeForoRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ForoViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val anuncio = Anuncio(
        id = "a1",
        autor = "Profesor",
        fecha = "Hoy",
        titulo = "Examen",
        contenido = "El lunes"
    )

    private val comentario = ComentarioForo(
        id = "c1",
        anuncioId = "a1",
        autor = "Estudiante",
        texto = "Gracias"
    )

    @Test
    fun `carga anuncios y comentarios del repositorio`() = runTest {
        val repo = FakeForoRepository(
            anunciosIniciales = listOf(anuncio),
            comentariosIniciales = listOf(comentario)
        )
        val viewModel = ForoViewModel(repo)

        advanceUntilIdle()

        assertEquals(listOf(anuncio), viewModel.uiState.value.anuncios)
        assertEquals(listOf(comentario), viewModel.uiState.value.comentarios)
        assertEquals(1, repo.refrescos)
    }

    @Test
    fun `publicar delega y deja mensaje de exito`() = runTest {
        val repo = FakeForoRepository()
        val viewModel = ForoViewModel(repo)
        advanceUntilIdle()

        viewModel.publicar("Nuevo aviso", "Contenido", "Todos")
        advanceUntilIdle()

        assertEquals(listOf("Nuevo aviso"), repo.publicados)
        assertEquals("Anuncio publicado", viewModel.uiState.value.mensaje)
        assertFalse(viewModel.uiState.value.publicando)
        assertEquals(1, viewModel.uiState.value.anuncios.size)
    }

    @Test
    fun `guardar borrador delega en el repositorio`() = runTest {
        val repo = FakeForoRepository()
        val viewModel = ForoViewModel(repo)
        advanceUntilIdle()

        viewModel.guardarBorrador("Borrador", "Contenido", "Todos")
        advanceUntilIdle()

        assertEquals(listOf("Borrador"), repo.borradores)
        assertEquals("Borrador guardado", viewModel.uiState.value.mensaje)
    }
}
