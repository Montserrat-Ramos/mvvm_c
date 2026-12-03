package com.uniconet.app.domain.usecase

import com.uniconet.app.domain.model.Usuario
import com.uniconet.app.domain.repository.AuthRepository

/**
 * Caso de uso de inicio de sesión. Los ViewModels no conocen el repositorio
 * concreto: solo invocan esta regla de negocio.
 */
class LoginUseCase(private val authRepository: AuthRepository) {

    suspend operator fun invoke(correo: String, contrasena: String, rol: String): Result<Usuario> =
        authRepository.login(correo, contrasena, rol)
}
