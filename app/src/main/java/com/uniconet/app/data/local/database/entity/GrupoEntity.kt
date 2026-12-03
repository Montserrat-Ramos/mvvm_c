package com.uniconet.app.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "grupos")
data class GrupoEntity(
    @PrimaryKey val id: String,
    val nombre: String,
    val integrantes: String,
    val estado: String,
    val descripcion: String,
    val fecha: String = "Pendiente de definir",
    val maestro: String = "Sin asignación registrada"
)
