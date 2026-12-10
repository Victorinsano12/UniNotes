package co.edu.iub.uninotes.data.mapper.request

import co.edu.iub.uninotes.data.remote.request.UsuarioRequest
import co.edu.iub.uninotes.domain.model.UsuarioInput

fun UsuarioInput.toRequest() = UsuarioRequest(
    cedula = cedula.trim(),
    nombre = nombre.trim(),
    correo = correo?.trim()?.ifBlank { null },
    rol = rol.name,
    programa = programa?.trim()?.ifBlank { null },
    semestre = semestre
)
