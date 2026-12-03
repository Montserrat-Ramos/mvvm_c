package com.uniconet.app.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.uniconet.app.presentation.biblioteca.BibliotecaViewModel
import com.uniconet.app.presentation.estudiante.EstudianteViewModel
import com.uniconet.app.presentation.foro.ForoViewModel
import com.uniconet.app.presentation.grupos.GruposViewModel
import com.uniconet.app.presentation.inicio.InicioViewModel
import com.uniconet.app.presentation.maestro.MaestroViewModel

/**
 * Fábrica centralizada de ViewModels. Recibe el [AppContainer] para inyectar
 * las dependencias reales (repositorios, casos de uso) sin que los ViewModels
 * conozcan la capa de datos.
 */
class ViewModelFactory(private val container: AppContainer) {

    val inicio: ViewModelProvider.Factory = viewModelFactory {
        initializer { InicioViewModel() }
    }

    val estudiante: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            EstudianteViewModel(container.authRepository, container.loginUseCase)
        }
    }

    val maestro: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            MaestroViewModel(container.authRepository, container.loginUseCase)
        }
    }

    val biblioteca: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            BibliotecaViewModel(container.bookRepository, container.descargarLibro)
        }
    }

    val foro: ViewModelProvider.Factory = viewModelFactory {
        initializer { ForoViewModel(container.foroRepository) }
    }

    val grupos: ViewModelProvider.Factory = viewModelFactory {
        initializer { GruposViewModel(container.grupoRepository) }
    }
}
