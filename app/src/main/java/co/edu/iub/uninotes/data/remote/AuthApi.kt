package co.edu.iub.uninotes.data.remote

import co.edu.iub.uninotes.data.remote.request.CambioPasswordRequest
import co.edu.iub.uninotes.data.remote.request.LoginRequest
import co.edu.iub.uninotes.data.remote.response.LoginResponse
import co.edu.iub.uninotes.data.remote.response.UsuarioResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body datos: LoginRequest): LoginResponse

    @GET("auth/perfil")
    suspend fun perfil(): UsuarioResponse

    @PUT("auth/password")
    suspend fun cambiarPassword(@Body datos: CambioPasswordRequest): UsuarioResponse
}
