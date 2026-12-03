package com.uniconet.app.fakes

import com.uniconet.app.domain.model.Anuncio
import com.uniconet.app.domain.model.ComentarioForo
import com.uniconet.app.domain.repository.ForoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeForoRepository(
    anunciosIniciales: List<Anuncio> = emptyList(),
    comentariosIniciales: List<ComentarioForo> = emptyList()
) : ForoRepository {

    private val _anuncios = MutableStateFlow(anunciosIniciales)
    private val _comentarios = MutableStateFlow(comentariosIniciales)

    override val anuncios: Flow<List<Anuncio>> = _anuncios.asStateFlow()
    override val comentarios: Flow<List<ComentarioForo>> = _comentarios.asStateFlow()

    var refrescos = 0
    val publicados = mutableListOf<String>()
    val borradores = mutableListOf<String>()
    val eliminados = mutableListOf<String>()
    val likes = mutableListOf<String>()
    val comentariosAgregados = mutableListOf<String>()
    val comentariosEliminados = mutableListOf<String>()

    override suspend fun refresh() {
        refrescos++
    }

    override suspend fun publicar(titulo: String, contenido: String, destinatarios: String, archivoNombre: String) {
        publicados += titulo
        _anuncios.value = _anuncios.value + Anuncio(
            id = "fake_${_anuncios.value.size + 1}",
            autor = "Fake",
            fecha = "Hoy",
            titulo = titulo,
            contenido = contenido,
            destinatarios = destinatarios,
            archivoNombre = archivoNombre
        )
    }

    override suspend fun guardarBorrador(titulo: String, contenido: String, destinatarios: String, archivoNombre: String) {
        borradores += titulo
        _anuncios.value = _anuncios.value + Anuncio(
            id = "borrador_${_anuncios.value.size + 1}",
            autor = "Borrador",
            fecha = "Hoy",
            titulo = titulo,
            contenido = contenido,
            destinatarios = destinatarios,
            borrador = true,
            archivoNombre = archivoNombre
        )
    }

    override suspend fun eliminar(id: String) {
        eliminados += id
        _anuncios.value = _anuncios.value.filterNot { it.id == id }
    }

    override suspend fun toggleLike(id: String) {
        likes += id
        _anuncios.value = _anuncios.value.map {
            if (it.id == id) it.copy(meGusta = !it.meGusta, likes = it.likes + if (it.meGusta) -1 else 1) else it
        }
    }

    override suspend fun agregarComentario(anuncioId: String, autor: String, texto: String) {
        comentariosAgregados += texto
        _comentarios.value = _comentarios.value + ComentarioForo(
            id = "comentario_${_comentarios.value.size + 1}",
            anuncioId = anuncioId,
            autor = autor,
            texto = texto
        )
    }

    override suspend fun eliminarComentario(id: String) {
        comentariosEliminados += id
        _comentarios.value = _comentarios.value.filterNot { it.id == id }
    }
}
