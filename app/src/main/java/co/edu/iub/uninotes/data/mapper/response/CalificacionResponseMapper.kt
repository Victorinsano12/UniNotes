package co.edu.iub.uninotes.data.mapper.response

import co.edu.iub.uninotes.data.remote.response.DetalleCalificacionesResponse
import co.edu.iub.uninotes.data.remote.response.PlanillaCortesResponse
import co.edu.iub.uninotes.data.remote.response.ResumenCalificacionesResponse
import co.edu.iub.uninotes.data.remote.response.ResumenMateriaResponse
import co.edu.iub.uninotes.domain.model.DetalleCalificaciones
import co.edu.iub.uninotes.domain.model.EstadoMateria
import co.edu.iub.uninotes.domain.model.NotaEvaluacion
import co.edu.iub.uninotes.domain.model.NotasEstudiante
import co.edu.iub.uninotes.domain.model.PlanillaCortes
import co.edu.iub.uninotes.domain.model.ResumenCalificaciones
import co.edu.iub.uninotes.domain.model.ResumenMateria
import java.time.LocalDate

fun PlanillaCortesResponse.toDomain() = PlanillaCortes(
    materia = materia.toDomain(),
    estudiantes = estudiantes.map {
        NotasEstudiante(
            estudianteId = it.estudianteId,
            cedula = it.cedula,
            nombre = it.nombre,
            corte1 = it.corte1,
            corte2 = it.corte2,
            corte3 = it.corte3,
            definitiva = it.definitiva,
            porcentajeEvaluado = it.porcentajeEvaluado
        )
    }
)
fun ResumenMateriaResponse.toDomain() = ResumenMateria(
    materia = materia.toDomain(),
    acumulado = acumulado,
    porcentajeEvaluado = porcentajeEvaluado,
    estado = EstadoMateria.valueOf(estado)
)

fun ResumenCalificacionesResponse.toDomain() = ResumenCalificaciones(
    promedio = promedio,
    creditos = creditos,
    materias = materias.map { it.toDomain() }
)

fun DetalleCalificacionesResponse.toDomain() = DetalleCalificaciones(
    resumen = resumen.toDomain(),
    evaluaciones = evaluaciones.map {
        NotaEvaluacion(
            evaluacionId = it.evaluacionId,
            nombre = it.nombre,
            porcentaje = it.porcentaje,
            fecha = it.fecha?.let(LocalDate::parse),
            valor = it.valor,
            aporte = it.aporte
        )
    }
)
