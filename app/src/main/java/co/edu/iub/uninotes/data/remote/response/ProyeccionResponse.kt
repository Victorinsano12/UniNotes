package co.edu.iub.uninotes.data.remote.response

data class EscenarioResponse(val meta: Double, val notaNecesaria: Double?, val estado: String)

data class ProyeccionResponse(
    val materia: MateriaResponse,
    val acumulado: Double,
    val porcentajeEvaluado: Double,
    val porcentajeFaltante: Double,
    val meta: Double,
    val metaGuardada: Boolean,
    val notaNecesaria: Double?,
    val estado: String,
    val mensaje: String,
    val escenarios: List<EscenarioResponse>?
)
