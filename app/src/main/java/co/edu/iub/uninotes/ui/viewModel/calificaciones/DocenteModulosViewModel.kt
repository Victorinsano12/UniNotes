package co.edu.iub.uninotes.ui.viewModel.calificaciones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.usecase.calificaciones.ObtenerModulosDocenteUseCase
import co.edu.iub.uninotes.ui.state.calificaciones.DocenteModulosUiState
import co.edu.iub.uninotes.ui.state.calificaciones.MisEstudiantesUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DocenteModulosViewModel @Inject constructor(
    private val obtenerModulos: ObtenerModulosDocenteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DocenteModulosUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                _uiState.update { it.copy(modulos = obtenerModulos(), cargando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudieron cargar tus módulos") }
            }
        }
    }
}

@HiltViewModel
class MisEstudiantesViewModel @Inject constructor(
    private val obtenerModulos: ObtenerModulosDocenteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MisEstudiantesUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                _uiState.update { it.copy(modulos = obtenerModulos(), cargando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudieron cargar tus estudiantes") }
            }
        }
    }

    fun onModulo(id: Int?) = _uiState.update { it.copy(moduloId = id) }
    fun onBusqueda(texto: String) = _uiState.update { it.copy(busqueda = texto) }
    fun onSoloEnRiesgo(valor: Boolean) = _uiState.update { it.copy(soloEnRiesgo = valor) }
}
