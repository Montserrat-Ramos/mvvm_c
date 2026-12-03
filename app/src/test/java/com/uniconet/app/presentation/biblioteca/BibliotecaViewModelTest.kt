package com.uniconet.app.presentation.biblioteca

import com.uniconet.app.MainDispatcherRule
import com.uniconet.app.domain.model.Book
import com.uniconet.app.fakes.FakeBookRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BibliotecaViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val libro = Book(
        id = "b1",
        titulo = "Álgebra",
        autor = "Ana",
        categoria = "Matemáticas"
    )

    @Test
    fun `carga los libros que emite el repositorio`() = runTest {
        val repo = FakeBookRepository(listOf(libro))
        val viewModel = BibliotecaViewModel(repo) { "Descargas/algebra.pdf" }

        advanceUntilIdle()

        assertEquals(listOf(libro), viewModel.uiState.value.libros)
        assertEquals(1, repo.refrescos)
        assertFalse(viewModel.uiState.value.cargando)
    }

    @Test
    fun `descargar delega en el descargador y marca el libro`() = runTest {
        val repo = FakeBookRepository(listOf(libro))
        val viewModel = BibliotecaViewModel(repo) { "Descargas/algebra.pdf" }
        advanceUntilIdle()

        var exito: Boolean? = null
        var ruta: String? = null
        viewModel.descargarLibro(libro) { ok, r ->
            exito = ok
            ruta = r
        }
        advanceUntilIdle()

        assertEquals(true, exito)
        assertEquals("Descargas/algebra.pdf", ruta)
        assertTrue(repo.descargados.contains(libro.id))
        assertFalse(viewModel.uiState.value.descargando)
        assertEquals(
            "Descarga exitosa: Descargas/algebra.pdf",
            viewModel.uiState.value.mensaje
        )
    }
}
