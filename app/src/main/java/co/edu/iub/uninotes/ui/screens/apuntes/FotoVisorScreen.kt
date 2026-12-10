package co.edu.iub.uninotes.ui.screens.apuntes

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import co.edu.iub.uninotes.domain.model.Foto
import co.edu.iub.uninotes.ui.viewModel.apuntes.FotoVisorViewModel
import coil3.compose.AsyncImage

@Composable
fun FotoVisorRoute(
    onBack: () -> Unit,
    viewModel: FotoVisorViewModel = hiltViewModel()
) {
    val fotos by viewModel.fotos.collectAsStateWithLifecycle()
    FotoVisorScreen(fotos, viewModel.indiceInicial, onBack)
}

@Composable
fun FotoVisorScreen(fotos: List<Foto>, indiceInicial: Int, onBack: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (fotos.isEmpty()) {
            CircularProgressIndicator(Modifier.align(Alignment.Center), color = Color.White)
        } else {
            val pager = rememberPagerState(initialPage = indiceInicial.coerceIn(0, fotos.lastIndex)) { fotos.size }
            HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { pagina ->
                FotoConZoom(fotos[pagina])
            }
            Text(
                "${pager.currentPage + 1} / ${fotos.size}",
                color = Color.White,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 18.dp)
            )
        }
        IconButton(onClick = onBack, modifier = Modifier.align(Alignment.TopStart).statusBarsPadding().padding(4.dp)) {
            Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = Color.White)
        }
    }
}

@Composable
private fun FotoConZoom(foto: Foto) {
    var escala by remember { mutableFloatStateOf(1f) }
    var desplazamiento by remember { mutableStateOf(Offset.Zero) }
    AsyncImage(
        model = foto.url,
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val evento = awaitPointerEvent()
                        val dedos = evento.changes.count { it.pressed }
                        if (dedos >= 2 || escala > 1f) {
                            escala = (escala * evento.calculateZoom()).coerceIn(1f, 4f)
                            desplazamiento = if (escala == 1f) Offset.Zero else desplazamiento + evento.calculatePan()
                            evento.changes.forEach { it.consume() }
                        }
                    } while (evento.changes.any { it.pressed })
                }
            }
            .graphicsLayer(
                scaleX = escala,
                scaleY = escala,
                translationX = desplazamiento.x,
                translationY = desplazamiento.y
            )
    )
}
