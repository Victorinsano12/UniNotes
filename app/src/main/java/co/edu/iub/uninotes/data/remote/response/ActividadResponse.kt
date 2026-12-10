package co.edu.iub.uninotes.data.remote.response

data class ActividadResponse(
    val id: Int,
    val materiaId: Int,
    val materiaNombre: String,
    val color: String,
    val titulo: String,
    val descripcion: String,
    val tipo: String,
    val fechaLimite: String,
    val estado: String?,
    val completadas: Int?,
    val totalEstudiantes: Int?
)
