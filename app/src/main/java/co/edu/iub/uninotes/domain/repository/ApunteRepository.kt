package co.edu.iub.uninotes.domain.repository

import co.edu.iub.uninotes.domain.model.Apunte
import co.edu.iub.uninotes.domain.model.ApunteInput

interface ApunteRepository {
    suspend fun listar(materiaId: Int?, busqueda: String?): List<Apunte>
    suspend fun obtener(id: Int): Apunte
    suspend fun crear(apunte: ApunteInput): Apunte
    suspend fun actualizar(id: Int, apunte: ApunteInput): Apunte
    suspend fun eliminar(id: Int)
    suspend fun agregarFoto(apunteId: Int, uri: String): Apunte
    suspend fun eliminarFoto(fotoId: Int): Apunte
}
