package co.edu.iub.uninotes.ui.viewModel.materias

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.model.MateriaInput
import co.edu.iub.uninotes.domain.model.Rol
import co.edu.iub.uninotes.domain.model.Usuario
import co.edu.iub.uninotes.domain.usecase.horario.ListarHorariosUseCase
import co.edu.iub.uninotes.domain.usecase.materias.ActualizarMateriaUseCase
import co.edu.iub.uninotes.domain.usecase.materias.CrearMateriaUseCase
import co.edu.iub.uninotes.domain.usecase.materias.EliminarMateriaUseCase
import co.edu.iub.uninotes.domain.usecase.materias.ListarProgramasUseCase
import co.edu.iub.uninotes.domain.usecase.materias.ObtenerMateriaUseCase
import co.edu.iub.uninotes.domain.usecase.usuarios.ListarUsuariosUseCase
import co.edu.iub.uninotes.ui.state.UiEvent
import co.edu.iub.uninotes.ui.state.materias.MateriaFormUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MateriaFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val obtenerMateria: ObtenerMateriaUseCase,
    private val crearMateria: CrearMateriaUseCase,
    private val actualizarMateria: ActualizarMateriaUseCase,
    private val eliminarMateria: EliminarMateriaUseCase,
    private val listarUsuarios: ListarUsuariosUseCase,
    private val listarProgramas: ListarProgramasUseCase,
    private val listarHorarios: ListarHorariosUseCase
) : ViewModel() {

    private val id: Int? = savedStateHandle.get<Int>("id")?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(MateriaFormUiState(id = id))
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
                val docentes = listarUsuarios(rol = Rol.DOCENTE).filter { it.activo }
                _uiState.update { it.copy(docentes = docentes, programas = listarProgramas()) }
                if (id != null) {
                    val m = obtenerMateria(id)
                    _uiState.update {
                        it.copy(
                            codigo = m.codigo, nombre = m.nombre, creditos = m.creditos.toString(), color = m.color,
                            docente = docentes.find { d -> d.id == m.docenteId },
                            programa = m.programa, semestre = m.semestre?.toString().orEmpty()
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

    fun cargarHorarios() {
        val materiaId = id ?: return
        viewModelScope.launch {
            runCatching { listarHorarios(materiaId) }.onSuccess { lista ->
                _uiState.update { it.copy(horarios = lista.sortedWith(compareBy({ h -> h.dia }, { h -> h.horaInicio }))) }
            }
        }
    }

    fun onCodigo(v: String) = _uiState.update { it.copy(codigo = v.uppercase().take(20), errorCodigo = null) }
    fun onNombre(v: String) = _uiState.update { it.copy(nombre = v, errorNombre = null) }
    fun onCreditos(v: String) = _uiState.update { it.copy(creditos = v.filter(Char::isDigit).take(1), errorCreditos = null) }
    fun onColor(v: String) = _uiState.update { it.copy(color = v) }
    fun onDocente(v: Usuario?) = _uiState.update { it.copy(docente = v) }
    fun onPrograma(v: String?) = _uiState.update { it.copy(programa = v) }
    fun onSemestre(v: String) = _uiState.update { it.copy(semestre = v.filter(Char::isDigit).take(2)) }

    fun guardar() {
        val e = _uiState.value
        val creditos = e.creditos.toIntOrNull()
        val errores = e.copy(
            errorCodigo = if (e.codigo.trim().length < 3) "Mínimo 3 caracteres" else null,
            errorNombre = if (e.nombre.trim().length < 3) "Escribe el nombre del módulo" else null,
            errorCreditos = if (creditos == null || creditos !in 1..6) "Entre 1 y 6" else null
        )
        if (listOf(errores.errorCodigo, errores.errorNombre, errores.errorCreditos).any { it != null }) {
            _uiState.value = errores
            return
        }

        val datos = MateriaInput(
            e.codigo, e.nombre, creditos!!, e.color, e.docente?.id,
            programa = e.programa, semestre = e.semestre.toIntOrNull()?.takeIf { it in 1..10 }
        )
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            try {
                if (id == null) crearMateria(datos) else actualizarMateria(id, datos)
                _eventos.emit(UiEvent.Guardado)
            } catch (ex: Exception) {
                _eventos.emit(UiEvent.Mensaje(ex.message ?: "No se pudo guardar el módulo"))
            } finally {
                _uiState.update { it.copy(guardando = false) }
            }
        }
    }

    fun eliminar() {
        val materiaId = id ?: return
        viewModelScope.launch {
            try {
                eliminarMateria(materiaId)
                _eventos.emit(UiEvent.Guardado)
            } catch (ex: Exception) {
                _eventos.emit(UiEvent.Mensaje(ex.message ?: "No se pudo eliminar el módulo"))
            }
        }
    }
}
