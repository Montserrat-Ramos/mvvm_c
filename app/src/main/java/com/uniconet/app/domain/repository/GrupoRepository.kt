package com.uniconet.app.domain.repository

import com.uniconet.app.domain.model.GrupoEspecial
import kotlinx.coroutines.flow.Flow

interface GrupoRepository {

    val grupos: Flow<List<GrupoEspecial>>

    suspend fun refresh()
    suspend fun crear(
        nombre: String,
        integrantes: String,
        descripcion: String,
        fecha: String,
        maestro: String
    )
    suspend fun eliminar(id: String)
    suspend fun aceptar(id: String)
    suspend fun denegar(id: String)
}
