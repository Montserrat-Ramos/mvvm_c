package com.uniconet.app.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "comentarios")
data class ComentarioEntity(
    @PrimaryKey val id: String,
    val anuncioId: String,
    val autor: String,
    val texto: String,
    val fecha: String = "Hoy"
)
