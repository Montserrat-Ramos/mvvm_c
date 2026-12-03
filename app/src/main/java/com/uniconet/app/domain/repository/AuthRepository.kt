package com.uniconet.app.domain.repository

import com.uniconet.app.domain.model.Usuario
import kotlinx.coroutines.flow.Flow

interface AuthRepository {

    val passEstudiante: Flow<String>
    val passMaestro: Flow<String>
    val sesionEstudianteActiva: Flow<Boolean>
    val sesionMaestroActiva: Flow<Boolean>

    /**
     * Autentica al usuario y devuelve el modelo de dominio, nunca el DTO.
     * [rol] es "estudiante" o "maestro".
     */
    suspend fun login(correo: String, contrasena: String, rol: String): Result<Usuario>

    suspend fun setPassEstudiante(nueva: String)
    suspend fun setPassMaestro(nueva: String)
    suspend fun setSesionEstudiante(activa: Boolean)
    suspend fun setSesionMaestro(activa: Boolean)
    suspend fun cerrarSesionEstudiante()
    suspend fun cerrarSesionMaestro()
}
