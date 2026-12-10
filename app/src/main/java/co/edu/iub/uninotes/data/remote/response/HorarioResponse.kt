package co.edu.iub.uninotes.data.remote.response

data class HorarioResponse(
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
