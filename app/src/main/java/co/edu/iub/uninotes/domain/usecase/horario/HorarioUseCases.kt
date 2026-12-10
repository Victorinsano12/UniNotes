package co.edu.iub.uninotes.domain.usecase.horario

import co.edu.iub.uninotes.domain.model.HorarioInput
import co.edu.iub.uninotes.domain.repository.HorarioRepository
import javax.inject.Inject

class ListarHorariosUseCase @Inject constructor(private val repository: HorarioRepository) {
    suspend operator fun invoke(materiaId: Int? = null) = repository.listar(materiaId)
}

class MiHorarioUseCase @Inject constructor(private val repository: HorarioRepository) {
    suspend operator fun invoke() = repository.miHorario()
}

class CrearHorarioUseCase @Inject constructor(private val repository: HorarioRepository) {
    suspend operator fun invoke(horario: HorarioInput) = repository.crear(horario)
}

class ActualizarHorarioUseCase @Inject constructor(private val repository: HorarioRepository) {
    suspend operator fun invoke(id: Int, horario: HorarioInput) = repository.actualizar(id, horario)
}

class EliminarHorarioUseCase @Inject constructor(private val repository: HorarioRepository) {
    suspend operator fun invoke(id: Int) = repository.eliminar(id)
}
