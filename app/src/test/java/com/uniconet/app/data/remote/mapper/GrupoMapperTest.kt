package com.uniconet.app.data.remote.mapper

import com.uniconet.app.data.remote.dto.GrupoDto
import org.junit.Assert.assertEquals
import org.junit.Test

class GrupoMapperTest {

    @Test
    fun `mapea todos los campos del grupo`() {
        val dto = GrupoDto(
            id = "g1",
            nombre = "Grupo de estudio",
            integrantes = "Ana, Luis",
            estado = "Aceptado",
            descripcion = "Preparación del examen",
            fecha = "Lunes 6 pm",
            maestro = "Profesor Ana"
        )

        val grupo = dto.toDomain()

        assertEquals("g1", grupo.id)
        assertEquals("Grupo de estudio", grupo.nombre)
        assertEquals("Ana, Luis", grupo.integrantes)
        assertEquals("Aceptado", grupo.estado)
        assertEquals("Preparación del examen", grupo.descripcion)
        assertEquals("Lunes 6 pm", grupo.fecha)
        assertEquals("Profesor Ana", grupo.maestro)
    }

    @Test
    fun `conserva los valores por defecto del dto`() {
        val dto = GrupoDto(id = "g2", nombre = "Sin fecha", integrantes = "Uno")

        val grupo = dto.toDomain()

        assertEquals("Pendiente", grupo.estado)
        assertEquals("Pendiente de definir", grupo.fecha)
        assertEquals("Sin asignación registrada", grupo.maestro)
    }
}
