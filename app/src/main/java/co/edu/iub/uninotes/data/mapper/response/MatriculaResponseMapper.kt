package co.edu.iub.uninotes.data.mapper.response

import co.edu.iub.uninotes.data.remote.response.MatriculaResponse
import co.edu.iub.uninotes.data.remote.response.MatriculasEstudianteResponse
import co.edu.iub.uninotes.domain.model.Matricula
import co.edu.iub.uninotes.domain.model.MatriculasEstudiante
import java.time.LocalDateTime

fun MatriculaResponse.toDomain() = Matricula(
    id = id,
    fecha = LocalDateTime.parse(fecha),
    materia = materia.toDomain()
)

fun MatriculasEstudianteResponse.toDomain() = MatriculasEstudiante(
    estudiante = estudiante.toDomain(),
    creditosMatriculados = creditosMatriculados,
    creditosMaximos = creditosMaximos,
    matriculas = matriculas.map { it.toDomain() }
)
