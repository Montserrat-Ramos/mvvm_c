package com.uniconet.app.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val titulo: String,
    val autor: String,
    val categoria: String,
    val estado: String = "Disponible",
    val paginas: String = "",
    val descargado: Boolean = false,
    val archivoNombre: String = ""
)
