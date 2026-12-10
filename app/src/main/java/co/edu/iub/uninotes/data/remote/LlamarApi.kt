package co.edu.iub.uninotes.data.remote

import co.edu.iub.uninotes.domain.model.AppException
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

suspend fun <T> llamarApi(peticion: suspend () -> T): T {
    try {
        return peticion()
    } catch (e: HttpException) {
        throw AppException(leerDetalle(e), e.code())
    } catch (e: SocketTimeoutException) {
        throw AppException("El servidor está tardando en responder. Intenta de nuevo en unos segundos.")
    } catch (e: UnknownHostException) {
        throw AppException("No tienes conexión a internet. Revisa tus datos o el wifi.")
    } catch (e: IOException) {
        throw AppException("No se pudo conectar con el servidor. Revisa tu conexión e intenta de nuevo.")
    }
}

private fun leerDetalle(error: HttpException): String {
    val cuerpo = error.response()?.errorBody()?.string()
    return runCatching { JSONObject(cuerpo!!).getString("detail") }
        .getOrDefault("Ocurrió un error en el servidor (código ${error.code()})")
}
