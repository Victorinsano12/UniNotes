package co.edu.iub.uninotes.domain.model

data class Horario(
    val id: Int,
    val materiaId: Int,
    val materiaCodigo: String,
    val materiaNombre: String,
    val color: String,
    val docenteNombre: String?,
    val dia: Int,
    val diaNombre: String,
    val horaInicio: String,
    val horaFin: String,
    val salon: String
)

data class HorarioInput(
    val materiaId: Int,
    val dia: Int,
    val horaInicio: String,
    val horaFin: String,
    val salon: String
)

val DIAS_SEMANA = mapOf(
    1 to "Lunes", 2 to "Martes", 3 to "Miércoles",
    4 to "Jueves", 5 to "Viernes", 6 to "Sábado"
)
