package co.edu.iub.uninotes.ui.viewModel.usuarios

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.model.Rol
import co.edu.iub.uninotes.domain.model.UsuarioInput
import co.edu.iub.uninotes.domain.usecase.materias.ListarProgramasUseCase
import co.edu.iub.uninotes.domain.usecase.usuarios.ActualizarUsuarioUseCase
import co.edu.iub.uninotes.domain.usecase.usuarios.CrearUsuarioUseCase
import co.edu.iub.uninotes.domain.usecase.usuarios.ObtenerUsuarioUseCase
import co.edu.iub.uninotes.ui.state.UiEvent
import co.edu.iub.uninotes.ui.state.usuarios.UsuarioFormUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UsuarioFormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val obtenerUsuario: ObtenerUsuarioUseCase,
    private val crearUsuario: CrearUsuarioUseCase,
    private val actualizarUsuario: ActualizarUsuarioUseCase,
    private val listarProgramas: ListarProgramasUseCase
) : ViewModel() {

    private val id: Int? = savedStateHandle.get<Int>("id")?.takeIf { it > 0 }

    private val _uiState = MutableStateFlow(UsuarioFormUiState(id = id))
    val uiState = _uiState.asStateFlow()

    private val _eventos = MutableSharedFlow<UiEvent>()
    val eventos = _eventos.asSharedFlow()

    init {
        cargarProgramas()
        if (id != null) cargar(id)
    }

    private fun cargarProgramas() {
        viewModelScope.launch {
            try {
                val programas = listarProgramas()
                _uiState.update { it.copy(programas = programas) }
            } catch (e: Exception) {
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo cargar la oferta académica"))
            }
        }
    }

    private fun cargar(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }
            try {
                val u = obtenerUsuario(id)
                _uiState.update {
                    it.copy(
                        cedula = u.cedula, nombre = u.nombre, correo = u.correo.orEmpty(), rol = u.rol,
                        programa = u.programa.orEmpty(), semestre = u.semestre?.toString().orEmpty(),
                        cargando = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false) }
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo cargar el usuario"))
            }
        }
    }

    fun onCedula(v: String) = _uiState.update { it.copy(cedula = v.filter(Char::isDigit).take(10), errorCedula = null) }
    fun onNombre(v: String) = _uiState.update { it.copy(nombre = v, errorNombre = null) }
    fun onCorreo(v: String) = _uiState.update { it.copy(correo = v, errorCorreo = null) }
    fun onRol(v: Rol) = _uiState.update { it.copy(rol = v, errorPrograma = null) }
    fun onPrograma(v: String) = _uiState.update { it.copy(programa = v, errorPrograma = null) }
    fun onSemestre(v: String) = _uiState.update { it.copy(semestre = v.filter(Char::isDigit).take(2), errorSemestre = null) }

    fun guardar() {
        val e = _uiState.value
        val esEstudiante = e.rol == Rol.ESTUDIANTE
        val semestre = e.semestre.toIntOrNull()
        val errores = e.copy(
            errorCedula = if (e.cedula.length !in 6..10) "La cédula debe tener entre 6 y 10 dígitos" else null,
            errorNombre = if (e.nombre.trim().length < 3) "Escribe el nombre completo" else null,
            errorCorreo = if (e.correo.isNotBlank() && !e.correo.contains("@")) "Correo no válido" else null,
            errorPrograma = when {
                !esEstudiante -> null
                e.programa.isBlank() -> "Elige el programa académico"
                e.programa !in e.programas -> "Elige un programa de la oferta académica"
                else -> null
            },
            errorSemestre = if (esEstudiante && e.semestre.isNotBlank() && semestre !in 1..12) "Entre 1 y 12" else null
        )
        if (listOf(errores.errorCedula, errores.errorNombre, errores.errorCorreo, errores.errorPrograma, errores.errorSemestre).any { it != null }) {
            _uiState.value = errores
            return
        }

        val datos = UsuarioInput(
            cedula = e.cedula,
            nombre = e.nombre,
            correo = e.correo,
            rol = e.rol,
            programa = if (esEstudiante) e.programa else null,
            semestre = if (esEstudiante) semestre else null
        )
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            try {
                if (id == null) crearUsuario(datos) else actualizarUsuario(id, datos)
                _eventos.emit(UiEvent.Guardado)
            } catch (ex: Exception) {
                _eventos.emit(UiEvent.Mensaje(ex.message ?: "No se pudo guardar el usuario"))
            } finally {
                _uiState.update { it.copy(guardando = false) }
            }
        }
    }
}
