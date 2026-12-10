package co.edu.iub.uninotes.ui.viewModel.horario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.model.Rol
import co.edu.iub.uninotes.domain.usecase.auth.ObtenerSesionUseCase
import co.edu.iub.uninotes.domain.usecase.horario.ListarHorariosUseCase
import co.edu.iub.uninotes.domain.usecase.horario.MiHorarioUseCase
import co.edu.iub.uninotes.ui.state.horario.HorarioUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class HorarioViewModel @Inject constructor(
    obtenerSesion: ObtenerSesionUseCase,
    private val listarHorarios: ListarHorariosUseCase,
    private val miHorario: MiHorarioUseCase
) : ViewModel() {

    private val esAdmin = obtenerSesion().value?.usuario?.rol == Rol.ADMIN

    private val _uiState = MutableStateFlow(
        HorarioUiState(esAdmin = esAdmin, diaSeleccionado = LocalDate.now().dayOfWeek.value.coerceAtMost(6))
    )
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val clases = if (esAdmin) listarHorarios() else miHorario()
                _uiState.update { it.copy(clases = clases, cargando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudo cargar el horario") }
            }
        }
    }

    fun seleccionarDia(dia: Int) = _uiState.update { it.copy(diaSeleccionado = dia) }
}
