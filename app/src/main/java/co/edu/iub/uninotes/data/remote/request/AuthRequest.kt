package co.edu.iub.uninotes.data.remote.request

data class LoginRequest(val cedula: String, val password: String)

data class CambioPasswordRequest(val actual: String, val nueva: String)
