package com.uniconet.app.data.remote.api

import com.uniconet.app.BuildConfig

object ApiConfig {
    // La URL vive en cada buildType (debug/release) vía buildConfigField.
    const val BASE_URL: String = BuildConfig.API_BASE_URL

    const val TIMEOUT_SECONDS: Long = 15
    const val CONNECT_TIMEOUT_SECONDS: Long = 10
    const val READ_TIMEOUT_SECONDS: Long = 15
}
