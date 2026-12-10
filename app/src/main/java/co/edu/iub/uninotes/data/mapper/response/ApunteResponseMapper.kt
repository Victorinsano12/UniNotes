package co.edu.iub.uninotes.data.mapper.response

import co.edu.iub.uninotes.BuildConfig
import co.edu.iub.uninotes.data.remote.response.ApunteResponse
import co.edu.iub.uninotes.domain.model.Apunte
import co.edu.iub.uninotes.domain.model.Foto
import java.time.LocalDateTime

fun ApunteResponse.toDomain() = Apunte(
    id = id,
    materiaId = materiaId,
    materiaNombre = materiaNombre,
    color = color,
    titulo = titulo,
    contenido = contenido,
    creadoEn = LocalDateTime.parse(creadoEn),
    actualizadoEn = LocalDateTime.parse(actualizadoEn),
    fotos = fotos.map { Foto(id = it.id, url = BuildConfig.BASE_URL + it.url) }
)
