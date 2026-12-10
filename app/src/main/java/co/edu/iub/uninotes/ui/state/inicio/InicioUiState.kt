package co.edu.iub.uninotes.ui.state.inicio

import co.edu.iub.uninotes.domain.model.Actividad
import co.edu.iub.uninotes.domain.model.Horario
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.domain.model.Usuario

data class InicioUiState(
    val usuario: Usuario? = null,
    val cargando: Boolean = false,
    val clasesHoy: List<Horario> = emptyList(),
    val cargandoClases: Boolean = false,
    val promedio: Double? = null,
    val creditos: Int = 0,
    val pendientes: Int = 0,
    val proximaActividad: Actividad? = null,
    val misModulos: List<Materia> = emptyList(),
    val panelAdmin: PanelAdmin? = null,
    val panelDocente: PanelDocente? = null
)

data class PanelDocente(
    val modulos: Int,
    val estudiantes: Int,
    val enRiesgo: Int,
    val sinNotas: Int
)

data class PanelAdmin(
    val estudiantes: Int,
    val docentes: Int,
    val modulos: Int,
    val modulosSinDocente: Int,
    val carreras: Int,
    val usuariosInactivos: Int
)
