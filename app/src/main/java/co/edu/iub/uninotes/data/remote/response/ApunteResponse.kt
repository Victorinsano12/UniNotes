package co.edu.iub.uninotes.data.remote.response

data class FotoResponse(val id: Int, val url: String)

data class ApunteResponse(
    val id: Int,
    val materiaId: Int,
    val materiaNombre: String,
    val color: String,
    val titulo: String,
    val contenido: String,
    val creadoEn: String,
    val actualizadoEn: String,
    val fotos: List<FotoResponse>
)
