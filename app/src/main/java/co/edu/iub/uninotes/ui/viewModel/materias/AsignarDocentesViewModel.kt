package co.edu.iub.uninotes.ui.viewModel.materias

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.domain.model.Rol
import co.edu.iub.uninotes.domain.model.Usuario
import co.edu.iub.uninotes.domain.usecase.materias.AsignarDocenteUseCase
import co.edu.iub.uninotes.domain.usecase.materias.ListarMateriasUseCase
import co.edu.iub.uninotes.domain.usecase.usuarios.ListarUsuariosUseCase
import co.edu.iub.uninotes.ui.state.UiEvent
import co.edu.iub.uninotes.ui.state.materias.AsignarDocentesUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AsignarDocentesViewModel @Inject constructor(
    private val listarMaterias: ListarMateriasUseCase,
    private val listarUsuarios: ListarUsuariosUseCase,
    private val asignarDocente: AsignarDocenteUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AsignarDocentesUiState())
    val uiState = _uiState.asStateFlow()

    private val _eventos = MutableSharedFlow<UiEvent>()
    val eventos = _eventos.asSharedFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val materias = listarMaterias()
                val docentes = listarUsuarios(rol = Rol.DOCENTE).filter { it.activo }
                _uiState.update { it.copy(materias = materias, docentes = docentes, cargando = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(cargando = false, error = e.message ?: "No se pudieron cargar los módulos") }
            }
        }
    }

    fun onPrograma(programa: String?) = _uiState.update { it.copy(programa = programa) }
    fun onBusqueda(texto: String) = _uiState.update { it.copy(busqueda = texto) }
    fun onSoloSinDocente(valor: Boolean) = _uiState.update { it.copy(soloSinDocente = valor) }
    fun abrir(materia: Materia) = _uiState.update { it.copy(seleccionada = materia) }
    fun cerrar() = _uiState.update { it.copy(seleccionada = null) }

    fun asignar(docente: Usuario?) {
        val materia = _uiState.value.seleccionada ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            try {
                val actualizada = asignarDocente(materia.id, docente?.id)
                _uiState.update { estado ->
                    estado.copy(
                        materias = estado.materias.map { if (it.id == actualizada.id) actualizada else it },
                        seleccionada = null
                    )
                }
                _eventos.emit(
                    UiEvent.Mensaje(
                        if (docente == null) "${materia.nombre} quedó sin docente"
                        else "${docente.nombre} dictará ${materia.nombre}"
                    )
                )
            } catch (e: Exception) {
                _eventos.emit(UiEvent.Mensaje(e.message ?: "No se pudo asignar el docente"))
            } finally {
                _uiState.update { it.copy(guardando = false) }
            }
        }
    }
}
