package co.edu.iub.uninotes.ui.viewModel

import androidx.lifecycle.ViewModel
import co.edu.iub.uninotes.domain.model.Sesion
import co.edu.iub.uninotes.domain.usecase.auth.ObtenerSesionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class SesionViewModel @Inject constructor(
    obtenerSesion: ObtenerSesionUseCase
) : ViewModel() {
    val sesion: StateFlow<Sesion?> = obtenerSesion()
}
