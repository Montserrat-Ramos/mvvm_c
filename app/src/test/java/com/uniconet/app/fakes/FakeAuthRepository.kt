package com.uniconet.app.fakes

import com.uniconet.app.domain.model.Usuario
import com.uniconet.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeAuthRepository(
    passEstudianteInicial: String = "sebas",
    passMaestroInicial: String = "maestro123",
    sesionEstudianteInicial: Boolean = false,
    sesionMaestroInicial: Boolean = false
) : AuthRepository {

    private val _passEstudiante = MutableStateFlow(passEstudianteInicial)
    private val _passMaestro = MutableStateFlow(passMaestroInicial)
    private val _sesionEstudiante = MutableStateFlow(sesionEstudianteInicial)
    private val _sesionMaestro = MutableStateFlow(sesionMaestroInicial)

    override val passEstudiante: Flow<String> = _passEstudiante.asStateFlow()
    override val passMaestro: Flow<String> = _passMaestro.asStateFlow()
    override val sesionEstudianteActiva: Flow<Boolean> = _sesionEstudiante.asStateFlow()
    override val sesionMaestroActiva: Flow<Boolean> = _sesionMaestro.asStateFlow()

    var vecesCerrarEstudiante = 0
    var vecesCerrarMaestro = 0
    var ultimoLogin: Triple<String, String, String>? = null

    override suspend fun login(correo: String, contrasena: String, rol: String): Result<Usuario> {
        ultimoLogin = Triple(correo, contrasena, rol)
        val esEstudiante = rol.equals("estudiante", ignoreCase = true)
        val passEsperada = if (esEstudiante) _passEstudiante.value else _passMaestro.value
        return if (contrasena == passEsperada) {
            Result.success(Usuario(correo = correo, rol = rol, token = "fake-token"))
        } else {
            Result.failure(IllegalArgumentException("Contraseña incorrecta. Inténtalo de nuevo."))
        }
    }

    override suspend fun setPassEstudiante(nueva: String) {
        _passEstudiante.value = nueva
    }

    override suspend fun setPassMaestro(nueva: String) {
        _passMaestro.value = nueva
    }

    override suspend fun setSesionEstudiante(activa: Boolean) {
        _sesionEstudiante.value = activa
    }

    override suspend fun setSesionMaestro(activa: Boolean) {
        _sesionMaestro.value = activa
    }

    override suspend fun cerrarSesionEstudiante() {
        vecesCerrarEstudiante++
        _sesionEstudiante.value = false
    }

    override suspend fun cerrarSesionMaestro() {
        vecesCerrarMaestro++
        _sesionMaestro.value = false
    }
}
