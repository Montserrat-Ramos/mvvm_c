package com.uniconet.app.domain.repository

import com.uniconet.app.domain.model.Book
import kotlinx.coroutines.flow.Flow

interface BookRepository {

    val libros: Flow<List<Book>>

    suspend fun refresh()
    suspend fun subirLibro(
        titulo: String,
        autor: String,
        categoria: String,
        archivoNombre: String = ""
    )
    suspend fun marcarDescargado(id: String)
    suspend fun eliminarLibro(id: String)
}
