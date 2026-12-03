package com.uniconet.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.uniconet.app.data.local.database.dao.AnuncioDao
import com.uniconet.app.data.local.database.dao.BookDao
import com.uniconet.app.data.local.database.dao.ComentarioDao
import com.uniconet.app.data.local.database.dao.GrupoDao
import com.uniconet.app.data.local.database.entity.AnuncioEntity
import com.uniconet.app.data.local.database.entity.BookEntity
import com.uniconet.app.data.local.database.entity.ComentarioEntity
import com.uniconet.app.data.local.database.entity.GrupoEntity

@Database(
    entities = [
        BookEntity::class,
        AnuncioEntity::class,
        ComentarioEntity::class,
        GrupoEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class UniconetDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao
    abstract fun anuncioDao(): AnuncioDao
    abstract fun comentarioDao(): ComentarioDao
    abstract fun grupoDao(): GrupoDao

    companion object {
        @Volatile
        private var INSTANCE: UniconetDatabase? = null

        fun getInstance(context: Context): UniconetDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    UniconetDatabase::class.java,
                    "uniconet.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
