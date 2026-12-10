package co.edu.iub.uninotes.domain.repository

import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.domain.model.MateriaInput

interface MateriaRepository {
    suspend fun listar(busqueda: String?): List<Materia>
    suspend fun misMaterias(): List<Materia>
    suspend fun programas(): List<String>
    suspend fun obtener(id: Int): Materia
    suspend fun crear(materia: MateriaInput): Materia
    suspend fun actualizar(id: Int, materia: MateriaInput): Materia
    suspend fun asignarDocente(id: Int, docenteId: Int?): Materia
    suspend fun eliminar(id: Int)
}
