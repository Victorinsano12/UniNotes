package co.edu.iub.uninotes.data.mapper.request

import co.edu.iub.uninotes.data.remote.request.ActividadRequest
import co.edu.iub.uninotes.domain.model.ActividadInput
import java.time.format.DateTimeFormatter

fun ActividadInput.toRequest() = ActividadRequest(
    materiaId = materiaId,
    titulo = titulo.trim(),
    descripcion = descripcion.trim(),
    tipo = tipo.name,
    fechaLimite = fechaLimite.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
)
