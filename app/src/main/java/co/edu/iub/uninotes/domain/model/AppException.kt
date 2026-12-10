package co.edu.iub.uninotes.domain.model

class AppException(mensaje: String, val codigo: Int? = null) : Exception(mensaje)
