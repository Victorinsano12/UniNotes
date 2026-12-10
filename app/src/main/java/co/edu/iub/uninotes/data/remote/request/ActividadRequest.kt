package co.edu.iub.uninotes.data.remote.request

data class ActividadRequest(
    val materiaId: Int,
    val titulo: String,
    val descripcion: String,
    val tipo: String,
    val fechaLimite: String
)
