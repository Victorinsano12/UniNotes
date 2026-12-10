package co.edu.iub.uninotes.ui.state.auth

import co.edu.iub.uninotes.domain.model.Usuario

data class LoginUiState(
    val cedula: String = "",
    val password: String = "",
    val errorCedula: String? = null,
    val errorPassword: String? = null,
    val cargando: Boolean = false,
    val primerIngreso: Boolean = false
)

data class CambiarPasswordUiState(
    val actual: String = "",
    val nueva: String = "",
    val confirmar: String = "",
    val errorActual: String? = null,
    val errorNueva: String? = null,
    val errorConfirmar: String? = null,
    val guardando: Boolean = false
) {
    val cumpleLongitud get() = nueva.length >= 8
    val tieneMayuscula get() = nueva.any { it.isUpperCase() }
    val tieneMinuscula get() = nueva.any { it.isLowerCase() }
    val tieneNumero get() = nueva.any { it.isDigit() }
    val tieneSimbolo get() = nueva.any { !it.isLetterOrDigit() && !it.isWhitespace() }
    val sinEspacios get() = nueva.isNotEmpty() && nueva.none { it.isWhitespace() }
    val esSegura get() =
        cumpleLongitud && tieneMayuscula && tieneMinuscula && tieneNumero && tieneSimbolo && sinEspacios
    val coinciden get() = nueva.isNotEmpty() && nueva == confirmar
}

data class PerfilUiState(
    val usuario: Usuario? = null,
    val cargando: Boolean = false
)
