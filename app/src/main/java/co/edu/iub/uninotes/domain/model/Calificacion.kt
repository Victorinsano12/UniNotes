package co.edu.iub.uninotes.domain.model

import java.time.LocalDate

val PORCENTAJES_CORTES = listOf(30.0, 30.0, 40.0)

data class NotasEstudiante(
    val estudianteId: Int,
    val cedula: String,
    val nombre: String,
    val corte1: Double?,
    val corte2: Double?,
    val corte3: Double?,
    val definitiva: Double,
    val porcentajeEvaluado: Double
)

data class PlanillaCortes(
    val materia: Materia,
    val estudiantes: List<NotasEstudiante>
)

data class NotasCortesInput(
    val estudianteId: Int,
    val corte1: Double?,
    val corte2: Double?,
    val corte3: Double?
)

enum class EstadoMateria(val etiqueta: String) {
    EN_CURSO("En curso"),
    APROBADA("Aprobada"),
    REPROBADA("Reprobada")
}

data class ResumenMateria(
    val materia: Materia,
    val acumulado: Double,
    val porcentajeEvaluado: Double,
    val estado: EstadoMateria
)

data class ResumenCalificaciones(
    val promedio: Double,
    val creditos: Int,
    val materias: List<ResumenMateria>
)

data class NotaEvaluacion(
    val evaluacionId: Int,
    val nombre: String,
    val porcentaje: Double,
    val fecha: LocalDate?,
    val valor: Double?,
    val aporte: Double?
)

data class DetalleCalificaciones(
    val resumen: ResumenMateria,
    val evaluaciones: List<NotaEvaluacion>
)
