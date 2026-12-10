package co.edu.iub.uninotes.ui.viewModel.proyeccion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.usecase.proyeccion.ObtenerProyeccionesUseCase
import co.edu.iub.uninotes.ui.state.proyeccion.ProyeccionesUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProyeccionesViewModel @Inject constructor(
    private val obtenerProyecciones: ObtenerProyeccionesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProyeccionesUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                _uiState.update { it.copy(proyecciones = obtenerProyecciones(), cargando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudo calcular la proyección") }
            }
        }
    }
}
