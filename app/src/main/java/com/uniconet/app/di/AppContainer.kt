package com.uniconet.app.di

import android.content.Context
import com.uniconet.app.data.local.BookDownloadHelper
import com.uniconet.app.data.local.SessionManager
import com.uniconet.app.data.local.database.UniconetDatabase
import com.uniconet.app.data.remote.api.UniconetApi
import com.uniconet.app.data.repository.AuthRepositoryImpl
import com.uniconet.app.data.repository.BookRepositoryImpl
import com.uniconet.app.data.repository.ForoRepositoryImpl
import com.uniconet.app.data.repository.GrupoRepositoryImpl
import com.uniconet.app.domain.model.Book
import com.uniconet.app.domain.repository.AuthRepository
import com.uniconet.app.domain.repository.BookRepository
import com.uniconet.app.domain.repository.ForoRepository
import com.uniconet.app.domain.repository.GrupoRepository
import com.uniconet.app.domain.usecase.LoginUseCase

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    // Cliente Retrofit a AWS (IP elástica). Si el servidor no responde,
    // los repos locales siguen funcionando.
    val api: UniconetApi = NetworkModule.createApi()

    // Base de datos local Room
    val database: UniconetDatabase = UniconetDatabase.getInstance(appContext)

    val sessionManager: SessionManager = SessionManager(appContext)
    val authRepository: AuthRepository = AuthRepositoryImpl(appContext, api, sessionManager)
    val bookRepository: BookRepository = BookRepositoryImpl(appContext, api, database.bookDao())
    val foroRepository: ForoRepository = ForoRepositoryImpl(
        appContext,
        api,
        database.anuncioDao(),
        database.comentarioDao()
    )
    val grupoRepository: GrupoRepository = GrupoRepositoryImpl(appContext, api, database.grupoDao())

    val loginUseCase: LoginUseCase = LoginUseCase(authRepository)

    // La descarga necesita Context; se encapsula aquí para que el ViewModel
    // dependa solo de una función y sea testeable.
    val descargarLibro: suspend (Book) -> String = { book ->
        BookDownloadHelper.descargar(appContext, book)
    }
}
