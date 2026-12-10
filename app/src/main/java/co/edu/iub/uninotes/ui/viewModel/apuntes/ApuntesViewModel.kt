package co.edu.iub.uninotes.ui.viewModel.apuntes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.domain.usecase.apuntes.ListarApuntesUseCase
import co.edu.iub.uninotes.domain.usecase.materias.MisMateriasUseCase
import co.edu.iub.uninotes.ui.state.apuntes.ApuntesUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ApuntesViewModel @Inject constructor(
    private val listarApuntes: ListarApuntesUseCase,
    private val misMaterias: MisMateriasUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ApuntesUiState())
    val uiState = _uiState.asStateFlow()

    private var busquedaJob: Job? = null

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                if (_uiState.value.materias.isEmpty()) _uiState.update { it.copy(materias = misMaterias()) }
                val estado = _uiState.value
                val apuntes = listarApuntes(estado.filtroMateria?.id, estado.busqueda.trim().ifBlank { null })
                _uiState.update { it.copy(apuntes = apuntes, cargando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudieron cargar los apuntes") }
            }
        }
    }

    fun onFiltroMateria(materia: Materia?) {
        _uiState.update { it.copy(filtroMateria = materia) }
        cargar()
    }

    fun onBusqueda(texto: String) {
        _uiState.update { it.copy(busqueda = texto) }
        busquedaJob?.cancel()
        busquedaJob = viewModelScope.launch {
            delay(400)
            cargar()
        }
    }
}
