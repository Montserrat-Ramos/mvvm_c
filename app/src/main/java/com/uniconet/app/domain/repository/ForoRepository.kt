package com.uniconet.app.domain.repository

import com.uniconet.app.domain.model.Anuncio
import com.uniconet.app.domain.model.ComentarioForo
import kotlinx.coroutines.flow.Flow

interface ForoRepository {

    val anuncios: Flow<List<Anuncio>>
    val comentarios: Flow<List<ComentarioForo>>

    suspend fun refresh()
    suspend fun publicar(
        titulo: String,
        contenido: String,
        destinatarios: String,
        archivoNombre: String = ""
    )
    suspend fun guardarBorrador(
        titulo: String,
        contenido: String,
        destinatarios: String,
        archivoNombre: String = ""
    )
    suspend fun eliminar(id: String)
    suspend fun toggleLike(id: String)
    suspend fun agregarComentario(anuncioId: String, autor: String, texto: String)
    suspend fun eliminarComentario(id: String)
}
