package co.edu.iub.uninotes.data.remote.request

data class MateriaRequest(
    val codigo: String,
    val nombre: String,
    val creditos: Int,
    val color: String,
    val docenteId: Int?,
    val programa: String?,
    val semestre: Int?
)

data class AsignarDocenteRequest(val docenteId: Int?)
