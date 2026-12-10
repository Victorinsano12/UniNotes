package co.edu.iub.uninotes.domain.repository

import co.edu.iub.uninotes.domain.model.Horario
import co.edu.iub.uninotes.domain.model.HorarioInput

interface HorarioRepository {
    suspend fun listar(materiaId: Int?): List<Horario>
    suspend fun miHorario(): List<Horario>
    suspend fun crear(horario: HorarioInput): Horario
    suspend fun actualizar(id: Int, horario: HorarioInput): Horario
    suspend fun eliminar(id: Int)
}
