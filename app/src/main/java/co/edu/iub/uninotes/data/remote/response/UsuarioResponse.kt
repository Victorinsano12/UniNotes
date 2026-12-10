package co.edu.iub.uninotes.data.remote.response

data class UsuarioResponse(
    val id: Int,
    val cedula: String,
    val nombre: String,
    val correo: String?,
    val rol: String,
    val programa: String?,
    val semestre: Int?,
    val activo: Boolean,
    val debeCambiarPassword: Boolean
)

data class LoginResponse(val token: String, val usuario: UsuarioResponse)
