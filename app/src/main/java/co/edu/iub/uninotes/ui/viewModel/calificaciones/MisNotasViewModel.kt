package co.edu.iub.uninotes.ui.viewModel.calificaciones

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.usecase.calificaciones.ObtenerDetalleNotasUseCase
import co.edu.iub.uninotes.domain.usecase.calificaciones.ObtenerResumenNotasUseCase
import co.edu.iub.uninotes.domain.usecase.auth.ObtenerSesionUseCase
import co.edu.iub.uninotes.ui.state.UiEvent
import co.edu.iub.uninotes.ui.state.calificaciones.Boletin
import co.edu.iub.uninotes.ui.state.calificaciones.DetalleNotasUiState
import co.edu.iub.uninotes.ui.state.calificaciones.FilaBoletin
import co.edu.iub.uninotes.ui.state.calificaciones.MisNotasUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MisNotasViewModel @Inject constructor(
    private val obtenerResumen: ObtenerResumenNotasUseCase,
    private val obtenerDetalle: ObtenerDetalleNotasUseCase,
    obtenerSesion: ObtenerSesionUseCase
) : ViewModel() {

    private val usuario = obtenerSesion().value?.usuario

    private val _uiState = MutableStateFlow(MisNotasUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                _uiState.update { it.copy(resumen = obtenerResumen(), cargando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudieron cargar tus notas") }
            }
        }
    }

    fun prepararBoletin() {
        val resumen = _uiState.value.resumen ?: return
        val estudiante = usuario ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(generandoBoletin = true) }
            try {
                val filas = resumen.materias.map { item ->
                    val cortes = obtenerDetalle(item.materia.id).evaluaciones.map { it.valor }
                    FilaBoletin(item.materia.nombre, item.materia.creditos, cortes, item.acumulado, item.estado.etiqueta)
                }
                _uiState.update {
                    it.copy(boletin = Boletin(estudiante, filas, resumen.promedio, resumen.creditos), generandoBoletin = false)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(generandoBoletin = false, error = null) }
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo generar el boletín"))
            }
        }
    }

    fun boletinCompartido() = _uiState.update { it.copy(boletin = null) }

    private val _eventos = MutableSharedFlow<UiEvent>()
    val eventos = _eventos.asSharedFlow()
}

@HiltViewModel
class DetalleNotasViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val obtenerDetalle: ObtenerDetalleNotasUseCase
) : ViewModel() {

    val materiaId: Int = checkNotNull(savedStateHandle["materiaId"])

    private val _uiState = MutableStateFlow(DetalleNotasUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                _uiState.update { it.copy(detalle = obtenerDetalle(materiaId), cargando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudieron cargar las notas") }
            }
        }
    }
}
