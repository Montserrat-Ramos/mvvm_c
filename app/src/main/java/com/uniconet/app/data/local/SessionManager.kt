package com.uniconet.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.uniconet.app.core.util.Constantes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Token y rol de la sesión remota. AuthRepositoryImpl conserva el estado
// local de acceso (booleanos + contraseñas) en su propio DataStore.
private val Context.sessionDataStore by preferencesDataStore(name = Constantes.DATASTORE_SESSION)

data class Sesion(
    val token: String = "",
    val rol: String = ""
)

class SessionManager(private val context: Context) {

    private val keyToken = stringPreferencesKey("token")
    private val keyRol = stringPreferencesKey("rol")

    val sesion: Flow<Sesion?> = context.sessionDataStore.data.map { prefs ->
        val token = prefs[keyToken]
        val rol = prefs[keyRol]
        if (token.isNullOrBlank() && rol.isNullOrBlank()) {
            null
        } else {
            Sesion(token = token.orEmpty(), rol = rol.orEmpty())
        }
    }

    val token: Flow<String?> = context.sessionDataStore.data.map { it[keyToken] }
    val rol: Flow<String?> = context.sessionDataStore.data.map { it[keyRol] }

    suspend fun guardar(token: String, rol: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[keyToken] = token
            prefs[keyRol] = rol
        }
    }

    suspend fun limpiar() {
        context.sessionDataStore.edit { prefs ->
            prefs.remove(keyToken)
            prefs.remove(keyRol)
        }
    }
}
