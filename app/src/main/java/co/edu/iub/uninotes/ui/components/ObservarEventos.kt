package co.edu.iub.uninotes.ui.components

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import co.edu.iub.uninotes.ui.state.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Composable
fun ObservarEventos(
    eventos: Flow<UiEvent>,
    snackbar: SnackbarHostState,
    onGuardado: () -> Unit = {}
) {
    val alGuardar by rememberUpdatedState(onGuardado)
    LaunchedEffect(eventos) {
        eventos.collect { evento ->
            when (evento) {
                is UiEvent.Mensaje -> launch { snackbar.showSnackbar(evento.texto) }
                UiEvent.Guardado -> alGuardar()
            }
        }
    }
}
