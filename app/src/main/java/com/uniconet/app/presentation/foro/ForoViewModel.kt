package com.uniconet.app.presentation.foro

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.uniconet.app.UniconetApplication
import com.uniconet.app.domain.repository.ForoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ForoViewModel(
    private val repo: ForoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForoUiState())
    val uiState: StateFlow<ForoUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.anuncios.collect { anuncios ->
                _uiState.update { it.copy(anuncios = anuncios) }
            }
        }
        viewModelScope.launch {
            repo.comentarios.collect { comentarios ->
                _uiState.update { it.copy(comentarios = comentarios) }
            }
        }
        viewModelScope.launch {
            runCatching { repo.refresh() }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
        }
    }

    fun publicar(titulo: String, contenido: String, destinatarios: String, archivoNombre: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(publicando = true, error = null) }
            runCatching { repo.publicar(titulo, contenido, destinatarios, archivoNombre) }
                .onSuccess { _uiState.update { it.copy(mensaje = "Anuncio publicado") } }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
            _uiState.update { it.copy(publicando = false) }
        }
    }

    fun guardarBorrador(titulo: String, contenido: String, destinatarios: String, archivoNombre: String = "") {
        viewModelScope.launch {
            runCatching { repo.guardarBorrador(titulo, contenido, destinatarios, archivoNombre) }
                .onSuccess { _uiState.update { it.copy(mensaje = "Borrador guardado") } }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
        }
    }

    fun eliminar(id: String) {
        viewModelScope.launch {
            runCatching { repo.eliminar(id) }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
        }
    }

    fun toggleLike(id: String) {
        viewModelScope.launch {
            runCatching { repo.toggleLike(id) }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
        }
    }

    fun agregarComentario(anuncioId: String, autor: String, texto: String) {
        viewModelScope.launch {
            runCatching { repo.agregarComentario(anuncioId, autor, texto) }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
        }
    }

    fun eliminarComentario(id: String) {
        viewModelScope.launch {
            runCatching { repo.eliminarComentario(id) }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
        }
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val container = (application as UniconetApplication).container
                return ForoViewModel(container.foroRepository) as T
            }
        }
    }
}
