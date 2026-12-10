package co.edu.iub.uninotes.data.remote

import co.edu.iub.uninotes.data.local.SessionManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val sessionManager: SessionManager
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = sessionManager.token
        val peticion = chain.request().newBuilder().apply {
            if (token != null) header("Authorization", "Bearer $token")
        }.build()

        val respuesta = chain.proceed(peticion)
        val esLogin = peticion.url.encodedPath.endsWith("auth/login")
        if (respuesta.code == 401 && token != null && !esLogin) {
            sessionManager.cerrar()
        }
        return respuesta
    }
}
