package com.uniconet.app.domain.usecase

import com.uniconet.app.fakes.FakeAuthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LoginUseCaseTest {

    @Test
    fun `delega en el repositorio y devuelve el usuario`() = runTest {
        val repo = FakeAuthRepository()
        val caso = LoginUseCase(repo)

        val resultado = caso(
            correo = "sebas@gmail.com",
            contrasena = "sebas",
            rol = "estudiante"
        )

        assertTrue(resultado.isSuccess)
        assertEquals("sebas@gmail.com", resultado.getOrNull()?.correo)
        assertEquals("estudiante", resultado.getOrNull()?.rol)
        assertEquals(
            Triple("sebas@gmail.com", "sebas", "estudiante"),
            repo.ultimoLogin
        )
    }

    @Test
    fun `propaga el fallo del repositorio`() = runTest {
        val repo = FakeAuthRepository()
        val caso = LoginUseCase(repo)

        val resultado = caso(
            correo = "sebas@gmail.com",
            contrasena = "incorrecta",
            rol = "estudiante"
        )

        assertTrue(resultado.isFailure)
        assertEquals(
            "Contraseña incorrecta. Inténtalo de nuevo.",
            resultado.exceptionOrNull()?.message
        )
    }
}
