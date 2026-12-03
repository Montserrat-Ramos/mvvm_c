package com.uniconet.app.core.util

/**
 * Valores compartidos entre capas para evitar cadenas y números mágicos.
 */
object Constantes {

    // ── DataStore
    const val DATASTORE_AUTH = "uniconet_auth"
    const val DATASTORE_SESSION = "uniconet_session"

    // ── Timeouts
    const val API_TIMEOUT_MS = 3_000L

    // ── Credenciales locales de respaldo
    const val CORREO_ESTUDIANTE = "sebas@gmail.com"
    const val CORREO_MAESTRO = "maestro@gmail.com"
    const val PASS_ESTUDIANTE_DEFAULT = "sebas"
    const val PASS_MAESTRO_DEFAULT = "maestro123"
    const val MIN_PASS_LENGTH = 4

    // ── Roles
    const val ROL_ESTUDIANTE = "estudiante"
    const val ROL_MAESTRO = "maestro"
}
