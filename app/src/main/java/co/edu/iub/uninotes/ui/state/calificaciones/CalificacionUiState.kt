package co.edu.iub.uninotes.ui.state.calificaciones

import co.edu.iub.uninotes.domain.model.DetalleCalificaciones
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.domain.model.ModuloDocente
import co.edu.iub.uninotes.domain.model.NotasEstudiante
import co.edu.iub.uninotes.ui.util.coincideCon
import co.edu.iub.uninotes.domain.model.PlanillaCortes
import co.edu.iub.uninotes.domain.model.ResumenCalificaciones
import co.edu.iub.uninotes.domain.model.Usuario

data class DocenteMateriasUiState(
    val materias: List<Materia> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

data class CamposCortes(val corte1: String = "", val corte2: String = "", val corte3: String = "") {
    fun comoLista() = listOf(corte1, corte2, corte3)
}

data class PlanillaUiState(
    val planilla: PlanillaCortes? = null,
    val campos: Map<Int, CamposCortes> = emptyMap(),
    val errores: Map<Int, Set<Int>> = emptyMap(),
    val busqueda: String = "",
    val cargando: Boolean = false,
    val guardando: Boolean = false,
    val error: String? = null
) {
    val estadisticas: EstadisticasCurso?
        get() {
            val planilla = planilla ?: return null
            val evaluados = planilla.estudiantes.filter { it.porcentajeEvaluado > 0 }
            if (evaluados.isEmpty()) return null
            val notas = evaluados.map { it.definitiva }
            val minima = planilla.materia.notaMinima
            return EstadisticasCurso(
                promedio = notas.average(),
                mejor = notas.max(),
                peor = notas.min(),
                aprueban = notas.count { it >= minima },
                reprueban = notas.count { it < minima },
                sinNotas = planilla.estudiantes.size - evaluados.size,
                rangos = listOf(
                    "0 – 2.9" to notas.count { it < 3.0 },
                    "3 – 3.9" to notas.count { it >= 3.0 && it < 4.0 },
                    "4 – 5" to notas.count { it >= 4.0 }
                )
            )
        }
}

data class EstadisticasCurso(
    val promedio: Double,
    val mejor: Double,
    val peor: Double,
    val aprueban: Int,
    val reprueban: Int,
    val sinNotas: Int,
    val rangos: List<Pair<String, Int>>
)
data class DocenteModulosUiState(
    val modulos: List<ModuloDocente> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

data class MisEstudiantesUiState(
    val modulos: List<ModuloDocente> = emptyList(),
    val moduloId: Int? = null,
    val busqueda: String = "",
    val soloEnRiesgo: Boolean = false,
    val cargando: Boolean = false,
    val error: String? = null
) {
    val filas: List<FilaEstudiante>
        get() = modulos
            .filter { moduloId == null || it.materia.id == moduloId }
            .flatMap { modulo ->
                modulo.estudiantes.map { e ->
                    FilaEstudiante(e, modulo.materia, enRiesgo = e in modulo.enRiesgo)
                }
            }
            .filter { busqueda.isBlank() || it.estudiante.nombre.coincideCon(busqueda) || it.estudiante.cedula.contains(busqueda.trim()) }
            .filter { !soloEnRiesgo || it.enRiesgo }
            .sortedWith(compareBy({ !it.enRiesgo }, { it.estudiante.nombre }))

    val totalEnRiesgo: Int get() = modulos.sumOf { it.enRiesgo.size }
}

data class FilaEstudiante(val estudiante: NotasEstudiante, val materia: Materia, val enRiesgo: Boolean)

data class MisNotasUiState(
    val resumen: ResumenCalificaciones? = null,
    val cargando: Boolean = false,
    val error: String? = null,
    val generandoBoletin: Boolean = false,
    val boletin: Boletin? = null
)

data class Boletin(
    val estudiante: Usuario,
    val filas: List<FilaBoletin>,
    val promedio: Double,
    val creditos: Int
)

data class FilaBoletin(
    val modulo: String,
    val creditos: Int,
    val cortes: List<Double?>,
    val acumulado: Double,
    val estado: String
)

data class DetalleNotasUiState(
    val detalle: DetalleCalificaciones? = null,
    val cargando: Boolean = false,
    val error: String? = null
)
