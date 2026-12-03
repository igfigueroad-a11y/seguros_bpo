package cl.duocuc.miregistro.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import java.io.File
import java.io.FileOutputStream


object AjustesTema {
    private const val PREFS = "ajustes"
    private const val CLAVE_OSCURO = "modo_oscuro"

    var oscuro by mutableStateOf(false)
        private set

    fun cargar(context: Context) {
        oscuro = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(CLAVE_OSCURO, false)
    }

    fun cambiar(context: Context, valor: Boolean) {
        oscuro = valor
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit {
            putBoolean(CLAVE_OSCURO, valor)
        }
    }
}


class AvatarStore(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("avatar", Context.MODE_PRIVATE)

    private fun archivo(idUsuario: Long) = File(appContext.filesDir, "avatar_$idUsuario.jpg")

    fun leerColor(idUsuario: Long): Int = prefs.getInt("color_$idUsuario", 0)

    fun guardarColor(idUsuario: Long, indice: Int) {
        prefs.edit { putInt("color_$idUsuario", indice) }
    }

    fun leerFoto(idUsuario: Long): Bitmap? {
        val f = archivo(idUsuario)
        if (!f.exists()) return null
        val opciones = BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return BitmapFactory.decodeFile(f.absolutePath, opciones)
    }

    fun quitarFoto(idUsuario: Long) {
        archivo(idUsuario).delete()
    }

    fun guardarFoto(idUsuario: Long, bitmap: Bitmap) {
        val lado = minOf(bitmap.width, bitmap.height)
        val x = (bitmap.width - lado) / 2
        val y = (bitmap.height - lado) / 2
        val cuadrado = Bitmap.createBitmap(bitmap, x, y, lado, lado)
        val final = Bitmap.createScaledBitmap(cuadrado, 400, 400, true)
        FileOutputStream(archivo(idUsuario)).use {
            final.compress(Bitmap.CompressFormat.JPEG, 90, it)
        }
    }

    fun guardarFotoDesdeUri(idUsuario: Long, uri: Uri): Boolean {
        return try {
            val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            appContext.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, limites)
            }
            if (limites.outWidth <= 0 || limites.outHeight <= 0) return false

            var muestreo = 1
            while (maxOf(limites.outWidth, limites.outHeight) / muestreo > 1200) {
                muestreo *= 2
            }

            val opciones = BitmapFactory.Options().apply {
                inSampleSize = muestreo
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val bitmapDecodificado = appContext.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opciones)
            } ?: return false

            val bitmapOrientado = rotarSegunExif(uri, bitmapDecodificado)
            guardarFoto(idUsuario, bitmapOrientado)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun rotarSegunExif(uri: Uri, bitmap: Bitmap): Bitmap {
        val grados = runCatching {
            appContext.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (
                    exif.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                ) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        }.getOrDefault(0f)

        if (grados == 0f) return bitmap

        val matriz = Matrix().apply { postRotate(grados) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matriz, true)
    }
}
