package com.uniconet.app.data.remote.mapper

import com.uniconet.app.data.remote.dto.AnuncioDto
import com.uniconet.app.data.remote.dto.ComentarioDto
import com.uniconet.app.domain.model.Anuncio
import com.uniconet.app.domain.model.ComentarioForo

fun AnuncioDto.toDomain(): Anuncio = Anuncio(
    id = id,
    autor = autor.ifBlank { "Profesor · Maestro" },
    fecha = fecha.ifBlank { "Hoy" },
    titulo = titulo,
    contenido = contenido,
    destinatarios = destinatarios,
    likes = likes,
    meGusta = false,
    borrador = borrador,
    archivoNombre = archivoNombre
)

fun ComentarioDto.toDomain(): ComentarioForo = ComentarioForo(
    id = id,
    anuncioId = anuncioId,
    autor = autor,
    texto = texto,
    fecha = fecha.ifBlank { "Hoy" }
)
