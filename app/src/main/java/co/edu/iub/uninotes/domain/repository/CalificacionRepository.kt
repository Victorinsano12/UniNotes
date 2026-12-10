package co.edu.iub.uninotes.domain.repository

import co.edu.iub.uninotes.domain.model.DetalleCalificaciones
import co.edu.iub.uninotes.domain.model.NotasCortesInput
import co.edu.iub.uninotes.domain.model.PlanillaCortes
import co.edu.iub.uninotes.domain.model.ResumenCalificaciones

interface CalificacionRepository {
    suspend fun planilla(materiaId: Int): PlanillaCortes
    suspend fun guardarNotas(materiaId: Int, notas: List<NotasCortesInput>): PlanillaCortes

    suspend fun resumen(): ResumenCalificaciones
    suspend fun detalle(materiaId: Int): DetalleCalificaciones
}
