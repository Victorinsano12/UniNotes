package co.edu.iub.uninotes.ui.viewModel.materias

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.usecase.materias.MisMateriasUseCase
import co.edu.iub.uninotes.ui.state.materias.MisModulosUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MisModulosViewModel @Inject constructor(
    private val misMaterias: MisMateriasUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MisModulosUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val modulos = misMaterias().sortedBy { it.nombre }
                _uiState.update { it.copy(modulos = modulos, cargando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudieron cargar tus módulos") }
            }
        }
    }
}
