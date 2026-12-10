package co.edu.iub.uninotes.ui.viewModel.matriculas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.domain.model.Matricula
import co.edu.iub.uninotes.domain.model.Rol
import co.edu.iub.uninotes.domain.model.Usuario
import co.edu.iub.uninotes.domain.model.UsuarioInput
import co.edu.iub.uninotes.domain.usecase.materias.ListarMateriasUseCase
import co.edu.iub.uninotes.domain.usecase.materias.ListarProgramasUseCase
import co.edu.iub.uninotes.domain.usecase.matriculas.ConsultarMatriculasUseCase
import co.edu.iub.uninotes.domain.usecase.matriculas.MatricularMateriaUseCase
import co.edu.iub.uninotes.domain.usecase.matriculas.RetirarMateriaUseCase
import co.edu.iub.uninotes.domain.usecase.usuarios.CrearUsuarioUseCase
import co.edu.iub.uninotes.domain.usecase.usuarios.ListarUsuariosUseCase
import co.edu.iub.uninotes.ui.state.UiEvent
import co.edu.iub.uninotes.ui.state.matriculas.InscripcionDialogo
import co.edu.iub.uninotes.ui.state.matriculas.MatriculasUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MatriculasViewModel @Inject constructor(
    private val consultarMatriculas: ConsultarMatriculasUseCase,
    private val matricularMateria: MatricularMateriaUseCase,
    private val retirarMateria: RetirarMateriaUseCase,
    private val listarMaterias: ListarMateriasUseCase,
    private val listarProgramas: ListarProgramasUseCase,
    private val listarUsuarios: ListarUsuariosUseCase,
    private val crearUsuario: CrearUsuarioUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatriculasUiState())
    val uiState = _uiState.asStateFlow()

    private val _eventos = MutableSharedFlow<UiEvent>()
    val eventos = _eventos.asSharedFlow()

    init {
        cargarEstudiantes()
        viewModelScope.launch {
            runCatching { listarProgramas() }.onSuccess { p -> _uiState.update { it.copy(programas = p) } }
        }
    }

    private fun cargarEstudiantes() {
        viewModelScope.launch {
            runCatching { listarUsuarios(rol = Rol.ESTUDIANTE) }
                .onSuccess { lista -> _uiState.update { it.copy(estudiantes = lista) } }
        }
    }

    fun onCedula(valor: String) = _uiState.update {
        it.copy(cedula = valor.take(40), errorCedula = null, error = null, resultado = null)
    }

    fun seleccionar(estudiante: Usuario) {
        _uiState.update { it.copy(cedula = estudiante.cedula) }
        buscar()
    }

    fun buscar() {
        val cedula = _uiState.value.cedula.trim()
        if (cedula.length < 6 || !cedula.all(Char::isDigit)) {
            _uiState.update { it.copy(errorCedula = "Escribe una cédula válida (6 a 10 dígitos) o elige una sugerencia") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(buscando = true, error = null, resultado = null) }
            try {
                val resultado = consultarMatriculas(cedula)
                _uiState.update { it.copy(resultado = resultado, buscando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(buscando = false, error = e.message ?: "No se encontró el estudiante") }
            }
        }
    }

    fun abrirInscripcion() = _uiState.update {
        val cedula = it.cedula.filter(Char::isDigit).take(10)
        it.copy(inscripcion = InscripcionDialogo(cedula = cedula))
    }

    fun cerrarInscripcion() = _uiState.update { it.copy(inscripcion = null) }

    fun onInscripcion(cambio: (InscripcionDialogo) -> InscripcionDialogo) = _uiState.update {
        it.copy(inscripcion = it.inscripcion?.let(cambio))
    }

    fun inscribir() {
        val d = _uiState.value.inscripcion ?: return
        val semestre = d.semestre.toIntOrNull()
        val validado = d.copy(
            errorCedula = if (d.cedula.length !in 6..10) "Entre 6 y 10 dígitos" else null,
            errorNombre = if (d.nombre.trim().length < 3) "Escribe el nombre completo" else null,
            errorPrograma = if (d.programa == null) "Elige la carrera" else null
        )
        if (listOf(validado.errorCedula, validado.errorNombre, validado.errorPrograma).any { it != null }) {
            _uiState.update { it.copy(inscripcion = validado) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(inscripcion = d.copy(guardando = true)) }
            try {
                crearUsuario(
                    UsuarioInput(
                        cedula = d.cedula, nombre = d.nombre.trim(), correo = null, rol = Rol.ESTUDIANTE,
                        programa = d.programa, semestre = semestre?.coerceIn(1, 10) ?: 1
                    )
                )
                _uiState.update { it.copy(inscripcion = null, cedula = d.cedula) }
                _eventos.emit(UiEvent.Mensaje("Estudiante inscrito. Ingresa con su cédula como usuario y contraseña"))
                cargarEstudiantes()
                buscar()
            } catch (e: Exception) {
                _uiState.update { it.copy(inscripcion = d.copy(guardando = false)) }
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo inscribir al estudiante"))
            }
        }
    }

    fun abrirCatalogo() {
        viewModelScope.launch {
            try {
                if (_uiState.value.catalogo.isEmpty()) {
                    _uiState.update { it.copy(catalogo = listarMaterias()) }
                }
                val programa = _uiState.value.resultado?.estudiante?.programa
                _uiState.update {
                    it.copy(
                        mostrarCatalogo = true,
                        filtroCatalogo = programa?.takeIf { p -> it.catalogo.any { m -> m.programa == p } }
                    )
                }
            } catch (e: Exception) {
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo cargar el catálogo"))
            }
        }
    }

    fun onFiltroCatalogo(programa: String?) = _uiState.update { it.copy(filtroCatalogo = programa) }

    fun cerrarCatalogo() = _uiState.update { it.copy(mostrarCatalogo = false, busquedaCatalogo = "") }
    fun onBusquedaCatalogo(texto: String) = _uiState.update { it.copy(busquedaCatalogo = texto) }

    fun matricular(materia: Materia) {
        val cedula = _uiState.value.resultado?.estudiante?.cedula ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(procesando = true, mostrarCatalogo = false) }
            try {
                val resultado = matricularMateria(cedula, materia.id)
                _uiState.update { it.copy(resultado = resultado) }
                _eventos.emit(UiEvent.Mensaje("${materia.nombre} matriculado"))
            } catch (e: Exception) {
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo matricular el módulo"))
            } finally {
                _uiState.update { it.copy(procesando = false) }
            }
        }
    }

    fun retirar(matricula: Matricula) {
        val cedula = _uiState.value.resultado?.estudiante?.cedula ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(procesando = true) }
            try {
                retirarMateria(matricula.id)
                _uiState.update { it.copy(resultado = consultarMatriculas(cedula)) }
                _eventos.emit(UiEvent.Mensaje("${matricula.materia.nombre} retirado"))
            } catch (e: Exception) {
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo retirar el módulo"))
            } finally {
                _uiState.update { it.copy(procesando = false) }
            }
        }
    }
}
