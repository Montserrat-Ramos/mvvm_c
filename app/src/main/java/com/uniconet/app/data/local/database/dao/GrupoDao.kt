package com.uniconet.app.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.uniconet.app.data.local.database.entity.GrupoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GrupoDao {
    @Query("SELECT * FROM grupos ORDER BY rowid DESC")
    fun observarTodos(): Flow<List<GrupoEntity>>

    @Query("SELECT * FROM grupos")
    suspend fun obtenerTodos(): List<GrupoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(grupos: List<GrupoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(grupo: GrupoEntity)

    @Query("DELETE FROM grupos WHERE id = :id")
    suspend fun eliminarPorId(id: String)

    @Query("UPDATE grupos SET estado = :estado WHERE id = :id")
    suspend fun actualizarEstado(id: String, estado: String)

    @Query("DELETE FROM grupos")
    suspend fun limpiar()

    @Transaction
    suspend fun reemplazarTodos(grupos: List<GrupoEntity>) {
        limpiar()
        insertarTodos(grupos.reversed())
    }
}
