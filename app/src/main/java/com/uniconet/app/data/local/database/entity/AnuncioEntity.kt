package com.uniconet.app.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "anuncios")
data class AnuncioEntity(
    @PrimaryKey val id: String,
    val autor: String,
    val fecha: String,
    val titulo: String = "",
    val contenido: String,
    val destinatarios: String = "Todos los estudiantes de la carrera",
    val likes: Int = 0,
    val meGusta: Boolean = false,
    val borrador: Boolean = false,
    val archivoNombre: String = ""
)
