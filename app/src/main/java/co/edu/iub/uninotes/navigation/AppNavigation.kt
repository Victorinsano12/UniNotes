package co.edu.iub.uninotes.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import co.edu.iub.uninotes.ui.screens.actividades.ActividadFormRoute
import co.edu.iub.uninotes.ui.screens.actividades.ActividadesDocenteRoute
import co.edu.iub.uninotes.ui.screens.actividades.MisActividadesRoute
import co.edu.iub.uninotes.ui.screens.apuntes.ApunteDetalleRoute
import co.edu.iub.uninotes.ui.screens.apuntes.ApunteFormRoute
import co.edu.iub.uninotes.ui.screens.apuntes.ApuntesRoute
import co.edu.iub.uninotes.ui.screens.apuntes.FotoVisorRoute
import co.edu.iub.uninotes.ui.screens.auth.CambiarPasswordRoute
import co.edu.iub.uninotes.ui.screens.auth.LoginRoute
import co.edu.iub.uninotes.ui.screens.auth.PerfilRoute
import co.edu.iub.uninotes.ui.screens.calificaciones.DetalleNotasRoute
import co.edu.iub.uninotes.ui.screens.calificaciones.DocenteMateriasRoute
import co.edu.iub.uninotes.ui.screens.calificaciones.DocenteModulosRoute
import co.edu.iub.uninotes.ui.screens.calificaciones.MisEstudiantesRoute
import co.edu.iub.uninotes.ui.screens.calificaciones.MisNotasRoute
import co.edu.iub.uninotes.ui.screens.calificaciones.PlanillaRoute
import co.edu.iub.uninotes.ui.screens.horario.HorarioFormRoute
import co.edu.iub.uninotes.ui.screens.horario.HorarioRoute
import co.edu.iub.uninotes.ui.screens.inicio.InicioRoute
import co.edu.iub.uninotes.ui.screens.materias.AsignarDocentesRoute
import co.edu.iub.uninotes.ui.screens.materias.MateriaFormRoute
import co.edu.iub.uninotes.ui.screens.materias.MateriasRoute
import co.edu.iub.uninotes.ui.screens.materias.MisModulosRoute
import co.edu.iub.uninotes.ui.screens.matriculas.MatriculasRoute
import co.edu.iub.uninotes.ui.screens.proyeccion.ProyeccionDetalleRoute
import co.edu.iub.uninotes.ui.screens.proyeccion.ProyeccionRoute
import co.edu.iub.uninotes.ui.screens.usuarios.UsuarioFormRoute
import co.edu.iub.uninotes.ui.screens.usuarios.UsuariosRoute
import co.edu.iub.uninotes.ui.viewModel.SesionViewModel

