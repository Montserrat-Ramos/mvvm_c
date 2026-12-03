package com.uniconet.app.presentation.estudiante

data class EstudianteUiState(
    val correo: String = "",
    val contrasena: String = "",
    val error: String? = null,
    val sesionActiva: Boolean = false,
    val cargando: Boolean = false
)
