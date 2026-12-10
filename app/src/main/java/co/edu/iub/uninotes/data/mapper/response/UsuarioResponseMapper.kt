package co.edu.iub.uninotes.data.mapper.response

import co.edu.iub.uninotes.data.remote.response.UsuarioResponse
import co.edu.iub.uninotes.domain.model.Rol
import co.edu.iub.uninotes.domain.model.Usuario

fun UsuarioResponse.toDomain() = Usuario(
    id = id,
    cedula = cedula,
    nombre = nombre,
    correo = correo,
    rol = Rol.valueOf(rol),
    programa = programa,
    semestre = semestre,
    activo = activo,
    debeCambiarPassword = debeCambiarPassword
)
