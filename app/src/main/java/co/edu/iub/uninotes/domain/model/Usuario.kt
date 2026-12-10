package co.edu.iub.uninotes.domain.model

enum class Rol(val etiqueta: String) {
    ADMIN("Administrador"),
    DOCENTE("Docente"),
    ESTUDIANTE("Estudiante")
}

data class Usuario(
    val id: Int,
    val cedula: String,
    val nombre: String,
    val correo: String?,
    val rol: Rol,
    val programa: String?,
    val semestre: Int?,
    val activo: Boolean,
    val debeCambiarPassword: Boolean
)

data class UsuarioInput(
    val cedula: String,
    val nombre: String,
    val correo: String?,
    val rol: Rol,
    val programa: String?,
    val semestre: Int?
)

data class Sesion(
    val token: String,
    val usuario: Usuario
)
