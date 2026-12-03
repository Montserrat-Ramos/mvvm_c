package com.uniconet.app.presentation.biblioteca

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.uniconet.app.UniconetApplication
import com.uniconet.app.domain.model.Book
import com.uniconet.app.domain.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


class BibliotecaViewModel(
    private val repo: BookRepository,
    private val descargar: suspend (Book) -> String
) : ViewModel() {

    private val _uiState = MutableStateFlow(BibliotecaUiState())
    val uiState: StateFlow<BibliotecaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.libros.collect { libros ->
                _uiState.update { it.copy(libros = libros) }
            }
        }
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            runCatching { repo.refresh() }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
            _uiState.update { it.copy(cargando = false) }
        }
    }

    fun subirLibro(titulo: String, autor: String, categoria: String, archivoNombre: String = "") {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            runCatching { repo.subirLibro(titulo, autor, categoria, archivoNombre) }
                .onSuccess { _uiState.update { it.copy(mensaje = "Libro publicado correctamente") } }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
            _uiState.update { it.copy(cargando = false) }
        }
    }

    fun descargarLibro(book: Book, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(descargando = true, error = null) }
            try {
                val ruta = descargar(book)
                repo.marcarDescargado(book.id)
                _uiState.update { it.copy(descargando = false, mensaje = "Descarga exitosa: $ruta") }
                onResult(true, ruta)
            } catch (e: Exception) {
                _uiState.update { it.copy(descargando = false, error = e.message) }
                onResult(false, e.message)
            }
        }
    }

    fun eliminarLibro(id: String) {
        viewModelScope.launch {
            runCatching { repo.eliminarLibro(id) }
                .onFailure { e -> _uiState.update { it.copy(error = e.message) } }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null, error = null) }
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val container = (application as UniconetApplication).container
                return BibliotecaViewModel(container.bookRepository, container.descargarLibro) as T
            }
        }
    }
}
