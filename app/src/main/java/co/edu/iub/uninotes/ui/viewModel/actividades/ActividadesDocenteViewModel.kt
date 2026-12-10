package co.edu.iub.uninotes.ui.viewModel.actividades

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.model.Actividad
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.domain.usecase.actividades.EliminarActividadUseCase
import co.edu.iub.uninotes.domain.usecase.actividades.ListarActividadesPublicadasUseCase
import co.edu.iub.uninotes.domain.usecase.materias.MisMateriasUseCase
import co.edu.iub.uninotes.ui.state.UiEvent
import co.edu.iub.uninotes.ui.state.actividades.ActividadesDocenteUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ActividadesDocenteViewModel @Inject constructor(
    private val listarPublicadas: ListarActividadesPublicadasUseCase,
    private val eliminarActividad: EliminarActividadUseCase,
    private val misMaterias: MisMateriasUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActividadesDocenteUiState())
    val uiState = _uiState.asStateFlow()

    private val _eventos = MutableSharedFlow<UiEvent>()
    val eventos = _eventos.asSharedFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                if (_uiState.value.materias.isEmpty()) _uiState.update { it.copy(materias = misMaterias()) }
                val actividades = listarPublicadas(_uiState.value.filtroMateria?.id)
                _uiState.update { it.copy(actividades = actividades, cargando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudieron cargar las actividades") }
            }
        }
    }

    fun onFiltroMateria(materia: Materia?) {
        _uiState.update { it.copy(filtroMateria = materia) }
        cargar()
    }

    fun eliminar(actividad: Actividad) {
        viewModelScope.launch {
            try {
                eliminarActividad(actividad.id)
                _eventos.emit(UiEvent.Mensaje("Actividad eliminada"))
                cargar()
            } catch (e: Exception) {
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo eliminar la actividad"))
            }
        }
    }
}
