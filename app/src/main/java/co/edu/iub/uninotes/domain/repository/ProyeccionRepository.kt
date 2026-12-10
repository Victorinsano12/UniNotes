package co.edu.iub.uninotes.domain.repository

import co.edu.iub.uninotes.domain.model.Proyeccion

interface ProyeccionRepository {
    suspend fun resumen(): List<Proyeccion>
    suspend fun detalle(materiaId: Int, meta: Double?): Proyeccion
    suspend fun guardarMeta(materiaId: Int, meta: Double): Proyeccion
}
