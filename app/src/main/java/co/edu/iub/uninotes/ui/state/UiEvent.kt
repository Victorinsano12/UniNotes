package co.edu.iub.uninotes.ui.state

sealed interface UiEvent {
    data class Mensaje(val texto: String) : UiEvent
    data object Guardado : UiEvent
}
