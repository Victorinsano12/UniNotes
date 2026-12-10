package co.edu.iub.uninotes.data.remote.response

data class FilaCortesResponse(
    val estudianteId: Int,
    val cedula: String,
    val nombre: String,
    val corte1: Double?,
    val corte2: Double?,
    val corte3: Double?,
    val definitiva: Double,
    val porcentajeEvaluado: Double
)

data class PlanillaCortesResponse(
    val materia: MateriaResponse,
    val estudiantes: List<FilaCortesResponse>
)

data class ResumenMateriaResponse(
    val materia: MateriaResponse,
    val acumulado: Double,
    val porcentajeEvaluado: Double,
    val estado: String
)

data class ResumenCalificacionesResponse(
    val promedio: Double,
    val creditos: Int,
    val materias: List<ResumenMateriaResponse>
)

data class NotaEvaluacionResponse(
    val evaluacionId: Int,
    val nombre: String,
    val porcentaje: Double,
    val fecha: String?,
    val valor: Double?,
    val aporte: Double?
)

data class DetalleCalificacionesResponse(
    val resumen: ResumenMateriaResponse,
    val evaluaciones: List<NotaEvaluacionResponse>
)
