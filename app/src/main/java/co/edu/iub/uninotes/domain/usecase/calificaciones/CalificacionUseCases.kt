package co.edu.iub.uninotes.domain.usecase.calificaciones

import co.edu.iub.uninotes.domain.model.ModuloDocente
import co.edu.iub.uninotes.domain.model.NotasCortesInput
import co.edu.iub.uninotes.domain.repository.CalificacionRepository
import co.edu.iub.uninotes.domain.repository.HorarioRepository
import co.edu.iub.uninotes.domain.repository.MateriaRepository
import javax.inject.Inject

class ObtenerModulosDocenteUseCase @Inject constructor(
    private val materiaRepository: MateriaRepository,
    private val calificacionRepository: CalificacionRepository,
    private val horarioRepository: HorarioRepository
) {
    suspend operator fun invoke(): List<ModuloDocente> {
        val clases = horarioRepository.miHorario()
        return materiaRepository.misMaterias().map { materia ->
            ModuloDocente(
                materia = materia,
                estudiantes = calificacionRepository.planilla(materia.id).estudiantes,
                clases = clases.filter { it.materiaId == materia.id }.sortedWith(compareBy({ it.dia }, { it.horaInicio }))
            )
        }.sortedBy { it.materia.nombre }
    }
}

class ObtenerPlanillaUseCase @Inject constructor(private val repository: CalificacionRepository) {
    suspend operator fun invoke(materiaId: Int) = repository.planilla(materiaId)
}

class GuardarNotasUseCase @Inject constructor(private val repository: CalificacionRepository) {
    suspend operator fun invoke(materiaId: Int, notas: List<NotasCortesInput>) =
        repository.guardarNotas(materiaId, notas)
}

class ObtenerResumenNotasUseCase @Inject constructor(private val repository: CalificacionRepository) {
    suspend operator fun invoke() = repository.resumen()
}

class ObtenerDetalleNotasUseCase @Inject constructor(private val repository: CalificacionRepository) {
    suspend operator fun invoke(materiaId: Int) = repository.detalle(materiaId)
}
