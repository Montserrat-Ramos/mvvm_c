package com.uniconet.app.presentation.inicio

enum class RolPerfil {
    ESTUDIANTE,
    MAESTRO
}

data class InicioUiState(
    val rolSeleccionado: RolPerfil? = null,
    val cargando: Boolean = false,
    val error: String? = null
)
