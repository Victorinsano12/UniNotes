package co.edu.iub.uninotes.ui.viewModel.actividades

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.model.ActividadInput
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.domain.model.TipoActividad
import co.edu.iub.uninotes.domain.usecase.actividades.GuardarActividadUseCase
import co.edu.iub.uninotes.domain.usecase.actividades.ListarActividadesPublicadasUseCase
import co.edu.iub.uninotes.domain.usecase.materias.MisMateriasUseCase
import co.edu.iub.uninotes.ui.state.UiEvent
import co.edu.iub.uninotes.ui.state.actividades.ActividadFormUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import javax.inject.Inject

@HiltViewModel
class ActividadFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val misMaterias: MisMateriasUseCase,
    private val listarPublicadas: ListarActividadesPublicadasUseCase,
    private val guardarActividad: GuardarActividadUseCase
) : ViewModel() {

    private val id: Int? = savedStateHandle.get<Int>("id")?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(ActividadFormUiState(id = id))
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
                val materias = misMaterias()
                _uiState.update { it.copy(materias = materias, materia = materias.singleOrNull()) }
                if (id != null) {
                    val a = listarPublicadas().first { it.id == id }
                    _uiState.update {
                        it.copy(
                            materia = materias.find { m -> m.id == a.materiaId },
                            titulo = a.titulo, descripcion = a.descripcion, tipo = a.tipo,
                            fecha = a.fechaLimite.toLocalDate(), hora = a.fechaLimite.toLocalTime()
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
    fun onTitulo(v: String) = _uiState.update { it.copy(titulo = v, errorTitulo = null) }
    fun onDescripcion(v: String) = _uiState.update { it.copy(descripcion = v) }
    fun onTipo(v: TipoActividad) = _uiState.update { it.copy(tipo = v) }
    fun onFecha(v: LocalDate) = _uiState.update { it.copy(fecha = v, errorFecha = null) }
    fun onHora(v: String) = _uiState.update { it.copy(hora = LocalTime.parse(v), errorFecha = null) }

    fun guardar() {
        val e = _uiState.value
        val fechaLimite = LocalDateTime.of(e.fecha, e.hora)
        val errores = e.copy(
            errorMateria = if (e.materia == null) "Selecciona el módulo" else null,
            errorTitulo = if (e.titulo.trim().length < 3) "Escribe un título (mínimo 3 caracteres)" else null,
            errorFecha = if (!fechaLimite.isAfter(LocalDateTime.now())) "La fecha límite debe ser futura" else null
        )
        if (listOf(errores.errorMateria, errores.errorTitulo, errores.errorFecha).any { it != null }) {
            _uiState.value = errores
            return
        }

        val datos = ActividadInput(e.materia!!.id, e.titulo, e.descripcion, e.tipo, fechaLimite)
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            try {
                guardarActividad(id, datos)
                _eventos.emit(UiEvent.Guardado)
            } catch (ex: Exception) {
                _eventos.emit(UiEvent.Mensaje(ex.message ?: "No se pudo guardar la actividad"))
            } finally {
                _uiState.update { it.copy(guardando = false) }
            }
        }
    }
}
