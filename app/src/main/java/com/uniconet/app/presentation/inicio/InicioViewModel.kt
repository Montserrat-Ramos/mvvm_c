package com.uniconet.app.presentation.inicio

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class InicioViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(InicioUiState())
    val uiState: StateFlow<InicioUiState> = _uiState.asStateFlow()

    fun onSeleccionarEstudianteClick() {
        _uiState.update { it.copy(rolSeleccionado = RolPerfil.ESTUDIANTE, error = null) }
    }

    fun onSeleccionarMaestroClick() {
        _uiState.update { it.copy(rolSeleccionado = RolPerfil.MAESTRO, error = null) }
    }
}
