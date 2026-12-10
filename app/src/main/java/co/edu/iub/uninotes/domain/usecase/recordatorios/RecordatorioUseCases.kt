package co.edu.iub.uninotes.domain.usecase.recordatorios

import co.edu.iub.uninotes.domain.model.Actividad
import co.edu.iub.uninotes.domain.model.Horario
import co.edu.iub.uninotes.domain.repository.RecordatorioRepository
import javax.inject.Inject

class ProgramarRecordatoriosUseCase @Inject constructor(private val repository: RecordatorioRepository) {
    operator fun invoke(actividadesPendientes: List<Actividad>, clasesHoy: List<Horario>) {
        repository.programarActividades(actividadesPendientes)
        repository.programarClases(clasesHoy)
    }
}
