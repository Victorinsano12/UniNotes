package co.edu.iub.uninotes.ui.state.usuarios

import co.edu.iub.uninotes.ui.util.coincideCon
import co.edu.iub.uninotes.domain.model.Rol
import co.edu.iub.uninotes.domain.model.Usuario

data class UsuariosUiState(
    val usuarios: List<Usuario> = emptyList(),
    val filtroRol: Rol? = null,
    val busqueda: String = "",
    val cargando: Boolean = false,
    val error: String? = null
) {
    val usuariosFiltrados: List<Usuario>
        get() = if (busqueda.isBlank()) usuarios else usuarios.filter {
            it.nombre.coincideCon(busqueda) || it.cedula.contains(busqueda.trim())
        }
}

data class UsuarioFormUiState(
    val id: Int? = null,
    val cedula: String = "",
    val nombre: String = "",
    val correo: String = "",
    val rol: Rol = Rol.ESTUDIANTE,
    val programa: String = "",
    val programas: List<String> = emptyList(),
    val semestre: String = "",
    val errorCedula: String? = null,
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorPrograma: String? = null,
    val errorSemestre: String? = null,
    val cargando: Boolean = false,
    val guardando: Boolean = false
) {
    val esEdicion get() = id != null
}
