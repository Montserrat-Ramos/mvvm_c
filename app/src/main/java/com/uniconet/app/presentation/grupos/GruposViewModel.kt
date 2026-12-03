package com.uniconet.app.presentation.grupos

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.uniconet.app.UniconetApplication
import com.uniconet.app.domain.repository.GrupoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GruposViewModel(
    private val repo: GrupoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GruposUiState())
    val uiState: StateFlow<GruposUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.grupos.collect { grupos ->
                _uiState.update { it.copy(grupos = grupos) }
            }
        }
        viewModelScope.launch {
            runCatching { repo.refresh() }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
        }
    }

    fun crear(nombre: String, integrantes: String, descripcion: String, fecha: String, maestro: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, error = null) }
            runCatching { repo.crear(nombre, integrantes, descripcion, fecha, maestro) }
                .onSuccess { _uiState.update { it.copy(mensaje = "Grupo creado") } }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
            _uiState.update { it.copy(guardando = false) }
        }
    }

    fun eliminar(id: String) {
        viewModelScope.launch {
            runCatching { repo.eliminar(id) }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
        }
    }

    fun aceptar(id: String) {
        viewModelScope.launch {
            runCatching { repo.aceptar(id) }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
        }
    }

    fun denegar(id: String) {
        viewModelScope.launch {
            runCatching { repo.denegar(id) }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
        }
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val container = (application as UniconetApplication).container
                return GruposViewModel(container.grupoRepository) as T
            }
        }
    }
}
