package co.edu.iub.uninotes.data.mapper.request

import co.edu.iub.uninotes.data.remote.request.ApunteRequest
import co.edu.iub.uninotes.domain.model.ApunteInput

fun ApunteInput.toRequest() = ApunteRequest(
    materiaId = materiaId,
    titulo = titulo.trim(),
    contenido = contenido.trim()
)