@Composable
fun AppNavigation(sesionViewModel: SesionViewModel = hiltViewModel()) {
    val navController = rememberNavController()
    val sesion by sesionViewModel.sesion.collectAsStateWithLifecycle()
    val volver: () -> Unit = { navController.navigateUp() }

    val inicio = remember {
        when {
            sesion == null -> Rutas.LOGIN
            sesion!!.usuario.debeCambiarPassword -> Rutas.PRIMER_INGRESO
            else -> Rutas.INICIO
        }
    }

    LaunchedEffect(sesion) {
        if (sesion == null && navController.currentDestination?.route != Rutas.LOGIN) {
            navController.irA(Rutas.LOGIN)
        }
    }

    NavHost(
        navController = navController,
        startDestination = inicio,
        enterTransition = { slideInHorizontally(tween(300)) { it / 3 } + fadeIn(tween(300)) },
        exitTransition = { fadeOut(tween(200)) },
        popEnterTransition = { fadeIn(tween(300)) },
        popExitTransition = { slideOutHorizontally(tween(300)) { it / 3 } + fadeOut(tween(300)) }
    ) {
        composable(Rutas.LOGIN) {
            LoginRoute(onIngreso = { primerIngreso ->
                navController.irA(if (primerIngreso) Rutas.PRIMER_INGRESO else Rutas.INICIO)
            })
        }
        composable(Rutas.PRIMER_INGRESO) {
            CambiarPasswordRoute(
                obligatorio = true,
                onListo = { navController.irA(Rutas.INICIO) },
                onBack = {}
            )
        }
        composable(Rutas.CAMBIAR_PASSWORD) {
            CambiarPasswordRoute(obligatorio = false, onListo = volver, onBack = volver)
        }
        composable(Rutas.PERFIL) {
            PerfilRoute(onBack = volver, onCambiarPassword = { navController.navigate(Rutas.CAMBIAR_PASSWORD) })
        }
        composable(Rutas.INICIO) {
            InicioRoute(onNavegar = { ruta -> navController.navigate(ruta) })
        }

        composable(Rutas.USUARIOS) {
            UsuariosRoute(
                onBack = volver,
                onNuevo = { navController.navigate(Rutas.usuarioForm()) },
                onEditar = { id -> navController.navigate(Rutas.usuarioForm(id)) }
            )
        }
        composable(Rutas.USUARIO_FORM, arguments = listOf(idOpcional("id"))) {
            UsuarioFormRoute(onBack = volver)
        }

        composable(Rutas.MATERIAS) {
            MateriasRoute(
                onBack = volver,
                onNueva = { navController.navigate(Rutas.materiaForm()) },
                onEditar = { id -> navController.navigate(Rutas.materiaForm(id)) }
            )
        }
        composable(Rutas.ASIGNAR_DOCENTES) {
            AsignarDocentesRoute(onBack = volver)
        }
        composable(Rutas.MIS_MODULOS) {
            MisModulosRoute(onBack = volver, onNotas = { id -> navController.navigate(Rutas.detalleNotas(id)) })
        }
        composable(Rutas.MATERIA_FORM, arguments = listOf(idOpcional("id"))) {
            MateriaFormRoute(
                onBack = volver,
                onNuevaClase = { materiaId -> navController.navigate(Rutas.horarioForm(materiaId = materiaId)) },
                onEditarClase = { id -> navController.navigate(Rutas.horarioForm(id)) }
            )
        }

        composable(Rutas.MATRICULAS) {
            MatriculasRoute(onBack = volver)
        }

        composable(Rutas.HORARIO) {
            HorarioRoute(
                onBack = volver,
                onNueva = { navController.navigate(Rutas.horarioForm()) },
                onEditar = { id -> navController.navigate(Rutas.horarioForm(id)) }
            )
        }
        composable(Rutas.HORARIO_FORM, arguments = listOf(idOpcional("id"), idOpcional("materiaId"))) {
            HorarioFormRoute(onBack = volver)
        }

        composable(Rutas.DOCENTE_MATERIAS) {
            DocenteMateriasRoute(onBack = volver, onMateria = { id -> navController.navigate(Rutas.planilla(id)) })
        }
        composable(Rutas.DOCENTE_MODULOS) {
            DocenteModulosRoute(onBack = volver, onModulo = { id -> navController.navigate(Rutas.planilla(id)) })
        }
        composable(Rutas.MIS_ESTUDIANTES) {
            MisEstudiantesRoute(onBack = volver, onPlanilla = { id -> navController.navigate(Rutas.planilla(id)) })
        }
        composable(Rutas.PLANILLA, arguments = listOf(idObligatorio("materiaId"))) {
            PlanillaRoute(onBack = volver)
        }
        composable(Rutas.MIS_NOTAS) {
            MisNotasRoute(onBack = volver, onMateria = { id -> navController.navigate(Rutas.detalleNotas(id)) })
        }
        composable(Rutas.DETALLE_NOTAS, arguments = listOf(idObligatorio("materiaId"))) {
            DetalleNotasRoute(onBack = volver, onProyeccion = { id -> navController.navigate(Rutas.proyeccionDetalle(id)) })
        }

        composable(Rutas.PROYECCION) {
            ProyeccionRoute(onBack = volver, onMateria = { id -> navController.navigate(Rutas.proyeccionDetalle(id)) })
        }
        composable(Rutas.PROYECCION_DETALLE, arguments = listOf(idObligatorio("materiaId"))) {
            ProyeccionDetalleRoute(onBack = volver)
        }

        composable(Rutas.ACTIVIDADES_DOCENTE) {
            ActividadesDocenteRoute(
                onBack = volver,
                onNueva = { navController.navigate(Rutas.actividadForm()) },
                onEditar = { id -> navController.navigate(Rutas.actividadForm(id)) }
            )
        }
        composable(Rutas.ACTIVIDAD_FORM, arguments = listOf(idOpcional("id"))) {
            ActividadFormRoute(onBack = volver)
        }
        composable(Rutas.MIS_ACTIVIDADES) {
            MisActividadesRoute(onBack = volver)
        }

        composable(Rutas.APUNTES) {
            ApuntesRoute(
                onBack = volver,
                onNuevo = { navController.navigate(Rutas.apunteForm()) },
                onApunte = { id -> navController.navigate(Rutas.apunteDetalle(id)) }
            )
        }
        composable(Rutas.APUNTE_FORM, arguments = listOf(idOpcional("id"))) {
            ApunteFormRoute(
                onBack = volver,
                onCreado = { id ->
                    navController.navigate(Rutas.apunteDetalle(id)) {
                        popUpTo(Rutas.APUNTE_FORM) { inclusive = true }
                    }
                }
            )
        }
        composable(Rutas.APUNTE_DETALLE, arguments = listOf(idObligatorio("id"))) {
            ApunteDetalleRoute(
                onBack = volver,
                onEditar = { id -> navController.navigate(Rutas.apunteForm(id)) },
                onFoto = { apunteId, indice -> navController.navigate(Rutas.fotoVisor(apunteId, indice)) }
            )
        }
        composable(Rutas.FOTO_VISOR, arguments = listOf(idObligatorio("apunteId"), idObligatorio("indice"))) {
            FotoVisorRoute(onBack = volver)
        }
    }
}

private fun idOpcional(nombre: String) = navArgument(nombre) {
    type = NavType.IntType
    defaultValue = -1
}

private fun idObligatorio(nombre: String) = navArgument(nombre) { type = NavType.IntType }

fun NavHostController.irA(ruta: String) {
    navigate(ruta) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}
