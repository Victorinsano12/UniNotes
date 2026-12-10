package co.edu.iub.uninotes.ui.viewModel.horario

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.model.HorarioInput
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.domain.usecase.horario.ActualizarHorarioUseCase
import co.edu.iub.uninotes.domain.usecase.horario.CrearHorarioUseCase
import co.edu.iub.uninotes.domain.usecase.horario.EliminarHorarioUseCase
import co.edu.iub.uninotes.domain.usecase.horario.ListarHorariosUseCase
import co.edu.iub.uninotes.domain.usecase.materias.ListarMateriasUseCase
import co.edu.iub.uninotes.ui.state.UiEvent
import co.edu.iub.uninotes.ui.state.horario.HorarioFormUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HorarioFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val listarMaterias: ListarMateriasUseCase,
    private val listarHorarios: ListarHorariosUseCase,
    private val crearHorario: CrearHorarioUseCase,
    private val actualizarHorario: ActualizarHorarioUseCase,
    private val eliminarHorario: EliminarHorarioUseCase
) : ViewModel() {

    private val id: Int? = savedStateHandle.get<Int>("id")?.takeIf { it > 0 }

    private val materiaInicial: Int? = savedStateHandle.get<Int>("materiaId")?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(HorarioFormUiState(id = id))
    val uiState = _uiState.asStateFlow()

    private val _eventos = MutableSharedFlow<UiEvent>()
    val eventos = _eventos.asSharedFlow()

    init {
        cargar()
    }

    private fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            try {
                val materias = listarMaterias()
                _uiState.update { it.copy(materias = materias, materia = materias.find { m -> m.id == materiaInicial }) }
                if (id != null) {
                    val clase = listarHorarios().first { it.id == id }
                    _uiState.update {
                        it.copy(
                            materia = materias.find { m -> m.id == clase.materiaId },
                            dia = clase.dia, horaInicio = clase.horaInicio, horaFin = clase.horaFin, salon = clase.salon
                        )
                    }
                }
            } catch (e: Exception) {
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo cargar la información"))
            } finally {
                _uiState.update { it.copy(cargando = false) }
            }
        }
    }

    fun onMateria(v: Materia) = _uiState.update { it.copy(materia = v, errorMateria = null) }
    fun onDia(v: Int) = _uiState.update { it.copy(dia = v) }
    fun onHoraInicio(v: String) = _uiState.update { it.copy(horaInicio = v, errorHora = null) }
    fun onHoraFin(v: String) = _uiState.update { it.copy(horaFin = v, errorHora = null) }
    fun onSalon(v: String) = _uiState.update { it.copy(salon = v.uppercase(), errorSalon = null) }

    fun guardar() {
        val e = _uiState.value
        val errores = e.copy(
            errorMateria = if (e.materia == null) "Selecciona el módulo" else null,
            errorHora = if (e.horaFin <= e.horaInicio) "La hora de fin debe ser posterior a la de inicio" else null,
            errorSalon = if (e.salon.isBlank()) "Escribe el salón" else null
        )
        if (listOf(errores.errorMateria, errores.errorHora, errores.errorSalon).any { it != null }) {
            _uiState.value = errores
            return
        }

        val datos = HorarioInput(e.materia!!.id, e.dia, e.horaInicio, e.horaFin, e.salon)
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            try {
                if (id == null) crearHorario(datos) else actualizarHorario(id, datos)
                _eventos.emit(UiEvent.Guardado)
            } catch (ex: Exception) {
                _eventos.emit(UiEvent.Mensaje(ex.message ?: "No se pudo guardar la clase"))
            } finally {
                _uiState.update { it.copy(guardando = false) }
            }
        }
    }

    fun eliminar() {
        val horarioId = id ?: return
        viewModelScope.launch {
            try {
                eliminarHorario(horarioId)
                _eventos.emit(UiEvent.Guardado)
            } catch (ex: Exception) {
                _eventos.emit(UiEvent.Mensaje(ex.message ?: "No se pudo eliminar la clase"))
            }
        }
    }
}
