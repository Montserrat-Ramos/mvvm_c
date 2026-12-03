package com.uniconet.app.data.remote.mapper

import com.uniconet.app.data.remote.dto.AnuncioDto
import com.uniconet.app.data.remote.dto.ComentarioDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class ForoMapperTest {

    @Test
    fun `mapea todos los campos del anuncio`() {
        val dto = AnuncioDto(
            id = "a1",
            autor = "Profesor · Ana",
            fecha = "12/05",
            titulo = "Examen",
            contenido = "El examen será el lunes",
            destinatarios = "Grupo A",
            likes = 5,
            borrador = true,
            archivoNombre = "guia.pdf"
        )

        val anuncio = dto.toDomain()

        assertEquals("a1", anuncio.id)
        assertEquals("Profesor · Ana", anuncio.autor)
        assertEquals("12/05", anuncio.fecha)
        assertEquals("Examen", anuncio.titulo)
        assertEquals("El examen será el lunes", anuncio.contenido)
        assertEquals("Grupo A", anuncio.destinatarios)
        assertEquals(5, anuncio.likes)
        assertEquals("guia.pdf", anuncio.archivoNombre)
        assertEquals(true, anuncio.borrador)
        assertFalse(anuncio.meGusta)
    }

    @Test
    fun `aplica autor y fecha por defecto cuando vienen vacios`() {
        val dto = AnuncioDto(id = "a2", titulo = "Aviso", contenido = "Sin autor")

        val anuncio = dto.toDomain()

        assertEquals("Profesor · Maestro", anuncio.autor)
        assertEquals("Hoy", anuncio.fecha)
    }

    @Test
    fun `mapea comentario con fecha por defecto`() {
        val dto = ComentarioDto(
            id = "c1",
            anuncioId = "a1",
            autor = "Estudiante",
            texto = "Gracias"
        )

        val comentario = dto.toDomain()

        assertEquals("c1", comentario.id)
        assertEquals("a1", comentario.anuncioId)
        assertEquals("Estudiante", comentario.autor)
        assertEquals("Gracias", comentario.texto)
        assertEquals("Hoy", comentario.fecha)
    }
}
