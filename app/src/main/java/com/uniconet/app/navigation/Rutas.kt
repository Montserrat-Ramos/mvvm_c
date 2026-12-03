package com.uniconet.app.navigation

sealed class Rutas(val ruta: String) {

    data object Inicio : Rutas("inicio")

    // Estudiante
    data object Estudiante : Rutas("estudiante")
    data object EstudianteHome : Rutas("estudiante_home")
    data object EstudianteLibros : Rutas("estudiante_libros")
    data object EstudianteValidar : Rutas("estudiante_validar")
    data object EstudianteMaestros : Rutas("estudiante_maestros")
    data object EstudianteAjustes : Rutas("estudiante_ajustes")

    // Maestro
    data object Maestro : Rutas("maestro")
    data object MaestroHome : Rutas("maestro_home")
    data object MaestroBiblioteca : Rutas("maestro_biblioteca")
    data object MaestroGrupos : Rutas("maestro_grupos")
    data object MaestroAjustes : Rutas("maestro_ajustes")
}
