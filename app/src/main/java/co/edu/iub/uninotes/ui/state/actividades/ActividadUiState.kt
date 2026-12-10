package co.edu.iub.uninotes.ui.state.actividades

import co.edu.iub.uninotes.domain.model.Actividad
import co.edu.iub.uninotes.domain.model.EstadoActividad
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.domain.model.TipoActividad
import java.time.LocalDate
import java.time.LocalTime

data class ActividadesDocenteUiState(
    val actividades: List<Actividad> = emptyList(),
    val materias: List<Materia> = emptyList(),
    val filtroMateria: Materia? = null,
    val cargando: Boolean = false,
    val error: String? = null
)

data class ActividadFormUiState(
    val id: Int? = null,
    val materias: List<Materia> = emptyList(),
    val materia: Materia? = null,
    val titulo: String = "",
    val descripcion: String = "",
    val tipo: TipoActividad = TipoActividad.TAREA,
    val fecha: LocalDate = LocalDate.now().plusDays(7),
    val hora: LocalTime = LocalTime.of(23, 59),
    val errorMateria: String? = null,
    val errorTitulo: String? = null,
    val errorFecha: String? = null,
    val cargando: Boolean = false,
    val guardando: Boolean = false
) {
    val esEdicion get() = id != null
}

data class MisActividadesUiState(
    val actividades: List<Actividad> = emptyList(),
    val filtroEstado: EstadoActividad? = EstadoActividad.PENDIENTE,
    val cargando: Boolean = false,
    val error: String? = null
)
