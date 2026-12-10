package co.edu.iub.uninotes.data.mapper.request

import co.edu.iub.uninotes.data.remote.request.MateriaRequest
import co.edu.iub.uninotes.domain.model.MateriaInput

fun MateriaInput.toRequest() = MateriaRequest(
    codigo = codigo.trim(),
    nombre = nombre.trim(),
    creditos = creditos,
    color = color,
    docenteId = docenteId,
    programa = programa,
    semestre = semestre
)
