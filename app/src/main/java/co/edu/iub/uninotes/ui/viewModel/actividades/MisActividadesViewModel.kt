package co.edu.iub.uninotes.ui.viewModel.actividades

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.model.Actividad
import co.edu.iub.uninotes.domain.model.EstadoActividad
import co.edu.iub.uninotes.domain.usecase.actividades.ListarMisActividadesUseCase
import co.edu.iub.uninotes.domain.usecase.actividades.MarcarActividadUseCase
import co.edu.iub.uninotes.ui.state.UiEvent
import co.edu.iub.uninotes.ui.state.actividades.MisActividadesUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MisActividadesViewModel @Inject constructor(
    private val listarMisActividades: ListarMisActividadesUseCase,
    private val marcarActividad: MarcarActividadUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MisActividadesUiState())
    val uiState = _uiState.asStateFlow()

    private val _eventos = MutableSharedFlow<UiEvent>()
    val eventos = _eventos.asSharedFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val actividades = listarMisActividades(estado = _uiState.value.filtroEstado)
                _uiState.update { it.copy(actividades = actividades, cargando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudieron cargar las actividades") }
            }
        }
    }

    fun onFiltroEstado(estado: EstadoActividad?) {
        _uiState.update { it.copy(filtroEstado = estado, actividades = emptyList()) }
        cargar()
    }

    fun alternar(actividad: Actividad) {
        val completar = actividad.estado != EstadoActividad.COMPLETADA
        viewModelScope.launch {
            try {
                marcarActividad(actividad.id, completar)
                _eventos.emit(UiEvent.Mensaje(if (completar) "¡Bien! Actividad completada" else "Actividad marcada como pendiente"))
                cargar()
            } catch (e: Exception) {
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo actualizar la actividad"))
            }
        }
    }
}
