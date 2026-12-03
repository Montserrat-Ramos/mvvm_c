package com.uniconet.app.fakes

import com.uniconet.app.domain.model.Book
import com.uniconet.app.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeBookRepository(
    librosIniciales: List<Book> = emptyList()
) : BookRepository {

    private val _libros = MutableStateFlow(librosIniciales)
    override val libros: Flow<List<Book>> = _libros.asStateFlow()

    var refrescos = 0
    val subidos = mutableListOf<String>()
    val descargados = mutableListOf<String>()
    val eliminados = mutableListOf<String>()

    override suspend fun refresh() {
        refrescos++
    }

    override suspend fun subirLibro(titulo: String, autor: String, categoria: String, archivoNombre: String) {
        subidos += titulo
        _libros.value = _libros.value + Book(
            id = "fake_${_libros.value.size + 1}",
            titulo = titulo,
            autor = autor,
            categoria = categoria,
            archivoNombre = archivoNombre
        )
    }

    override suspend fun marcarDescargado(id: String) {
        descargados += id
        _libros.value = _libros.value.map { if (it.id == id) it.copy(descargado = true) else it }
    }

    override suspend fun eliminarLibro(id: String) {
        eliminados += id
        _libros.value = _libros.value.filterNot { it.id == id }
    }

    fun emitir(libros: List<Book>) {
        _libros.value = libros
    }
}
