package co.edu.iub.uninotes.domain.usecase.apuntes

import co.edu.iub.uninotes.domain.model.ApunteInput
import co.edu.iub.uninotes.domain.repository.ApunteRepository
import javax.inject.Inject

class ListarApuntesUseCase @Inject constructor(private val repository: ApunteRepository) {
    suspend operator fun invoke(materiaId: Int? = null, busqueda: String? = null) =
        repository.listar(materiaId, busqueda)
}

class ObtenerApunteUseCase @Inject constructor(private val repository: ApunteRepository) {
    suspend operator fun invoke(id: Int) = repository.obtener(id)
}

class GuardarApunteUseCase @Inject constructor(private val repository: ApunteRepository) {
    suspend operator fun invoke(id: Int?, apunte: ApunteInput) =
        if (id == null) repository.crear(apunte) else repository.actualizar(id, apunte)
}

class EliminarApunteUseCase @Inject constructor(private val repository: ApunteRepository) {
    suspend operator fun invoke(id: Int) = repository.eliminar(id)
}

class AgregarFotoUseCase @Inject constructor(private val repository: ApunteRepository) {
    suspend operator fun invoke(apunteId: Int, uri: String) = repository.agregarFoto(apunteId, uri)
}

class EliminarFotoUseCase @Inject constructor(private val repository: ApunteRepository) {
    suspend operator fun invoke(fotoId: Int) = repository.eliminarFoto(fotoId)
}
