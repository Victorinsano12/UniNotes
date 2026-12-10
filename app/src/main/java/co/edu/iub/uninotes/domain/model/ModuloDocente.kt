package co.edu.iub.uninotes.domain.model

data class ModuloDocente(
    val materia: Materia,
    val estudiantes: List<NotasEstudiante>,
    val clases: List<Horario>
) {
    val evaluados: List<NotasEstudiante> get() = estudiantes.filter { it.porcentajeEvaluado > 0 }

    val promedio: Double? get() = evaluados.map { it.definitiva }.takeIf { it.isNotEmpty() }?.average()

    val enRiesgo: List<NotasEstudiante> get() = evaluados.filter { it.definitiva < materia.notaMinima }
}
