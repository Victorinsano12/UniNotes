package co.edu.iub.uninotes.data.mapper.response

import co.edu.iub.uninotes.data.remote.response.HorarioResponse
import co.edu.iub.uninotes.domain.model.Horario

fun HorarioResponse.toDomain() = Horario(
    id = id,
    materiaId = materiaId,
    materiaCodigo = materiaCodigo,
    materiaNombre = materiaNombre,
    color = color,
    docenteNombre = docenteNombre,
    dia = dia,
    diaNombre = diaNombre,
    horaInicio = horaInicio,
    horaFin = horaFin,
    salon = salon
)
