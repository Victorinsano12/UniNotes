package co.edu.iub.uninotes.ui.state.materias

import co.edu.iub.uninotes.ui.util.coincideCon
import co.edu.iub.uninotes.domain.model.Horario
import co.edu.iub.uninotes.domain.model.Materia
import co.edu.iub.uninotes.domain.model.Usuario

data class MateriasUiState(
    val materias: List<Materia> = emptyList(),
    val busqueda: String = "",
    val programa: String? = null,
    val cargando: Boolean = false,
    val error: String? = null
) {
    val materiasFiltradas: List<Materia>
        get() = materias.filter { programa == null || it.programa == programa }.filter {
            busqueda.isBlank() ||
                it.nombre.coincideCon(busqueda) || it.codigo.coincideCon(busqueda)
        }.sortedWith(compareBy({ it.programa ?: "~" }, { it.semestre ?: 0 }, { it.nombre }))

    val programas: List<String> get() = materias.mapNotNull { it.programa }.distinct().sorted()
}

data class MateriaFormUiState(
    val id: Int? = null,
    val codigo: String = "",
    val nombre: String = "",
    val creditos: String = "3",
    val color: String = COLORES_MATERIA.first(),
    val horarios: List<Horario> = emptyList(),
    val docente: Usuario? = null,
    val docentes: List<Usuario> = emptyList(),
    val programa: String? = null,
    val programas: List<String> = emptyList(),
    val semestre: String = "",
    val errorCodigo: String? = null,
    val errorNombre: String? = null,
    val errorCreditos: String? = null,
    val cargando: Boolean = false,
    val guardando: Boolean = false
) {
    val esEdicion get() = id != null
}

const val NOTA_MINIMA_APROBACION = 3.0

data class AsignarDocentesUiState(
    val materias: List<Materia> = emptyList(),
    val docentes: List<Usuario> = emptyList(),
    val programa: String? = null,
    val soloSinDocente: Boolean = false,
    val busqueda: String = "",
    val seleccionada: Materia? = null,
    val cargando: Boolean = false,
    val guardando: Boolean = false,
    val error: String? = null
) {
    val materiasFiltradas: List<Materia>
        get() = materias
            .filter { programa == null || it.programa == programa }
            .filter { !soloSinDocente || it.docenteId == null }
            .filter { busqueda.isBlank() || it.nombre.coincideCon(busqueda) || it.codigo.coincideCon(busqueda) }
            .sortedWith(compareBy({ it.programa ?: "~" }, { it.semestre ?: 0 }, { it.nombre }))

    val programas: List<String> get() = materias.mapNotNull { it.programa }.distinct().sorted()

    val sinDocente: Int get() = materias.count { it.docenteId == null }

    fun cargaDe(docente: Usuario): Int = materias.count { it.docenteId == docente.id }
}

data class MisModulosUiState(
    val modulos: List<Materia> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
) {
    val creditos: Int get() = modulos.sumOf { it.creditos }
}

val COLORES_MATERIA = listOf(
    "#1E3A8A", "#0F766E", "#B45309", "#7C3AED", "#BE123C", "#475569", "#15803D", "#C2410C"
)
