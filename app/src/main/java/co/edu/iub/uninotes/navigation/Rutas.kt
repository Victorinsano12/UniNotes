package co.edu.iub.uninotes.navigation

object Rutas {
    const val LOGIN = "login"
    const val PRIMER_INGRESO = "primer_ingreso"
    const val CAMBIAR_PASSWORD = "cambiar_password"
    const val PERFIL = "perfil"
    const val INICIO = "inicio"

    const val USUARIOS = "usuarios"
    const val USUARIO_FORM = "usuario_form?id={id}"
    fun usuarioForm(id: Int? = null) = "usuario_form?id=${id ?: -1}"

    const val MATERIAS = "materias"
    const val MATERIA_FORM = "materia_form?id={id}"
    fun materiaForm(id: Int? = null) = "materia_form?id=${id ?: -1}"
    const val ASIGNAR_DOCENTES = "asignar_docentes"
    const val MIS_MODULOS = "mis_modulos"

    const val MATRICULAS = "matriculas"

    const val HORARIO = "horario"
    const val HORARIO_FORM = "horario_form?id={id}&materiaId={materiaId}"
    fun horarioForm(id: Int? = null, materiaId: Int? = null) = "horario_form?id=${id ?: -1}&materiaId=${materiaId ?: -1}"

    const val DOCENTE_MATERIAS = "docente_materias"
    const val DOCENTE_MODULOS = "docente_modulos"
    const val MIS_ESTUDIANTES = "mis_estudiantes"
    const val PLANILLA = "planilla/{materiaId}"
    fun planilla(materiaId: Int) = "planilla/$materiaId"
    const val MIS_NOTAS = "mis_notas"
    const val DETALLE_NOTAS = "detalle_notas/{materiaId}"
    fun detalleNotas(materiaId: Int) = "detalle_notas/$materiaId"

    const val PROYECCION = "proyeccion"
    const val PROYECCION_DETALLE = "proyeccion/{materiaId}"
    fun proyeccionDetalle(materiaId: Int) = "proyeccion/$materiaId"

    const val ACTIVIDADES_DOCENTE = "actividades_docente"
    const val ACTIVIDAD_FORM = "actividad_form?id={id}"
    fun actividadForm(id: Int? = null) = "actividad_form?id=${id ?: -1}"
    const val MIS_ACTIVIDADES = "mis_actividades"

    const val APUNTES = "apuntes"
    const val APUNTE_FORM = "apunte_form?id={id}"
    fun apunteForm(id: Int? = null) = "apunte_form?id=${id ?: -1}"
    const val APUNTE_DETALLE = "apunte/{id}"
    fun apunteDetalle(id: Int) = "apunte/$id"
    const val FOTO_VISOR = "fotos/{apunteId}/{indice}"
    fun fotoVisor(apunteId: Int, indice: Int) = "fotos/$apunteId/$indice"
}
