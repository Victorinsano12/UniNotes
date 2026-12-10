package co.edu.iub.uninotes.domain.usecase.matriculas

import co.edu.iub.uninotes.domain.repository.MatriculaRepository
import javax.inject.Inject

class ConsultarMatriculasUseCase @Inject constructor(private val repository: MatriculaRepository) {
    suspend operator fun invoke(cedula: String) = repository.consultar(cedula.trim())
}

class MatricularMateriaUseCase @Inject constructor(private val repository: MatriculaRepository) {
    suspend operator fun invoke(cedula: String, materiaId: Int) = repository.matricular(cedula.trim(), materiaId)
}

class RetirarMateriaUseCase @Inject constructor(private val repository: MatriculaRepository) {
    suspend operator fun invoke(matriculaId: Int) = repository.retirar(matriculaId)
}
