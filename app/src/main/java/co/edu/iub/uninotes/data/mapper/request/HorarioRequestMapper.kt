package co.edu.iub.uninotes.data.mapper.request

import co.edu.iub.uninotes.data.remote.request.HorarioRequest
import co.edu.iub.uninotes.domain.model.HorarioInput

fun HorarioInput.toRequest() = HorarioRequest(
    materiaId = materiaId,
    dia = dia,
    horaInicio = horaInicio,
    horaFin = horaFin,
    salon = salon.trim()
)
