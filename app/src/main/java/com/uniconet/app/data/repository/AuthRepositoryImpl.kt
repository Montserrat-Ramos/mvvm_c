package com.uniconet.app.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.uniconet.app.core.util.Constantes
import com.uniconet.app.data.local.SessionManager
import com.uniconet.app.data.remote.api.UniconetApi
import com.uniconet.app.data.remote.dto.LoginRequest
import com.uniconet.app.data.remote.mapper.toDomain
import com.uniconet.app.domain.model.Usuario
import com.uniconet.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeoutOrNull

private val Context.dataStoreAuth by preferencesDataStore(name = Constantes.DATASTORE_AUTH)


class AuthRepositoryImpl(
    private val context: Context,
    private val api: UniconetApi,
    private val sessionManager: SessionManager
) : AuthRepository {

    private val keyEstudiante = stringPreferencesKey("pass_estudiante")
    private val keyMaestro = stringPreferencesKey("pass_maestro")
    private val keySesionEstudiante = booleanPreferencesKey("sesion_estudiante")
    private val keySesionMaestro = booleanPreferencesKey("sesion_maestro")

    override val passEstudiante: Flow<String> = context.dataStoreAuth.data.map { it[keyEstudiante] ?: Constantes.PASS_ESTUDIANTE_DEFAULT }
    override val passMaestro: Flow<String> = context.dataStoreAuth.data.map { it[keyMaestro] ?: Constantes.PASS_MAESTRO_DEFAULT }
    override val sesionEstudianteActiva: Flow<Boolean> = context.dataStoreAuth.data.map { it[keySesionEstudiante] ?: false }
    override val sesionMaestroActiva: Flow<Boolean> = context.dataStoreAuth.data.map { it[keySesionMaestro] ?: false }

    suspend fun currentPassEstudiante(): String =
        context.dataStoreAuth.data.first()[keyEstudiante] ?: Constantes.PASS_ESTUDIANTE_DEFAULT

    suspend fun currentPassMaestro(): String =
        context.dataStoreAuth.data.first()[keyMaestro] ?: Constantes.PASS_MAESTRO_DEFAULT

    override suspend fun login(correo: String, contrasena: String, rol: String): Result<Usuario> {
        val correoLimpio = correo.trim()
        if (correoLimpio.isBlank() || contrasena.isBlank()) {
            return Result.failure(IllegalArgumentException("Completa todos los campos"))
        }

        val esEstudiante = rol.equals(Constantes.ROL_ESTUDIANTE, ignoreCase = true)
        if (esEstudiante) {
            if (!correoLimpio.equals(Constantes.CORREO_ESTUDIANTE, ignoreCase = true)) {
                return Result.failure(IllegalArgumentException("Correo incorrecto. Revisa tu correo y vuelve a intentar."))
            }
        } else {
            if (correoLimpio.equals(Constantes.CORREO_ESTUDIANTE, ignoreCase = true)) {
                return Result.failure(IllegalArgumentException("Este correo solo es válido para Estudiantes"))
            }
            if (!correoLimpio.equals(Constantes.CORREO_MAESTRO, ignoreCase = true)) {
                return Result.failure(IllegalArgumentException("Correo incorrecto. Revisa tu correo y vuelve a intentar."))
            }
        }

        val passLocal = if (esEstudiante) currentPassEstudiante() else currentPassMaestro()
        if (contrasena != passLocal) {
            return Result.failure(IllegalArgumentException("Contraseña incorrecta. Inténtalo de nuevo."))
        }

        // Se intenta el backend con un timeout corto; si no responde, la
        // validación local ya hecha permite seguir trabajando sin conexión.
        val respuesta = withTimeoutOrNull(Constantes.API_TIMEOUT_MS) {
            runCatching { api.login(LoginRequest(correoLimpio, contrasena)) }.getOrNull()
        }

        val usuario = respuesta?.toDomain(correoLimpio)
            ?: Usuario(correo = correoLimpio, rol = rol)

        sessionManager.guardar(usuario.token, usuario.rol.ifBlank { rol })

        if (esEstudiante) {
            setSesionEstudiante(true)
        } else {
            setSesionMaestro(true)
        }

        return Result.success(usuario)
    }

    override suspend fun setPassEstudiante(nueva: String) {
        context.dataStoreAuth.edit { it[keyEstudiante] = nueva }
    }

    override suspend fun setPassMaestro(nueva: String) {
        context.dataStoreAuth.edit { it[keyMaestro] = nueva }
    }

    override suspend fun setSesionEstudiante(activa: Boolean) {
        context.dataStoreAuth.edit { it[keySesionEstudiante] = activa }
    }

    override suspend fun setSesionMaestro(activa: Boolean) {
        context.dataStoreAuth.edit { it[keySesionMaestro] = activa }
    }

    override suspend fun cerrarSesionEstudiante() {
        setSesionEstudiante(false)
        sessionManager.limpiar()
    }

    override suspend fun cerrarSesionMaestro() {
        setSesionMaestro(false)
        sessionManager.limpiar()
    }
}
