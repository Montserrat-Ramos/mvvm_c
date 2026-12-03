package com.uniconet.app.presentation.estudiante

import com.uniconet.app.MainDispatcherRule
import com.uniconet.app.domain.usecase.LoginUseCase
import com.uniconet.app.fakes.FakeAuthRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EstudianteViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun crearViewModel(
        repo: FakeAuthRepository = FakeAuthRepository()
    ): EstudianteViewModel = EstudianteViewModel(repo, LoginUseCase(repo))

    @Test
    fun `estado inicial vacio y sin sesion`() {
        val viewModel = crearViewModel()

        val state = viewModel.uiState.value

        assertEquals("", state.correo)
        assertEquals("", state.contrasena)
        assertNull(state.error)
        assertFalse(state.sesionActiva)
        assertFalse(state.cargando)
    }

    @Test
    fun `escribir correo o contrasena limpia el error`() = runTest {
        val viewModel = crearViewModel()
        advanceUntilIdle()

        viewModel.onContrasenaChange("mala")
        viewModel.onIniciarClick()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.error != null)

        viewModel.onCorreoChange("sebas@gmail.com")

        assertNull(viewModel.uiState.value.error)
        assertEquals("sebas@gmail.com", viewModel.uiState.value.correo)
    }

    @Test
    fun `login exitoso activa la sesion y llama al callback`() = runTest {
        val repo = FakeAuthRepository()
        val viewModel = crearViewModel(repo)
        advanceUntilIdle()

        viewModel.onCorreoChange("sebas@gmail.com")
        viewModel.onContrasenaChange("sebas")

        var navego = false
        viewModel.onIniciarClick { navego = true }
        advanceUntilIdle()

        assertTrue(navego)
        assertTrue(viewModel.uiState.value.sesionActiva)
        assertNull(viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.cargando)
        assertEquals(
            Triple("sebas@gmail.com", "sebas", "estudiante"),
            repo.ultimoLogin
        )
    }

    @Test
    fun `login fallido muestra error y no navega`() = runTest {
        val viewModel = crearViewModel()
        advanceUntilIdle()

        viewModel.onCorreoChange("sebas@gmail.com")
        viewModel.onContrasenaChange("incorrecta")

        var navego = false
        viewModel.onIniciarClick { navego = true }
        advanceUntilIdle()

        assertFalse(navego)
        assertFalse(viewModel.uiState.value.sesionActiva)
        assertFalse(viewModel.uiState.value.cargando)
        assertEquals(
            "Contraseña incorrecta. Inténtalo de nuevo.",
            viewModel.uiState.value.error
        )
    }

    @Test
    fun `refleja la sesion ya guardada en el repositorio`() = runTest {
        val repo = FakeAuthRepository(sesionEstudianteInicial = true)
        val viewModel = crearViewModel(repo)

        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.sesionActiva)
    }

    @Test
    fun `cerrar sesion delega en el repositorio`() = runTest {
        val repo = FakeAuthRepository(sesionEstudianteInicial = true)
        val viewModel = crearViewModel(repo)
        advanceUntilIdle()

        viewModel.cerrarSesion()
        advanceUntilIdle()

        assertEquals(1, repo.vecesCerrarEstudiante)
        assertFalse(viewModel.uiState.value.sesionActiva)
    }

    @Test
    fun `cambiar contrasena actualiza el repositorio`() = runTest {
        val repo = FakeAuthRepository()
        val viewModel = crearViewModel(repo)
        advanceUntilIdle()

        val resultado = viewModel.cambiarContrasena(
            actual = "sebas",
            nueva = "nueva123",
            confirmar = "nueva123"
        )
        advanceUntilIdle()

        assertTrue(resultado)
        assertNull(viewModel.uiState.value.error)
        assertEquals("nueva123", repo.passEstudiante.first())
    }

    @Test
    fun `cambiar contrasena rechaza actual incorrecta o confirmacion distinta`() = runTest {
        val viewModel = crearViewModel()
        advanceUntilIdle()

        assertFalse(viewModel.cambiarContrasena("mala", "nueva123", "nueva123"))
        assertEquals(
            "La contraseña actual es incorrecta",
            viewModel.uiState.value.error
        )

        assertFalse(viewModel.cambiarContrasena("sebas", "nueva123", "otra"))
        assertEquals(
            "Las contraseñas nuevas no coinciden",
            viewModel.uiState.value.error
        )
    }

    @Test
    fun `recuperar contrasena valida la longitud y la confirmacion`() = runTest {
        val repo = FakeAuthRepository()
        val viewModel = crearViewModel(repo)
        advanceUntilIdle()

        assertFalse(viewModel.recuperarContrasena("123", "123"))
        assertEquals(
            "La nueva contraseña debe tener mínimo 4 caracteres",
            viewModel.uiState.value.error
        )

        assertTrue(viewModel.recuperarContrasena("nueva123", "nueva123"))
        advanceUntilIdle()
        assertEquals("nueva123", repo.passEstudiante.first())
    }
}
