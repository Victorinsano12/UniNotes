package co.edu.iub.uninotes.data.remote.response

data class MatriculaResponse(val id: Int, val fecha: String, val materia: MateriaResponse)

data class MatriculasEstudianteResponse(
    val estudiante: UsuarioResponse,
    val creditosMatriculados: Int,
    val creditosMaximos: Int,
    val matriculas: List<MatriculaResponse>
)
