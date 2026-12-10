package co.edu.iub.uninotes.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

private enum class EstadoContenido { CARGANDO, ERROR, VACIO, CONTENIDO }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContenidoCarga(
    cargando: Boolean,
    error: String?,
    estaVacio: Boolean,
    onReintentar: () -> Unit,
    tituloVacio: String,
    mensajeVacio: String,
    modifier: Modifier = Modifier,
    contenido: @Composable () -> Unit
) {
    val estado = when {
        cargando && estaVacio -> EstadoContenido.CARGANDO
        error != null && estaVacio -> EstadoContenido.ERROR
        estaVacio -> EstadoContenido.VACIO
        else -> EstadoContenido.CONTENIDO
    }
    Box(modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = estado,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "contenidoCarga"
        ) { actual ->
            when (actual) {
                EstadoContenido.CARGANDO -> CargandoBox()
                EstadoContenido.ERROR -> ErrorBox(error.orEmpty(), onReintentar)
                EstadoContenido.VACIO -> VacioBox(tituloVacio, mensajeVacio)
                EstadoContenido.CONTENIDO -> PullToRefreshBox(
                    isRefreshing = cargando,
                    onRefresh = onReintentar,
                    modifier = Modifier.fillMaxSize()
                ) { contenido() }
            }
        }
    }
}
