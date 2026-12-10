package co.edu.iub.uninotes.domain.usecase.actividades

import co.edu.iub.uninotes.domain.model.ActividadInput
import co.edu.iub.uninotes.domain.model.EstadoActividad
import co.edu.iub.uninotes.domain.repository.ActividadRepository
import javax.inject.Inject

class ListarActividadesPublicadasUseCase @Inject constructor(private val repository: ActividadRepository) {
    suspend operator fun invoke(materiaId: Int? = null) = repository.publicadas(materiaId)
}

class GuardarActividadUseCase @Inject constructor(private val repository: ActividadRepository) {
    suspend operator fun invoke(id: Int?, actividad: ActividadInput) =
        if (id == null) repository.crear(actividad) else repository.actualizar(id, actividad)
}

class EliminarActividadUseCase @Inject constructor(private val repository: ActividadRepository) {
    suspend operator fun invoke(id: Int) = repository.eliminar(id)
}

class ListarMisActividadesUseCase @Inject constructor(private val repository: ActividadRepository) {
    suspend operator fun invoke(estado: EstadoActividad? = null, materiaId: Int? = null) =
        repository.mias(estado, materiaId)
}

class MarcarActividadUseCase @Inject constructor(private val repository: ActividadRepository) {
    suspend operator fun invoke(id: Int, completada: Boolean) = repository.marcar(id, completada)
}
