package co.edu.iub.uninotes.domain.usecase.materias

import co.edu.iub.uninotes.domain.model.MateriaInput
import co.edu.iub.uninotes.domain.repository.MateriaRepository
import javax.inject.Inject

class ListarMateriasUseCase @Inject constructor(private val repository: MateriaRepository) {
    suspend operator fun invoke(busqueda: String? = null) = repository.listar(busqueda)
}

class MisMateriasUseCase @Inject constructor(private val repository: MateriaRepository) {
    suspend operator fun invoke() = repository.misMaterias()
}

class ListarProgramasUseCase @Inject constructor(private val repository: MateriaRepository) {
    suspend operator fun invoke() = repository.programas()
}

class ObtenerMateriaUseCase @Inject constructor(private val repository: MateriaRepository) {
    suspend operator fun invoke(id: Int) = repository.obtener(id)
}

class CrearMateriaUseCase @Inject constructor(private val repository: MateriaRepository) {
    suspend operator fun invoke(materia: MateriaInput) = repository.crear(materia)
}

class ActualizarMateriaUseCase @Inject constructor(private val repository: MateriaRepository) {
    suspend operator fun invoke(id: Int, materia: MateriaInput) = repository.actualizar(id, materia)
}

class AsignarDocenteUseCase @Inject constructor(private val repository: MateriaRepository) {
    suspend operator fun invoke(materiaId: Int, docenteId: Int?) = repository.asignarDocente(materiaId, docenteId)
}

class EliminarMateriaUseCase @Inject constructor(private val repository: MateriaRepository) {
    suspend operator fun invoke(id: Int) = repository.eliminar(id)
}
