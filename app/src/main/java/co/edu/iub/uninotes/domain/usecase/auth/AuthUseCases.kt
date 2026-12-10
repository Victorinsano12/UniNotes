package co.edu.iub.uninotes.domain.usecase.auth

import co.edu.iub.uninotes.domain.repository.AuthRepository
import javax.inject.Inject

class IniciarSesionUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(cedula: String, password: String) =
        repository.iniciarSesion(cedula.trim(), password)
}

class CambiarPasswordUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(actual: String, nueva: String) = repository.cambiarPassword(actual, nueva)
}

class ObtenerPerfilUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.obtenerPerfil()
}

class ObtenerSesionUseCase @Inject constructor(private val repository: AuthRepository) {
    operator fun invoke() = repository.sesion
}

class CerrarSesionUseCase @Inject constructor(private val repository: AuthRepository) {
    operator fun invoke() = repository.cerrarSesion()
}
