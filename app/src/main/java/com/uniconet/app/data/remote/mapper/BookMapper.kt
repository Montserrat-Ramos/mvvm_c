package com.uniconet.app.data.remote.mapper

import com.uniconet.app.data.remote.dto.BookDto
import com.uniconet.app.domain.model.Book

fun BookDto.toDomain(): Book = Book(
    id = id,
    titulo = titulo,
    autor = autor,
    categoria = categoria.ifBlank { "General" },
    estado = estado.ifBlank { "Disponible" },
    paginas = paginas,
    archivoNombre = archivoNombre
)
