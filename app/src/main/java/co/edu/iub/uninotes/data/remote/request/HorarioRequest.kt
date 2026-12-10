package co.edu.iub.uninotes.data.remote.request

data class HorarioRequest(
    val materiaId: Int,
    val dia: Int,
    val horaInicio: String,
    val horaFin: String,
    val salon: String
)
