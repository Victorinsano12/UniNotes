package co.edu.iub.uninotes.data.remote.request

data class UsuarioRequest(
    val cedula: String,
    val nombre: String,
    val correo: String?,
    val rol: String,
    val programa: String?,
    val semestre: Int?
)

data class EstadoUsuarioRequest(val activo: Boolean)
