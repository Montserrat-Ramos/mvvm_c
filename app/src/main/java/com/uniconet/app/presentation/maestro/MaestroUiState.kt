package com.uniconet.app.presentation.maestro

data class MaestroUiState(
    val correo: String = "",
    val contrasena: String = "",
    val error: String? = null,
    val sesionActiva: Boolean = false,
    val cargando: Boolean = false
)
