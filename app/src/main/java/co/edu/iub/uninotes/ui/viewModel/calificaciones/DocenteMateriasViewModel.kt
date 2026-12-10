package co.edu.iub.uninotes.ui.viewModel.calificaciones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.usecase.materias.MisMateriasUseCase
import co.edu.iub.uninotes.ui.state.calificaciones.DocenteMateriasUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DocenteMateriasViewModel @Inject constructor(
    private val misMaterias: MisMateriasUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DocenteMateriasUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                _uiState.update { it.copy(materias = misMaterias(), cargando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudieron cargar tus módulos") }
            }
        }
    }
}
