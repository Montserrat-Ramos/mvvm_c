package com.uniconet.app.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.uniconet.app.data.local.database.entity.AnuncioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AnuncioDao {
    @Query("SELECT * FROM anuncios ORDER BY rowid DESC")
    fun observarTodos(): Flow<List<AnuncioEntity>>

    @Query("SELECT * FROM anuncios")
    suspend fun obtenerTodos(): List<AnuncioEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(anuncios: List<AnuncioEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(anuncio: AnuncioEntity)

    @Query("DELETE FROM anuncios WHERE id = :id")
    suspend fun eliminarPorId(id: String)

    @Query("DELETE FROM anuncios")
    suspend fun limpiar()

    @Transaction
    suspend fun reemplazarTodos(anuncios: List<AnuncioEntity>) {
        limpiar()
        insertarTodos(anuncios.reversed())
    }
}
