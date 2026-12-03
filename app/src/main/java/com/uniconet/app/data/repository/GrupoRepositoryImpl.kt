package com.uniconet.app.data.repository

import android.content.Context
import com.uniconet.app.data.local.database.dao.GrupoDao
import com.uniconet.app.data.local.database.entity.GrupoEntity
import com.uniconet.app.data.remote.api.UniconetApi
import com.uniconet.app.data.remote.dto.CreateGrupoRequest
import com.uniconet.app.data.remote.dto.GrupoActionRequest
import com.uniconet.app.data.remote.mapper.toDomain
import com.uniconet.app.di.NetworkModule
import com.uniconet.app.domain.model.GrupoEspecial
import com.uniconet.app.domain.repository.GrupoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Sincroniza grupos especiales con la API de AWS y mantiene caché local en Room.
class GrupoRepositoryImpl(
    private val context: Context,
    private val api: UniconetApi = NetworkModule.createApi(),
    private val grupoDao: GrupoDao? = null
) : GrupoRepository {

    override val grupos: Flow<List<GrupoEspecial>> =
        requireDao().observarTodos().map { list -> list.map { it.toDomain() } }

    override suspend fun refresh() {
        runCatching {
            val remotos = api.getGrupos().map { it.toDomain() }
            requireDao().reemplazarTodos(remotos.map { it.toEntity() })
        }
    }

    override suspend fun crear(nombre: String, integrantes: String, descripcion: String, fecha: String, maestro: String) {
        val ok = runCatching {
            api.createGrupo(
                CreateGrupoRequest(
                    nombre = nombre.trim(),
                    integrantes = integrantes.trim().ifBlank { "1 estudiante" },
                    descripcion = descripcion.trim().ifBlank { "Información del grupo pendiente." },
                    fecha = fecha.trim().ifBlank { "Pendiente de definir" },
                    maestro = maestro.trim().ifBlank { "Sin asignación registrada" }
                )
            )
        }.isSuccess
        if (ok) {
            refresh()
        } else {
            val nuevo = GrupoEntity(
                id = "g_${System.currentTimeMillis()}",
                nombre = nombre.trim(),
                integrantes = integrantes.trim().ifBlank { "1 estudiante" },
                estado = "Pendiente",
                descripcion = descripcion.trim().ifBlank { "Información del grupo pendiente." },
                fecha = fecha.trim().ifBlank { "Pendiente de definir" },
                maestro = maestro.trim().ifBlank { "Sin asignación registrada" }
            )
            requireDao().insertar(nuevo)
        }
    }

    override suspend fun eliminar(id: String) {
        val ok = runCatching { api.deleteGrupo(id) }.isSuccess
        if (ok) refresh() else requireDao().eliminarPorId(id)
    }

    override suspend fun aceptar(id: String) {
        val ok = runCatching { api.grupoAccion(id, GrupoActionRequest("aceptar")) }.isSuccess
        if (ok) refresh() else requireDao().actualizarEstado(id, "Aceptado")
    }

    override suspend fun denegar(id: String) {
        val ok = runCatching { api.grupoAccion(id, GrupoActionRequest("denegar")) }.isSuccess
        if (ok) refresh() else requireDao().actualizarEstado(id, "Denegado")
    }

    private fun requireDao(): GrupoDao = checkNotNull(grupoDao) {
        "GrupoDao no inicializado. Usa AppContainer para crear el repositorio."
    }
}

private fun GrupoEntity.toDomain() = GrupoEspecial(
    id = id,
    nombre = nombre,
    integrantes = integrantes,
    estado = estado,
    descripcion = descripcion,
    fecha = fecha,
    maestro = maestro
)

private fun GrupoEspecial.toEntity() = GrupoEntity(
    id = id,
    nombre = nombre,
    integrantes = integrantes,
    estado = estado,
    descripcion = descripcion,
    fecha = fecha,
    maestro = maestro
)
