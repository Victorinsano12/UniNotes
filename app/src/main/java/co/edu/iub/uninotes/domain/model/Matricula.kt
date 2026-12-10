package co.edu.iub.uninotes.domain.model

import java.time.LocalDateTime

data class Matricula(
    val id: Int,
    val fecha: LocalDateTime,
    val materia: Materia
)

data class MatriculasEstudiante(
    val estudiante: Usuario,
    val creditosMatriculados: Int,
    val creditosMaximos: Int,
    val matriculas: List<Matricula>
)
