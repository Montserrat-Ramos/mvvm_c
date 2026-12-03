package com.uniconet.app.data.remote.mapper

import com.uniconet.app.data.remote.dto.BookDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class BookMapperTest {

    @Test
    fun `mapea todos los campos del dto`() {
        val dto = BookDto(
            id = "b1",
            titulo = "Álgebra",
            autor = "Autor",
            categoria = "Matemáticas",
            estado = "Prestado",
            paginas = "120",
            archivoNombre = "algebra.pdf"
        )

        val book = dto.toDomain()

        assertEquals("b1", book.id)
        assertEquals("Álgebra", book.titulo)
        assertEquals("Autor", book.autor)
        assertEquals("Matemáticas", book.categoria)
        assertEquals("Prestado", book.estado)
        assertEquals("120", book.paginas)
        assertEquals("algebra.pdf", book.archivoNombre)
        assertFalse(book.descargado)
    }

    @Test
    fun `aplica valores por defecto cuando categoria y estado vienen vacios`() {
        val dto = BookDto(id = "b2", titulo = "Física", autor = "Otro", categoria = "", estado = "")

        val book = dto.toDomain()

        assertEquals("General", book.categoria)
        assertEquals("Disponible", book.estado)
    }
}
