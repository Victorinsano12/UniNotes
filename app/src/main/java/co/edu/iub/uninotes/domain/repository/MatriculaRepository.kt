package co.edu.iub.uninotes.domain.repository

import co.edu.iub.uninotes.domain.model.MatriculasEstudiante

interface MatriculaRepository {
    suspend fun consultar(cedula: String): MatriculasEstudiante
    suspend fun matricular(cedula: String, materiaId: Int): MatriculasEstudiante
    suspend fun retirar(matriculaId: Int)
}
