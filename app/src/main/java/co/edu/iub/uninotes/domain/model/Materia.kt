package co.edu.iub.uninotes.domain.model

data class Materia(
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

data class MateriaInput(
    val codigo: String,
    val nombre: String,
    val creditos: Int,
    val color: String,
    val docenteId: Int?,
    val programa: String?,
    val semestre: Int?
)
