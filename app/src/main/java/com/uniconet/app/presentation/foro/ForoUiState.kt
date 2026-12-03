package com.uniconet.app.presentation.foro

import com.uniconet.app.domain.model.Anuncio
import com.uniconet.app.domain.model.ComentarioForo

data class ForoUiState(
    val anuncios: List<Anuncio> = emptyList(),
    val comentarios: List<ComentarioForo> = emptyList(),
    val cargando: Boolean = false,
    val publicando: Boolean = false,
    val mensaje: String? = null,
    val error: String? = null
)
