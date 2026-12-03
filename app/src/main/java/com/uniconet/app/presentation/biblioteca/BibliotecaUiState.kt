package com.uniconet.app.presentation.biblioteca

import com.uniconet.app.domain.model.Book

data class BibliotecaUiState(
    val libros: List<Book> = emptyList(),
    val cargando: Boolean = false,
    val descargando: Boolean = false,
    val mensaje: String? = null,
    val error: String? = null
)
