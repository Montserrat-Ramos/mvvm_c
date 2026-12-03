package com.uniconet.app.data.repository

import android.content.Context
import com.uniconet.app.data.local.database.dao.BookDao
import com.uniconet.app.data.local.database.entity.BookEntity
import com.uniconet.app.data.remote.api.UniconetApi
import com.uniconet.app.data.remote.dto.UploadBookRequest
import com.uniconet.app.data.remote.mapper.toDomain
import com.uniconet.app.di.NetworkModule
import com.uniconet.app.domain.model.Book
import com.uniconet.app.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Sincroniza con la API de AWS cuando está disponible y mantiene caché local en Room.
class BookRepositoryImpl(
    private val context: Context,
    private val api: UniconetApi = NetworkModule.createApi(),
    private val bookDao: BookDao? = null
) : BookRepository {

    override val libros: Flow<List<Book>> =
        requireDao().observarTodos().map { entities -> entities.map { it.toDomain() } }

    override suspend fun refresh() {
        runCatching {
            val remotos = api.getBooks().map { it.toDomain() }
            val descargados = requireDao().idsDescargados().toSet()
            val entities = remotos.map { it.toEntity(descargado = descargados.contains(it.id)) }
            requireDao().reemplazarTodos(entities)
        }
    }

    override suspend fun subirLibro(titulo: String, autor: String, categoria: String, archivoNombre: String) {
        val ok = runCatching {
            api.uploadBook(
                UploadBookRequest(
                    titulo = titulo.trim(),
                    autor = autor.trim().ifBlank { "---" },
                    categoria = categoria.trim().ifBlank { "General" },
                    archivoNombre = archivoNombre.trim()
                )
            )
        }.isSuccess

        if (ok) {
            refresh()
        } else {
            val nuevo = BookEntity(
                id = "local_${System.currentTimeMillis()}",
                titulo = titulo.trim(),
                autor = autor.trim().ifBlank { "---" },
                categoria = categoria.trim().ifBlank { "General" },
                estado = "Disponible",
                paginas = "",
                archivoNombre = archivoNombre.trim()
            )
            requireDao().insertar(nuevo)
        }
    }

    override suspend fun marcarDescargado(id: String) {
        requireDao().marcarDescargado(id)
    }

    override suspend fun eliminarLibro(id: String) {
        val ok = runCatching { api.deleteBook(id) }.isSuccess
        if (ok) {
            refresh()
        } else {
            requireDao().eliminarPorId(id)
        }
    }

    private fun requireDao(): BookDao = checkNotNull(bookDao) {
        "BookDao no inicializado. Usa AppContainer para crear el repositorio."
    }
}

private fun BookEntity.toDomain() = Book(
    id = id,
    titulo = titulo,
    autor = autor,
    categoria = categoria,
    estado = estado,
    paginas = paginas,
    descargado = descargado,
    archivoNombre = archivoNombre
)

private fun Book.toEntity(descargado: Boolean = this.descargado) = BookEntity(
    id = id,
    titulo = titulo,
    autor = autor,
    categoria = categoria,
    estado = estado,
    paginas = paginas,
    descargado = descargado,
    archivoNombre = archivoNombre
)
