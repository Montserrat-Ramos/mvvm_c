package com.uniconet.app.data.repository

import android.content.Context
import com.uniconet.app.data.local.database.dao.AnuncioDao
import com.uniconet.app.data.local.database.dao.ComentarioDao
import com.uniconet.app.data.local.database.entity.AnuncioEntity
import com.uniconet.app.data.local.database.entity.ComentarioEntity
import com.uniconet.app.data.remote.api.UniconetApi
import com.uniconet.app.data.remote.dto.AddComentarioRequest
import com.uniconet.app.data.remote.dto.PublishAnuncioRequest
import com.uniconet.app.data.remote.mapper.toDomain
import com.uniconet.app.di.NetworkModule
import com.uniconet.app.domain.model.Anuncio
import com.uniconet.app.domain.model.ComentarioForo
import com.uniconet.app.domain.repository.ForoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Sincroniza anuncios con la API; mantiene borradores/likes/comentarios locales en Room.
class ForoRepositoryImpl(
    private val context: Context,
    private val api: UniconetApi = NetworkModule.createApi(),
    private val anuncioDao: AnuncioDao? = null,
    private val comentarioDao: ComentarioDao? = null
) : ForoRepository {

    override val anuncios: Flow<List<Anuncio>> =
        requireAnuncioDao().observarTodos().map { list -> list.map { it.toDomain() } }

    override val comentarios: Flow<List<ComentarioForo>> =
        requireComentarioDao().observarTodos().map { list -> list.map { it.toDomain() } }

    override suspend fun refresh() {
        runCatching {
            val remotos = api.getAnuncios().map { it.toDomain() }
            val locales = requireAnuncioDao().obtenerTodos().map { it.toDomain() }
            val borradoresLocales = locales.filter { it.borrador }
            val likesLocales = locales.associate { it.id to Pair(it.likes, it.meGusta) }
            val merged = remotos.map { r ->
                val local = likesLocales[r.id]
                if (local != null) r.copy(likes = local.first, meGusta = local.second) else r
            }
            requireAnuncioDao().reemplazarTodos((borradoresLocales + merged).map { it.toEntity() })
        }
    }

    override suspend fun publicar(titulo: String, contenido: String, destinatarios: String, archivoNombre: String) {
        val ok = runCatching {
            api.publishAnuncio(
                PublishAnuncioRequest(
                    titulo = titulo.trim(),
                    contenido = contenido.trim(),
                    destinatarios = destinatarios.trim(),
                    archivoNombre = archivoNombre.trim()
                )
            )
        }.isSuccess
        if (ok) {
            refresh()
        } else {
            val nuevo = AnuncioEntity(
                id = "a_${System.currentTimeMillis()}",
                autor = "Profesor · Maestro",
                fecha = "Hoy",
                titulo = titulo.trim(),
                contenido = contenido.trim(),
                destinatarios = destinatarios.trim(),
                likes = 0,
                meGusta = false,
                borrador = false,
                archivoNombre = archivoNombre.trim()
            )
            requireAnuncioDao().insertar(nuevo)
        }
    }

    override suspend fun guardarBorrador(titulo: String, contenido: String, destinatarios: String, archivoNombre: String) {
        val nuevo = AnuncioEntity(
            id = "a_${System.currentTimeMillis()}",
            autor = "Borrador",
            fecha = "Hoy",
            titulo = titulo.trim(),
            contenido = contenido.trim(),
            destinatarios = destinatarios.trim(),
            likes = 0,
            borrador = true,
            archivoNombre = archivoNombre.trim()
        )
        requireAnuncioDao().insertar(nuevo)
    }

    override suspend fun eliminar(id: String) {
        val ok = runCatching { api.deleteAnuncio(id) }.isSuccess
        if (ok) refresh() else requireAnuncioDao().eliminarPorId(id)
    }

    override suspend fun toggleLike(id: String) {
        val actual = requireAnuncioDao().obtenerTodos().firstOrNull { it.id == id } ?: return
        val actualizado = actual.copy(
            meGusta = !actual.meGusta,
            likes = actual.likes + if (!actual.meGusta) 1 else -1
        )
        requireAnuncioDao().insertar(actualizado)
    }

    override suspend fun agregarComentario(anuncioId: String, autor: String, texto: String) {
        val ok = runCatching {
            api.addComentario(anuncioId, AddComentarioRequest(autor = autor, texto = texto.trim()))
        }.isSuccess
        if (!ok) {
            val nuevo = ComentarioEntity(
                id = "c_${System.currentTimeMillis()}",
                anuncioId = anuncioId,
                autor = autor,
                texto = texto.trim()
            )
            requireComentarioDao().insertar(nuevo)
        }
    }

    override suspend fun eliminarComentario(id: String) {
        requireComentarioDao().eliminarPorId(id)
    }

    private fun requireAnuncioDao(): AnuncioDao = checkNotNull(anuncioDao) {
        "AnuncioDao no inicializado. Usa AppContainer para crear el repositorio."
    }

    private fun requireComentarioDao(): ComentarioDao = checkNotNull(comentarioDao) {
        "ComentarioDao no inicializado. Usa AppContainer para crear el repositorio."
    }
}

private fun AnuncioEntity.toDomain() = Anuncio(
    id = id,
    autor = autor,
    fecha = fecha,
    titulo = titulo,
    contenido = contenido,
    destinatarios = destinatarios,
    likes = likes,
    meGusta = meGusta,
    borrador = borrador,
    archivoNombre = archivoNombre
)

private fun Anuncio.toEntity() = AnuncioEntity(
    id = id,
    autor = autor,
    fecha = fecha,
    titulo = titulo,
    contenido = contenido,
    destinatarios = destinatarios,
    likes = likes,
    meGusta = meGusta,
    borrador = borrador,
    archivoNombre = archivoNombre
)

private fun ComentarioEntity.toDomain() = ComentarioForo(
    id = id,
    anuncioId = anuncioId,
    autor = autor,
    texto = texto,
    fecha = fecha
)
