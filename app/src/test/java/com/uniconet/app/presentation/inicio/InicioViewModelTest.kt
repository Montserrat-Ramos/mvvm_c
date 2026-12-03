package com.uniconet.app.presentation.inicio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InicioViewModelTest {

    @Test
    fun `seleccionar estudiante guarda el rol en el estado`() {
        val viewModel = InicioViewModel()

        viewModel.onSeleccionarEstudianteClick()

        assertEquals(RolPerfil.ESTUDIANTE, viewModel.uiState.value.rolSeleccionado)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun `seleccionar maestro guarda el rol en el estado`() {
        val viewModel = InicioViewModel()

        viewModel.onSeleccionarMaestroClick()

        assertEquals(RolPerfil.MAESTRO, viewModel.uiState.value.rolSeleccionado)
    }
}
