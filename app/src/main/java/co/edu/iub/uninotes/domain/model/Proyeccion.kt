package co.edu.iub.uninotes.domain.model

enum class EstadoProyeccion(val etiqueta: String) {
    ALCANZABLE("Alcanzable"),
    INALCANZABLE("No alcanzable"),
    ASEGURADA("Asegurada"),
    DEFINITIVA("Nota definitiva")
}

data class Escenario(
    val meta: Double,
    val notaNecesaria: Double?,
    val estado: EstadoProyeccion
)

data class Proyeccion(
    val materia: Materia,
    val acumulado: Double,
    val porcentajeEvaluado: Double,
    val porcentajeFaltante: Double,
    val meta: Double,
    val metaGuardada: Boolean,
    val notaNecesaria: Double?,
    val estado: EstadoProyeccion,
    val mensaje: String,
    val escenarios: List<Escenario>
)
