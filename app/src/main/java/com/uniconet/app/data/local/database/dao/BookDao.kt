package com.uniconet.app.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.uniconet.app.data.local.database.entity.BookEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM books ORDER BY rowid DESC")
    fun observarTodos(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books")
    suspend fun obtenerTodos(): List<BookEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(books: List<BookEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(book: BookEntity)

    @Query("DELETE FROM books WHERE id = :id")
    suspend fun eliminarPorId(id: String)

    @Query("DELETE FROM books")
    suspend fun limpiar()

    @Query("UPDATE books SET descargado = 1 WHERE id = :id")
    suspend fun marcarDescargado(id: String)

    @Query("SELECT id FROM books WHERE descargado = 1")
    suspend fun idsDescargados(): List<String>

    @Transaction
    suspend fun reemplazarTodos(books: List<BookEntity>) {
        limpiar()
        insertarTodos(books.reversed())
    }
}
