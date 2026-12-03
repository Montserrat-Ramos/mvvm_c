package com.uniconet.app.fakes

import com.uniconet.app.domain.model.GrupoEspecial
import com.uniconet.app.domain.repository.GrupoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeGrupoRepository(
    gruposIniciales: List<GrupoEspecial> = emptyList()
) : GrupoRepository {

    private val _grupos = MutableStateFlow(gruposIniciales)
    override val grupos: Flow<List<GrupoEspecial>> = _grupos.asStateFlow()

    var refrescos = 0
    val creados = mutableListOf<String>()
    val eliminados = mutableListOf<String>()
    val aceptados = mutableListOf<String>()
    val denegados = mutableListOf<String>()

    override suspend fun refresh() {
        refrescos++
    }

    override suspend fun crear(nombre: String, integrantes: String, descripcion: String, fecha: String, maestro: String) {
        creados += nombre
        _grupos.value = _grupos.value + GrupoEspecial(
            id = "fake_${_grupos.value.size + 1}",
            nombre = nombre,
            integrantes = integrantes,
            estado = "Pendiente",
            descripcion = descripcion,
            fecha = fecha,
            maestro = maestro
        )
    }

    override suspend fun eliminar(id: String) {
        eliminados += id
        _grupos.value = _grupos.value.filterNot { it.id == id }
    }

    override suspend fun aceptar(id: String) {
        aceptados += id
        _grupos.value = _grupos.value.map { if (it.id == id) it.copy(estado = "Aceptado") else it }
    }

    override suspend fun denegar(id: String) {
        denegados += id
        _grupos.value = _grupos.value.map { if (it.id == id) it.copy(estado = "Denegado") else it }
    }
}
