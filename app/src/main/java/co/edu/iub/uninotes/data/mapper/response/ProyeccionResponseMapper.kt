package co.edu.iub.uninotes.data.mapper.response

import co.edu.iub.uninotes.data.remote.response.ProyeccionResponse
import co.edu.iub.uninotes.domain.model.Escenario
import co.edu.iub.uninotes.domain.model.EstadoProyeccion
import co.edu.iub.uninotes.domain.model.Proyeccion

fun ProyeccionResponse.toDomain() = Proyeccion(
    materia = materia.toDomain(),
    acumulado = acumulado,
    porcentajeEvaluado = porcentajeEvaluado,
    porcentajeFaltante = porcentajeFaltante,
    meta = meta,
    metaGuardada = metaGuardada,
    notaNecesaria = notaNecesaria,
    estado = EstadoProyeccion.valueOf(estado),
    mensaje = mensaje,
    escenarios = escenarios.orEmpty().map {
        Escenario(meta = it.meta, notaNecesaria = it.notaNecesaria, estado = EstadoProyeccion.valueOf(it.estado))
    }
)
