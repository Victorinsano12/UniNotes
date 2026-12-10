package co.edu.iub.uninotes.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImagenCompresor @Inject constructor(@ApplicationContext private val context: Context) {

    fun comprimir(uri: String, ladoMaximo: Int = 1600, calidad: Int = 85): ByteArray {
        val fuente = ImageDecoder.createSource(context.contentResolver, Uri.parse(uri))
        val bitmap = ImageDecoder.decodeBitmap(fuente) { decoder, info, _ ->
            val ancho = info.size.width
            val alto = info.size.height
            val escala = ladoMaximo.toFloat() / maxOf(ancho, alto)
            if (escala < 1f) {
                decoder.setTargetSize((ancho * escala).toInt(), (alto * escala).toInt())
            }
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
        return ByteArrayOutputStream().use { salida ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, calidad, salida)
            salida.toByteArray()
        }
    }
}
