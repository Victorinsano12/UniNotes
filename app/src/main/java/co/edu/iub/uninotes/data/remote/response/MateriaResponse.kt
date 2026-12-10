package co.edu.iub.uninotes.data.remote.response

data class MateriaResponse(
    val id: Int,
    val codigo: String,
    val nombre: String,
    val creditos: Int,
    val notaMinima: Double,
    val color: String,
    val docenteId: Int?,
    val docenteNombre: String?,
    val programa: String?,
    val semestre: Int?
)
