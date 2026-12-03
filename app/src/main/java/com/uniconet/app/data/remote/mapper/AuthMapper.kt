package com.uniconet.app.data.remote.mapper

import com.uniconet.app.data.remote.dto.LoginResponse
import com.uniconet.app.domain.model.Usuario

// El backend no expone un UsuarioDto: la respuesta de login es LoginResponse.
fun LoginResponse.toDomain(correo: String = ""): Usuario = Usuario(
    id = "",
    correo = correo,
    nombre = nombre,
    rol = rol,
    token = token
)
