package co.edu.iub.uninotes.ui.viewModel.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.uninotes.domain.model.Actividad
import co.edu.iub.uninotes.domain.model.EstadoActividad
import co.edu.iub.uninotes.domain.model.Rol
import co.edu.iub.uninotes.domain.usecase.actividades.ListarMisActividadesUseCase
import co.edu.iub.uninotes.domain.usecase.auth.ObtenerSesionUseCase
import co.edu.iub.uninotes.domain.usecase.calificaciones.ObtenerResumenNotasUseCase
import co.edu.iub.uninotes.domain.usecase.horario.MiHorarioUseCase
import co.edu.iub.uninotes.domain.usecase.materias.ListarMateriasUseCase
import co.edu.iub.uninotes.domain.usecase.materias.MisMateriasUseCase
import co.edu.iub.uninotes.domain.usecase.recordatorios.ProgramarRecordatoriosUseCase
import co.edu.iub.uninotes.domain.usecase.usuarios.ListarUsuariosUseCase
import co.edu.iub.uninotes.ui.state.inicio.InicioUiState
import co.edu.iub.uninotes.ui.state.inicio.PanelAdmin
import co.edu.iub.uninotes.ui.state.inicio.PanelDocente
import co.edu.iub.uninotes.domain.usecase.calificaciones.ObtenerModulosDocenteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class InicioViewModel @Inject constructor(
    obtenerSesion: ObtenerSesionUseCase,
    private val miHorario: MiHorarioUseCase,
    private val resumenNotas: ObtenerResumenNotasUseCase,
    private val misActividades: ListarMisActividadesUseCase,
    private val misMaterias: MisMateriasUseCase,
    private val listarUsuarios: ListarUsuariosUseCase,
    private val listarMaterias: ListarMateriasUseCase,
    private val programarRecordatorios: ProgramarRecordatoriosUseCase,
    private val obtenerModulosDocente: ObtenerModulosDocenteUseCase
) : ViewModel() {

    private val sesion = obtenerSesion()

    private val _uiState = MutableStateFlow(InicioUiState(usuario = sesion.value?.usuario))
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        val usuario = sesion.value?.usuario ?: return
        _uiState.update { it.copy(usuario = usuario, cargando = true) }

        viewModelScope.launch {
            if (usuario.rol == Rol.ADMIN) {
                cargarPanelAdmin()
            } else {
                _uiState.update { it.copy(cargandoClases = true) }
                val hoy = LocalDate.now().dayOfWeek.value
                val clasesHoy = runCatching { miHorario() }.getOrDefault(emptyList())
                    .filter { it.dia == hoy }.sortedBy { it.horaInicio }
                _uiState.update { it.copy(clasesHoy = clasesHoy, cargandoClases = false) }

                if (usuario.rol == Rol.DOCENTE) cargarPanelDocente()

                var pendientes = emptyList<Actividad>()
                if (usuario.rol == Rol.ESTUDIANTE) {
                    runCatching { resumenNotas() }.onSuccess { r ->
                        _uiState.update { it.copy(promedio = r.promedio, creditos = r.creditos) }
                    }
                    runCatching { misMaterias() }.onSuccess { lista ->
                        _uiState.update { it.copy(misModulos = lista) }
                    }
                    runCatching { misActividades() }.onSuccess { lista ->
                        pendientes = lista.filter { it.estado == EstadoActividad.PENDIENTE }.sortedBy { it.fechaLimite }
                        _uiState.update { it.copy(pendientes = pendientes.size, proximaActividad = pendientes.firstOrNull()) }
                    }
                }
                programarRecordatorios(pendientes, clasesHoy)
            }
            _uiState.update { it.copy(cargando = false) }
        }
    }

    private suspend fun cargarPanelDocente() {
        runCatching { obtenerModulosDocente() }.onSuccess { modulos ->
            val panel = PanelDocente(
                modulos = modulos.size,
                estudiantes = modulos.flatMap { it.estudiantes }.map { it.estudianteId }.distinct().size,
                enRiesgo = modulos.sumOf { it.enRiesgo.size },
                sinNotas = modulos.sumOf { m -> m.estudiantes.count { it.porcentajeEvaluado == 0.0 } }
            )
            _uiState.update { it.copy(panelDocente = panel) }
        }
    }

    private suspend fun cargarPanelAdmin() {
        runCatching {
            val usuarios = listarUsuarios()
            val materias = listarMaterias()
            PanelAdmin(
                estudiantes = usuarios.count { it.rol == Rol.ESTUDIANTE },
                docentes = usuarios.count { it.rol == Rol.DOCENTE },
                modulos = materias.size,
                modulosSinDocente = materias.count { it.docenteId == null },
                carreras = materias.mapNotNull { it.programa }.distinct().size,
                usuariosInactivos = usuarios.count { !it.activo }
            )
        }.onSuccess { panel -> _uiState.update { it.copy(panelAdmin = panel) } }
    }
}
