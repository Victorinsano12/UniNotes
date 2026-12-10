package co.edu.iub.uninotes.data.mapper.response

import co.edu.iub.uninotes.data.remote.response.MateriaResponse
import co.edu.iub.uninotes.domain.model.Materia

fun MateriaResponse.toDomain() = Materia(
    id = id,
    codigo = codigo,
    nombre = nombre,
    creditos = creditos,
    notaMinima = notaMinima,
    color = color,
    docenteId = docenteId,
    docenteNombre = docenteNombre,
    programa = programa,
    semestre = semestre
)
