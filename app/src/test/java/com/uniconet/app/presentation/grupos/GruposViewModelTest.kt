package com.uniconet.app.presentation.grupos

import com.uniconet.app.MainDispatcherRule
import com.uniconet.app.domain.model.GrupoEspecial
import com.uniconet.app.fakes.FakeGrupoRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GruposViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val grupo = GrupoEspecial(
        id = "g1",
        nombre = "Grupo de estudio",
        integrantes = "Ana, Luis",
        estado = "Pendiente",
        descripcion = "Preparación"
    )

    @Test
    fun `carga los grupos del repositorio`() = runTest {
        val repo = FakeGrupoRepository(listOf(grupo))
        val viewModel = GruposViewModel(repo)

        advanceUntilIdle()

        assertEquals(listOf(grupo), viewModel.uiState.value.grupos)
        assertEquals(1, repo.refrescos)
    }

    @Test
    fun `crear delega y agrega el grupo`() = runTest {
        val repo = FakeGrupoRepository()
        val viewModel = GruposViewModel(repo)
        advanceUntilIdle()

        viewModel.crear(
            nombre = "Nuevo grupo",
            integrantes = "Ana",
            descripcion = "Estudio",
            fecha = "Lunes",
            maestro = "Profesor"
        )
        advanceUntilIdle()

        assertEquals(listOf("Nuevo grupo"), repo.creados)
        assertEquals("Grupo creado", viewModel.uiState.value.mensaje)
        assertFalse(viewModel.uiState.value.guardando)
        assertEquals(1, viewModel.uiState.value.grupos.size)
    }

    @Test
    fun `aceptar y denegar actualizan el estado del grupo`() = runTest {
        val repo = FakeGrupoRepository(listOf(grupo))
        val viewModel = GruposViewModel(repo)
        advanceUntilIdle()

        viewModel.aceptar(grupo.id)
        advanceUntilIdle()
        assertEquals("Aceptado", viewModel.uiState.value.grupos.first().estado)

        viewModel.denegar(grupo.id)
        advanceUntilIdle()
        assertEquals("Denegado", viewModel.uiState.value.grupos.first().estado)
    }
}
