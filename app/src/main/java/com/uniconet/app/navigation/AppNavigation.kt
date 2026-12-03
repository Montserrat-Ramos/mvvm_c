package com.uniconet.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.uniconet.app.di.AppContainer
import com.uniconet.app.di.ViewModelFactory
import com.uniconet.app.presentation.inicio.InicioScreen
import com.uniconet.app.presentation.estudiante.EstudianteScreen
import com.uniconet.app.presentation.estudiante.ajustes.EstudianteAjustesScreen
import com.uniconet.app.presentation.estudiante.home.EstudianteHomeScreen
import com.uniconet.app.presentation.estudiante.libros.LibrosScreen
import com.uniconet.app.presentation.estudiante.resenas.ResenasScreen
import com.uniconet.app.presentation.estudiante.validar.ValidarScreen
import com.uniconet.app.presentation.maestro.MaestroScreen
import com.uniconet.app.presentation.maestro.ajustes.MaestroAjustesScreen
import com.uniconet.app.presentation.maestro.biblioteca.MaestroBibliotecaScreen
import com.uniconet.app.presentation.maestro.grupos.MaestroGruposScreen
import com.uniconet.app.presentation.maestro.home.MaestroHomeScreen

@Composable
fun AppNavigation(container: AppContainer) {

    val navController = rememberNavController()
    val factories = remember(container) { ViewModelFactory(container) }

    NavHost(
        navController = navController,
        startDestination = Rutas.Inicio.ruta
    ) {

        composable(Rutas.Inicio.ruta) {
            InicioScreen(
                viewModel = viewModel(factory = factories.inicio),
                onIrALoginEstudiante = { navController.navigate(Rutas.Estudiante.ruta) },
                onIrALoginMaestro = { navController.navigate(Rutas.Maestro.ruta) }
            )
        }

        // ---------- ESTUDIANTE (Figma: Inicio/Libros/Validar/Maestros) ----------
        composable(Rutas.Estudiante.ruta) {
            EstudianteScreen(
                viewModel = viewModel(factory = factories.estudiante),
                onRegresar = { navController.popBackStack() },
                onLoginExitoso = { navController.navigate(Rutas.EstudianteHome.ruta) }
            )
        }

        composable(Rutas.EstudianteHome.ruta) {
            EstudianteHomeScreen(
                onRegresar = { navController.popBackStack() },
                onNavegar = { destino -> navController.navegarEstudiante(destino) },
                onIrAAjustes = { navController.navigate(Rutas.EstudianteAjustes.ruta) },
                viewModel = viewModel(factory = factories.foro)
            )
        }

        composable(Rutas.EstudianteLibros.ruta) {
            LibrosScreen(
                onRegresar = { navController.popBackStack() },
                onNavegar = { destino -> navController.navegarEstudiante(destino) },
                onIrAAjustes = { navController.navigate(Rutas.EstudianteAjustes.ruta) },
                viewModel = viewModel(factory = factories.biblioteca)
            )
        }

        composable(Rutas.EstudianteValidar.ruta) {
            ValidarScreen(
                onRegresar = { navController.popBackStack() },
                onNavegar = { destino -> navController.navegarEstudiante(destino) },
                onIrAAjustes = { navController.navigate(Rutas.EstudianteAjustes.ruta) },
                viewModel = viewModel(factory = factories.grupos)
            )
        }

        // En Figma la pestaña "Maestros" es la pantalla de Reseñas (43:827)
        composable(Rutas.EstudianteMaestros.ruta) {
            ResenasScreen(
                onRegresar = { navController.popBackStack() },
                onNavegar = { destino -> navController.navegarEstudiante(destino) },
                onIrAAjustes = { navController.navigate(Rutas.EstudianteAjustes.ruta) }
            )
        }

        // ---------- MAESTRO (Figma: Inicio/Biblioteca/Grupos) ----------
        composable(Rutas.Maestro.ruta) {
            MaestroScreen(
                viewModel = viewModel(factory = factories.maestro),
                onRegresar = { navController.popBackStack() },
                onLoginExitoso = { navController.navigate(Rutas.MaestroHome.ruta) }
            )
        }

        composable(Rutas.MaestroHome.ruta) {
            MaestroHomeScreen(
                onRegresar = { navController.popBackStack() },
                onNavegar = { destino -> navController.navegarMaestro(destino) },
                onIrAAjustes = { navController.navigate(Rutas.MaestroAjustes.ruta) },
                viewModel = viewModel(factory = factories.foro)
            )
        }

        composable(Rutas.MaestroBiblioteca.ruta) {
            MaestroBibliotecaScreen(
                onRegresar = { navController.popBackStack() },
                onNavegar = { destino -> navController.navegarMaestro(destino) },
                viewModel = viewModel(factory = factories.biblioteca)
            )
        }

        composable(Rutas.MaestroGrupos.ruta) {
            MaestroGruposScreen(
                onRegresar = { navController.popBackStack() },
                onNavegar = { destino -> navController.navegarMaestro(destino) },
                viewModel = viewModel(factory = factories.grupos)
            )
        }

        composable(Rutas.EstudianteAjustes.ruta) {
            EstudianteAjustesScreen(
                onRegresar = { navController.popBackStack() },
                onCerrarSesion = {
                    navController.navigate(Rutas.Inicio.ruta) {
                        popUpTo(Rutas.Inicio.ruta) { inclusive = true }
                    }
                },
                onNavegar = { destino -> navController.navegarEstudiante(destino) },
                viewModel = viewModel(factory = factories.estudiante)
            )
        }

        composable(Rutas.MaestroAjustes.ruta) {
            MaestroAjustesScreen(
                onRegresar = { navController.popBackStack() },
                onCerrarSesion = {
                    navController.navigate(Rutas.Inicio.ruta) {
                        popUpTo(Rutas.Inicio.ruta) { inclusive = true }
                    }
                },
                onNavegar = { destino -> navController.navegarMaestro(destino) },
                viewModel = viewModel(factory = factories.maestro)
            )
        }
    }
}

// Barra Estudiante: Inicio / Libros / Maestro(Reseñas) / Validar
private fun rutaEstudiante(item: String): String = when (item.lowercase()) {
    "inicio"  -> Rutas.EstudianteHome.ruta
    "libros"  -> Rutas.EstudianteLibros.ruta
    "maestro" -> Rutas.EstudianteMaestros.ruta
    "validar" -> Rutas.EstudianteValidar.ruta
    else      -> Rutas.EstudianteHome.ruta
}

private fun NavController.navegarEstudiante(item: String) {
    val destino = rutaEstudiante(item)
    navigate(destino) {
        popUpTo(Rutas.EstudianteHome.ruta) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

// Barra Maestro Inicio / Biblioteca / Grupos
private fun rutaMaestro(item: String): String = when (item.lowercase()) {
    "inicio"     -> Rutas.MaestroHome.ruta
    "biblioteca" -> Rutas.MaestroBiblioteca.ruta
    "libros"     -> Rutas.MaestroBiblioteca.ruta
    "grupos"     -> Rutas.MaestroGrupos.ruta
    else         -> Rutas.MaestroHome.ruta
}

private fun NavController.navegarMaestro(item: String) {
    val destino = rutaMaestro(item)
    navigate(destino) {
        popUpTo(Rutas.MaestroHome.ruta) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
