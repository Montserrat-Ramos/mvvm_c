package com.uniconet.app.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.uniconet.app.data.local.database.entity.ComentarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ComentarioDao {
    @Query("SELECT * FROM comentarios ORDER BY rowid ASC")
    fun observarTodos(): Flow<List<ComentarioEntity>>

    @Query("SELECT * FROM comentarios WHERE anuncioId = :anuncioId ORDER BY rowid ASC")
    fun observarPorAnuncio(anuncioId: String): Flow<List<ComentarioEntity>>

    @Query("SELECT * FROM comentarios")
    suspend fun obtenerTodos(): List<ComentarioEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(comentario: ComentarioEntity)

    @Query("DELETE FROM comentarios WHERE id = :id")
    suspend fun eliminarPorId(id: String)
}
