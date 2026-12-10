package co.edu.iub.uninotes.data.mapper.response

import co.edu.iub.uninotes.data.remote.response.ActividadResponse
import co.edu.iub.uninotes.domain.model.Actividad
import co.edu.iub.uninotes.domain.model.EstadoActividad
import co.edu.iub.uninotes.domain.model.TipoActividad
import java.time.LocalDateTime

fun ActividadResponse.toDomain() = Actividad(
    id = id,
    materiaId = materiaId,
    materiaNombre = materiaNombre,
    color = color,
    titulo = titulo,
    descripcion = descripcion,
    tipo = TipoActividad.valueOf(tipo),
    fechaLimite = LocalDateTime.parse(fechaLimite),
    estado = estado?.let(EstadoActividad::valueOf),
    completadas = completadas,
    totalEstudiantes = totalEstudiantes
)
