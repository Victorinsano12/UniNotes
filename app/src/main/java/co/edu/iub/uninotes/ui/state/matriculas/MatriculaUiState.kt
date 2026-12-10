package co.edu.iub.uninotes.ui.state.matriculas

import co.edu.iub.uninotes.ui.util.coincideCon
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.domain.model.MatriculasEstudiante
import co.edu.iub.uninotes.domain.model.Usuario

data class InscripcionDialogo(
    val cedula: String = "",
    val nombre: String = "",
    val programa: String? = null,
    val semestre: String = "1",
    val errorCedula: String? = null,
    val errorNombre: String? = null,
    val errorPrograma: String? = null,
    val guardando: Boolean = false
)

data class MatriculasUiState(
    val cedula: String = "",
    val errorCedula: String? = null,
    val resultado: MatriculasEstudiante? = null,
    val estudiantes: List<Usuario> = emptyList(),
    val catalogo: List<Materia> = emptyList(),
    val programas: List<String> = emptyList(),
    val filtroCatalogo: String? = null,
    val busquedaCatalogo: String = "",
    val buscando: Boolean = false,
    val procesando: Boolean = false,
    val error: String? = null,
    val mostrarCatalogo: Boolean = false,
    val inscripcion: InscripcionDialogo? = null
) {
    val sugerencias: List<Usuario>
        get() = if (cedula.isBlank() || resultado != null) emptyList() else estudiantes.filter {
            it.cedula.startsWith(cedula) || it.nombre.coincideCon(cedula)
        }.take(8)

    val disponibles: List<Materia>
        get() {
            val matriculadas = resultado?.matriculas?.map { it.materia.id }.orEmpty().toSet()
            return catalogo
                .filter { it.id !in matriculadas }
                .filter { filtroCatalogo == null || it.programa == filtroCatalogo || it.programa == null }
                .filter { busquedaCatalogo.isBlank() || it.nombre.coincideCon(busquedaCatalogo) || it.codigo.coincideCon(busquedaCatalogo) }
                .sortedWith(compareBy({ it.semestre ?: 99 }, { it.nombre }))
        }
}
