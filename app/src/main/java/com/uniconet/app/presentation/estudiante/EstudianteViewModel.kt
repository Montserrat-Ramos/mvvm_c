package com.uniconet.app.presentation.estudiante

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.uniconet.app.UniconetApplication
import com.uniconet.app.core.util.Constantes
import com.uniconet.app.domain.repository.AuthRepository
import com.uniconet.app.domain.usecase.LoginUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EstudianteViewModel(
    private val repo: AuthRepository,
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(EstudianteUiState())
    val uiState: StateFlow<EstudianteUiState> = _uiState.asStateFlow()

    private var passActual = Constantes.PASS_ESTUDIANTE_DEFAULT

    init {
        viewModelScope.launch {
            repo.passEstudiante.collect { passActual = it }
        }
        viewModelScope.launch {
            repo.sesionEstudianteActiva.collect { activa ->
                _uiState.update { it.copy(sesionActiva = activa) }
            }
        }
    }

    fun onCorreoChange(nuevo: String) {
        _uiState.update { it.copy(correo = nuevo, error = null) }
    }

    fun onContrasenaChange(nueva: String) {
        _uiState.update { it.copy(contrasena = nueva, error = null) }
    }

    fun onIniciarClick(onExito: () -> Unit = {}) {
        val estado = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            loginUseCase(estado.correo, estado.contrasena, Constantes.ROL_ESTUDIANTE)
                .onSuccess {
                    _uiState.update { it.copy(cargando = false, sesionActiva = true, error = null) }
                    onExito()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            error = e.message ?: "No se pudo iniciar sesión"
                        )
                    }
                }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch { repo.cerrarSesionEstudiante() }
    }

    fun cambiarContrasena(actual: String, nueva: String, confirmar: String): Boolean {
        if (actual != passActual) {
            _uiState.update { it.copy(error = "La contraseña actual es incorrecta") }
            return false
        }
        if (nueva.length < Constantes.MIN_PASS_LENGTH) {
            _uiState.update { it.copy(error = "La nueva contraseña debe tener mínimo ${Constantes.MIN_PASS_LENGTH} caracteres") }
            return false
        }
        if (nueva != confirmar) {
            _uiState.update { it.copy(error = "Las contraseñas nuevas no coinciden") }
            return false
        }
        viewModelScope.launch {
            repo.setPassEstudiante(nueva)
        }
        passActual = nueva
        _uiState.update { it.copy(error = null) }
        return true
    }

    fun recuperarContrasena(nueva: String, confirmar: String): Boolean {
        if (nueva.length < Constantes.MIN_PASS_LENGTH) {
            _uiState.update { it.copy(error = "La nueva contraseña debe tener mínimo ${Constantes.MIN_PASS_LENGTH} caracteres") }
            return false
        }
        if (nueva != confirmar) {
            _uiState.update { it.copy(error = "Las contraseñas nuevas no coinciden") }
            return false
        }
        viewModelScope.launch {
            repo.setPassEstudiante(nueva)
        }
        passActual = nueva
        _uiState.update { it.copy(error = null) }
        return true
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val container = (application as UniconetApplication).container
                return EstudianteViewModel(container.authRepository, container.loginUseCase) as T
            }
        }
    }
}
