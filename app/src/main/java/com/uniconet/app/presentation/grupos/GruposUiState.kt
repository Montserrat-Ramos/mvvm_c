package com.uniconet.app.presentation.grupos

import com.uniconet.app.domain.model.GrupoEspecial

data class GruposUiState(
    val grupos: List<GrupoEspecial> = emptyList(),
    val cargando: Boolean = false,
    val guardando: Boolean = false,
    val mensaje: String? = null,
    val error: String? = null
)
