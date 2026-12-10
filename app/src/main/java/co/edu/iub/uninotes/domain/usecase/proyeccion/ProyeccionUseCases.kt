package co.edu.iub.uninotes.domain.usecase.proyeccion

import co.edu.iub.uninotes.domain.repository.ProyeccionRepository
import javax.inject.Inject

class ObtenerProyeccionesUseCase @Inject constructor(private val repository: ProyeccionRepository) {
    suspend operator fun invoke() = repository.resumen()
}

class CalcularProyeccionUseCase @Inject constructor(private val repository: ProyeccionRepository) {
    suspend operator fun invoke(materiaId: Int, meta: Double? = null) = repository.detalle(materiaId, meta)
}

class GuardarMetaUseCase @Inject constructor(private val repository: ProyeccionRepository) {
    suspend operator fun invoke(materiaId: Int, meta: Double) = repository.guardarMeta(materiaId, meta)
}
