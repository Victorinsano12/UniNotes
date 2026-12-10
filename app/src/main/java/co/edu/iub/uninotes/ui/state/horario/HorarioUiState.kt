package co.edu.iub.uninotes.ui.state.horario

import co.edu.iub.uninotes.domain.model.Horario
import co.edu.iub.uninotes.domain.model.Materia

data class HorarioUiState(
    val clases: List<Horario> = emptyList(),
    val diaSeleccionado: Int = 1,
    val esAdmin: Boolean = false,
    val cargando: Boolean = false,
    val error: String? = null
) {
    val clasesDelDia: List<Horario> get() = clases.filter { it.dia == diaSeleccionado }
    fun cantidadEn(dia: Int) = clases.count { it.dia == dia }
}

data class HorarioFormUiState(
    val id: Int? = null,
    val materias: List<Materia> = emptyList(),
    val materia: Materia? = null,
    val dia: Int = 1,
    val horaInicio: String = "07:00",
    val horaFin: String = "09:00",
    val salon: String = "",
    val errorMateria: String? = null,
    val errorHora: String? = null,
    val errorSalon: String? = null,
    val cargando: Boolean = false,
    val guardando: Boolean = false
) {
    val esEdicion get() = id != null
}
