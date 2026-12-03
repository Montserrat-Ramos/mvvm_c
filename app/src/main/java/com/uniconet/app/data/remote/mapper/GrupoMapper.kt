package com.uniconet.app.data.remote.mapper

import com.uniconet.app.data.remote.dto.GrupoDto
import com.uniconet.app.domain.model.GrupoEspecial

fun GrupoDto.toDomain(): GrupoEspecial = GrupoEspecial(
    id = id,
    nombre = nombre,
    integrantes = integrantes,
    estado = estado,
    descripcion = descripcion,
    fecha = fecha.ifBlank { "Pendiente de definir" },
    maestro = maestro.ifBlank { "Sin asignación registrada" }
)
