package co.edu.iub.uninotes.ui.viewModel.apuntes

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.model.ApunteInput
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.domain.usecase.apuntes.GuardarApunteUseCase
import co.edu.iub.uninotes.domain.usecase.apuntes.ObtenerApunteUseCase
import co.edu.iub.uninotes.domain.usecase.materias.MisMateriasUseCase
import co.edu.iub.uninotes.ui.state.UiEvent
import co.edu.iub.uninotes.ui.state.apuntes.ApunteFormUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ApunteFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val misMaterias: MisMateriasUseCase,
    private val obtenerApunte: ObtenerApunteUseCase,
    private val guardarApunte: GuardarApunteUseCase
) : ViewModel() {

    private val id: Int? = savedStateHandle.get<Int>("id")?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(ApunteFormUiState(id = id))
    val uiState = _uiState.asStateFlow()

    private val _eventos = MutableSharedFlow<UiEvent>()
    val eventos = _eventos.asSharedFlow()

    private val _creado = MutableSharedFlow<Int>()
    val creado = _creado.asSharedFlow()

    init {
        cargar()
    }

    private fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            try {
                val materias = misMaterias()
                _uiState.update { it.copy(materias = materias) }
                if (id != null) {
                    val a = obtenerApunte(id)
                    _uiState.update {
                        it.copy(materia = materias.find { m -> m.id == a.materiaId }, titulo = a.titulo, contenido = a.contenido)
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
    fun onContenido(v: String) = _uiState.update { it.copy(contenido = v) }

    fun guardar() {
        val e = _uiState.value
        val errores = e.copy(
            errorMateria = if (e.materia == null) "Selecciona el módulo" else null,
            errorTitulo = if (e.titulo.isBlank()) "Escribe un título" else null
        )
        if (errores.errorMateria != null || errores.errorTitulo != null) {
            _uiState.value = errores
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            try {
                val apunte = guardarApunte(id, ApunteInput(e.materia!!.id, e.titulo, e.contenido))
                if (id == null) _creado.emit(apunte.id) else _eventos.emit(UiEvent.Guardado)
            } catch (ex: Exception) {
                _eventos.emit(UiEvent.Mensaje(ex.message ?: "No se pudo guardar el apunte"))
            } finally {
                _uiState.update { it.copy(guardando = false) }
            }
        }
    }
}
