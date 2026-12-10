package co.edu.iub.uninotes.ui.viewModel.materias

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.usecase.materias.ListarMateriasUseCase
import co.edu.iub.uninotes.ui.state.materias.MateriasUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MateriasViewModel @Inject constructor(
    private val listarMaterias: ListarMateriasUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MateriasUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                _uiState.update { it.copy(materias = listarMaterias(), cargando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudieron cargar los módulos") }
            }
        }
    }

    fun onBusqueda(texto: String) = _uiState.update { it.copy(busqueda = texto) }
    fun onPrograma(programa: String?) = _uiState.update { it.copy(programa = programa) }
}
