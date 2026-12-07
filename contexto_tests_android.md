## gradle/libs.versions.toml
```toml
[versions]
agp = "9.4.1"
coreKtx = "1.19.1"
junit = "4.13.2"
junitVersion = "1.3.0"
espressoCore = "3.7.0"
lifecycleRuntimeKtx = "2.11.0"
activityCompose = "1.13.0"
kotlin = "2.2.10"
composeBom = "2026.02.01"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVersion" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espressoCore" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntimeKtx" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
androidx-compose-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }


```

## app/build.gradle.kts
```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "cl.duocuc.miregistro"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "cl.duocuc.miregistro"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    //Librerias para el ciclo de vida del viewmodel

    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.1")
    implementation("io.coil-kt.coil3:coil-compose:3.4.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.4.0")
}
```

## app/src/main/java/cl/duocuc/miregistro/MainActivity.kt
```kotlin
package cl.duocuc.miregistro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import cl.duocuc.miregistro.data.AjustesTema
import cl.duocuc.miregistro.ui.navigation.AppNavigation
import cl.duocuc.miregistro.ui.theme.MiRegistroTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        AjustesTema.cargar(this)
        setContent {
            MiRegistroTheme(
                darkTheme = AjustesTema.oscuro,
                dynamicColor = false
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        AppNavigation(modifier = Modifier.padding(innerPadding))
                    }
                }
            }
        }
    }
}
```

## app/src/main/java/cl/duocuc/miregistro/data/AjustesApp.kt
```kotlin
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

```

## app/src/main/java/cl/duocuc/miregistro/data/AuthRepository.kt
```kotlin
package cl.duocuc.miregistro.data

import cl.duocuc.miregistro.data.remote.*
import cl.duocuc.miregistro.model.Usuario
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

class AuthRepository(
    private val api: AuthApi = RetrofitClient.authApi
) {
    suspend fun login(correo: String, contrasena: String): Pair<String, Usuario> {
        val resp = llamarApi { api.login(LoginRequest(correo.trim(), contrasena)) }
        val usuario = resp.usuario.aUsuario()
        SesionUsuario.usuarioActual = usuario
        SesionUsuario.token = resp.token
        return resp.token to usuario
    }

    suspend fun obtenerPerfilActual(token: String): Usuario {
        val usuario = llamarApi { api.me(RetrofitClient.bearer(token)) }.aUsuario()
        SesionUsuario.usuarioActual = usuario
        return usuario
    }

    suspend fun obtenerUsuarioPorId(token: String, id: Long): Usuario {
        return llamarApi { api.usuarioPorId(RetrofitClient.bearer(token), id) }.aUsuario()
    }

    suspend fun registrar(
        nombre: String,
        rut: String,
        correo: String,
        contrasena: String,
        resp1: String,
        resp2: String,
        resp3: String
    ): Usuario {
        val req = RegistroRequest(nombre, rut, correo, contrasena, resp1, resp2, resp3)
        return llamarApi { api.registrar(req) }.aUsuario()
    }

    suspend fun crearUsuarioInterno(
        token: String,
        nombre: String,
        apellido: String,
        rut: String,
        rol: String,
        correoPersonal: String
    ): UsuarioInternoResponse {
        val req = CrearUsuarioInternoRequest(
            nombre = nombre.trim(),
            apellido = apellido.trim(),
            rut = rut.trim(),
            rol = rol.trim().uppercase(),
            correoPersonal = correoPersonal.trim().lowercase()
        )
        return llamarApi { api.crearUsuarioInterno(RetrofitClient.bearer(token), req) }
    }

    suspend fun listarUsuariosPorRol(token: String, rol: String): List<Usuario> {
        return llamarApi {
            api.listarUsuariosPorRol(RetrofitClient.bearer(token), rol.uppercase())
        }.map { it.aUsuario() }
    }

    suspend fun validarRespuestas(
        correo: String,
        resp1: String,
        resp2: String,
        resp3: String
    ): String {
        val req = ValidarRespuestasRequest(correo.trim(), resp1.trim(), resp2.trim(), resp3.trim())
        return llamarApi { api.validarRespuestas(req) }.resetToken
    }

    suspend fun nuevaContrasena(resetToken: String, nuevaClave: String): String {
        return llamarApi { api.nuevaContrasena(NuevaContrasenaRequest(resetToken, nuevaClave)) }.mensaje
    }

    suspend fun cambiarContrasena(token: String, actual: String, nueva: String): String {
        return llamarApi {
            api.cambiarContrasena(
                RetrofitClient.bearer(token),
                CambiarContrasenaRequest(actual, nueva)
            )
        }.mensaje
    }
}

internal suspend fun <T> llamarApi(peticion: suspend () -> T): T = try {
    peticion()
} catch (e: HttpException) {
    val cuerpo = e.response()?.errorBody()?.string()
    val mensaje = try {
        val json = JSONObject(cuerpo ?: "")
        json.optString("mensaje").ifBlank { json.optString("error") }
    } catch (_: Exception) {
        ""
    }
    throw Exception(mensaje.ifBlank { "Error del servidor (${e.code()})" })
} catch (_: IOException) {
    throw Exception("No se pudo conectar con el servidor. Verifica que los microservicios estén encendidos.")
}

```

## app/src/main/java/cl/duocuc/miregistro/data/LiquidadorRepository.kt
```kotlin
package cl.duocuc.miregistro.data.repository

import cl.duocuc.miregistro.data.llamarApi
import cl.duocuc.miregistro.data.remote.CambiarEstadoRequest
import cl.duocuc.miregistro.data.remote.CrearSiniestroAseguradoRequest
import cl.duocuc.miregistro.data.remote.CrearSiniestroRequest
import cl.duocuc.miregistro.data.remote.LiquidadorApi
import cl.duocuc.miregistro.data.remote.RetrofitClient
import cl.duocuc.miregistro.data.remote.SolicitarDocumentoRequest
import cl.duocuc.miregistro.data.remote.aDetalleSiniestro
import cl.duocuc.miregistro.data.remote.aEstadoBackend
import cl.duocuc.miregistro.data.remote.aSiniestroResumen
import cl.duocuc.miregistro.model.DetalleSiniestro
import cl.duocuc.miregistro.model.SiniestroResumen

class LiquidadorRepository(
    private val api: LiquidadorApi = RetrofitClient.liquidadorApi
) {
    suspend fun listarSiniestros(token: String, estado: String? = null): List<SiniestroResumen> =
        llamarApi { api.listar(RetrofitClient.bearer(token), estado) }
            .map { it.aSiniestroResumen() }

    suspend fun detalleSiniestro(token: String, numero: String): DetalleSiniestro =
        llamarApi { api.detalle(RetrofitClient.bearer(token), numero.trim().uppercase()) }
            .aDetalleSiniestro()

    suspend fun crearSiniestro(
        token: String,
        idAsegurado: Long,
        tipo: String,
        descripcion: String?,
        fechaSiniestro: String? = null
    ): DetalleSiniestro =
        llamarApi {
            api.crear(
                RetrofitClient.bearer(token),
                if (fechaSiniestro.isNullOrBlank()) {
                    CrearSiniestroRequest(idAsegurado, tipo, descripcion)
                } else {
                    CrearSiniestroRequest(idAsegurado, tipo, descripcion, fechaSiniestro)
                }
            )
        }.aDetalleSiniestro()

    suspend fun crearSiniestroAsegurado(
        token: String,
        tipo: String,
        descripcion: String,
        fechaSiniestro: String? = null
    ): DetalleSiniestro =
        llamarApi {
            api.crearAsegurado(
                RetrofitClient.bearer(token),
                if (fechaSiniestro.isNullOrBlank()) {
                    CrearSiniestroAseguradoRequest(tipo, descripcion)
                } else {
                    CrearSiniestroAseguradoRequest(tipo, descripcion, fechaSiniestro)
                }
            )
        }.aDetalleSiniestro()

    suspend fun listarSiniestrosAsegurado(token: String): List<SiniestroResumen> =
        llamarApi { api.listarAsegurado(RetrofitClient.bearer(token)) }
            .map { it.aSiniestroResumen() }

    suspend fun detalleSiniestroAsegurado(token: String, numero: String): DetalleSiniestro =
        llamarApi { api.detalleAsegurado(RetrofitClient.bearer(token), numero.trim().uppercase()) }
            .aDetalleSiniestro()

    suspend fun cambiarEstado(token: String, numero: String, estado: String): DetalleSiniestro =
        llamarApi {
            api.cambiarEstado(
                RetrofitClient.bearer(token),
                numero,
                CambiarEstadoRequest(aEstadoBackend(estado))
            )
        }.aDetalleSiniestro()

    suspend fun solicitarDocumento(
        token: String,
        numero: String,
        nombre: String,
        mensaje: String? = null
    ) {
        llamarApi {
            api.solicitarDocumento(
                RetrofitClient.bearer(token),
                numero,
                SolicitarDocumentoRequest(nombre, mensaje)
            )
        }
    }

    suspend fun marcarDocumentoRecibido(
        token: String,
        numero: String,
        idDocumento: Long
    ): DetalleSiniestro =
        llamarApi {
            api.marcarRecibido(
                RetrofitClient.bearer(token),
                numero,
                idDocumento
            )
        }.aDetalleSiniestro()
}

```

## app/src/main/java/cl/duocuc/miregistro/data/SesionPreferencias.kt
```kotlin
package cl.duocuc.miregistro.data

import android.content.Context
import androidx.core.content.edit
import cl.duocuc.miregistro.model.Usuario

class SesionPreferencias(context: Context) {

    private val prefs = context.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    companion object {
        private const val CLAVE_ID_USUARIO = "id_usuario"
        private const val CLAVE_ID_ROL = "id_rol"
        private const val CLAVE_TOKEN = "jwt_token"
        private const val CLAVE_NOMBRE = "usuario_nombre"
        private const val CLAVE_RUT = "usuario_rut"
        private const val CLAVE_CORREO = "usuario_correo"
        private const val CLAVE_ROL_NOMBRE = "usuario_rol_nombre"
        private const val CLAVE_ESTADO = "usuario_estado"
        private const val SIN_SESION = -1L
    }

    fun guardar(idUsuario: Long, idRol: Long, token: String = "") {
        prefs.edit {
            putLong(CLAVE_ID_USUARIO, idUsuario)
            putLong(CLAVE_ID_ROL, idRol)
            putString(CLAVE_TOKEN, token)
        }
    }

    fun guardarUsuario(usuario: Usuario, token: String = leerToken()) {
        prefs.edit {
            putLong(CLAVE_ID_USUARIO, usuario.id)
            putLong(CLAVE_ID_ROL, usuario.rolId)
            if (token.isNotBlank()) putString(CLAVE_TOKEN, token)
            putString(CLAVE_NOMBRE, usuario.nombre)
            putString(CLAVE_RUT, usuario.rut)
            putString(CLAVE_CORREO, usuario.correo)
            putString(CLAVE_ROL_NOMBRE, usuario.rolNombre)
            putString(CLAVE_ESTADO, usuario.estado)
        }
    }

    fun leerUsuario(): Usuario? {
        val id = leer()
        if (id == SIN_SESION) return null
        val nombre = prefs.getString(CLAVE_NOMBRE, "") ?: ""
        val correo = prefs.getString(CLAVE_CORREO, "") ?: ""
        val rolNombre = prefs.getString(CLAVE_ROL_NOMBRE, "") ?: ""
        if (nombre.isBlank() && correo.isBlank()) return null
        return Usuario(
            id = id,
            nombre = nombre,
            rut = prefs.getString(CLAVE_RUT, "") ?: "",
            correo = correo,
            rolId = leerRol(),
            rolNombre = rolNombre,
            estado = prefs.getString(CLAVE_ESTADO, "ACTIVO") ?: "ACTIVO"
        )
    }

    fun leer(): Long = prefs.getLong(CLAVE_ID_USUARIO, SIN_SESION)

    fun leerRol(): Long = prefs.getLong(CLAVE_ID_ROL, SIN_SESION)

    fun leerToken(): String = prefs.getString(CLAVE_TOKEN, "") ?: ""

    fun haySesion(): Boolean = leer() != SIN_SESION && leerToken().isNotBlank()

    fun borrar() {
        prefs.edit {
            remove(CLAVE_ID_USUARIO)
            remove(CLAVE_ID_ROL)
            remove(CLAVE_TOKEN)
            remove(CLAVE_NOMBRE)
            remove(CLAVE_RUT)
            remove(CLAVE_CORREO)
            remove(CLAVE_ROL_NOMBRE)
            remove(CLAVE_ESTADO)
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/data/SesionUsuario.kt
```kotlin
package cl.duocuc.miregistro.data

import cl.duocuc.miregistro.model.Usuario

object SesionUsuario {
    var usuarioActual: Usuario? = null
    var token: String = ""

    fun limpiarSesion() {
        usuarioActual = null
        token = ""
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/data/UsuarioDbHelper.kt
```kotlin
package cl.duocuc.miregistro.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.graphics.Bitmap
import android.net.Uri
import cl.duocuc.miregistro.model.AlertaDocumento
import cl.duocuc.miregistro.model.DetalleSiniestro
import cl.duocuc.miregistro.model.Documento
import cl.duocuc.miregistro.model.EvidenciaArchivo
import cl.duocuc.miregistro.model.FiltroSiniestro
import cl.duocuc.miregistro.model.ResumenAsegurado
import cl.duocuc.miregistro.model.ResumenPanel
import cl.duocuc.miregistro.model.Siniestro
import cl.duocuc.miregistro.model.SiniestroAsegurado
import cl.duocuc.miregistro.model.SiniestroResumen
import cl.duocuc.miregistro.model.Usuario
import cl.duocuc.miregistro.ui.components.BANCO_PREGUNTAS_SEGURIDAD
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

data class SiniestroAdmin(
    val numero: String,
    val tipo: String,
    val descripcion: String,
    val fecha: String,
    val estado: String,
    val placa: String,
    val prioridad: String,
    val aseguradoNombre: String,
    val liquidadorId: Long?,
    val liquidadorNombre: String?
)

data class SolicitudRegistro(
    val idUsuario: Long,
    val nombre: String,
    val rut: String,
    val correo: String,
    val cantidadSiniestros: Int
)

data class SolicitudCambioEstado(
    val numeroSiniestro: String,
    val tipoSiniestro: String,
    val aseguradoNombre: String,
    val liquidadorNombre: String,
    val estadoActual: String,
    val estadoSolicitado: String
)

class UsuarioDbHelper(context: Context) :
    SQLiteOpenHelper(context, NOMBRE_BD, null, VERSION_BD) {

    private val appContext = context.applicationContext

    companion object {
        private const val NOMBRE_BD = "seguimiento_siniestros.db"
        private const val VERSION_BD = 13

        val ORDEN_ESTADOS = listOf(
            "Recibido",
            "En evaluación",
            "En liquidación",
            "Cerrado"
        )

        fun estadosPermitidosDesde(estadoActual: String): List<String> {
            val indice = ORDEN_ESTADOS.indexOfFirst { it.equals(estadoActual, ignoreCase = true) }
            return if (indice == -1) ORDEN_ESTADOS else ORDEN_ESTADOS.drop(indice)
        }

        private const val TABLA_ROLES = "roles"
        private const val ROL_ID = "id_rol"
        private const val ROL_NOMBRE = "nombre_rol"

        private const val TABLA_USUARIOS = "usuarios"
        private const val USU_ID = "id_usuario"
        private const val USU_NOMBRE = "nombre"
        private const val USU_RUT = "rut"
        private const val USU_CORREO = "correo"
        private const val USU_CLAVE = "clave_hash"
        private const val USU_ACTIVO = "activo"
        private const val USU_ESTADO_VERIFICACION = "estado_verificacion"
        private const val USU_ROL = "id_rol"

        private const val USU_PREG1 = "pregunta1"
        private const val USU_RESP1 = "respuesta1"
        private const val USU_PREG2 = "pregunta2"
        private const val USU_RESP2 = "respuesta2"
        private const val USU_PREG3 = "pregunta3"
        private const val USU_RESP3 = "respuesta3"

        private const val TABLA_SINIESTROS = "siniestros"
        private const val SIN_ID = "id_siniestro"
        private const val SIN_NUMERO = "numero"
        private const val SIN_TIPO = "tipo"
        private const val SIN_DESCRIPCION = "descripcion"
        private const val SIN_FECHA = "fecha"
        private const val SIN_ESTADO = "estado"
        private const val SIN_ESTADO_SOLICITADO = "estado_solicitado"
        private const val SIN_PLACA = "placa"
        private const val SIN_PRIORIDAD = "prioridad"
        private const val SIN_DOCS_PENDIENTES = "docs_pendientes"
        private const val SIN_COMENTARIO = "comentario"
        private const val SIN_ASEGURADO = "id_asegurado"
        private const val SIN_LIQUIDADOR = "id_liquidador"

        private const val TABLA_DOCUMENTOS = "documentos"
        private const val DOC_ID = "id_documento"
        private const val DOC_SINIESTRO = "numero_siniestro"
        private const val DOC_NOMBRE = "nombre"
        private const val DOC_RECIBIDO = "recibido"

        private const val TABLA_EVIDENCIA = "evidencia"
        private const val EVI_ID = "id_evidencia"
        private const val EVI_SINIESTRO = "numero_siniestro"
        private const val EVI_NOMBRE = "nombre_archivo"
        private const val EVI_ES_IMAGEN = "es_imagen"
        private const val EVI_URL = "url_archivo"
        private const val EVI_FECHA = "fecha_subida"

        private const val CLAVE_DEMO = "Clave123"

        private const val SQL_CREAR_ROLES =
            "CREATE TABLE $TABLA_ROLES (" +
                    "$ROL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$ROL_NOMBRE TEXT NOT NULL UNIQUE)"

        private const val SQL_CREAR_USUARIOS =
            "CREATE TABLE $TABLA_USUARIOS (" +
                    "$USU_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$USU_NOMBRE TEXT NOT NULL, " +
                    "$USU_RUT TEXT NOT NULL UNIQUE, " +
                    "$USU_CORREO TEXT NOT NULL UNIQUE, " +
                    "$USU_CLAVE TEXT NOT NULL, " +
                    "$USU_ACTIVO INTEGER NOT NULL DEFAULT 1, " +
                    "$USU_ESTADO_VERIFICACION TEXT NOT NULL DEFAULT 'APROBADO', " +
                    "$USU_ROL INTEGER NOT NULL REFERENCES $TABLA_ROLES($ROL_ID), " +
                    "$USU_PREG1 TEXT, " +
                    "$USU_RESP1 TEXT, " +
                    "$USU_PREG2 TEXT, " +
                    "$USU_RESP2 TEXT, " +
                    "$USU_PREG3 TEXT, " +
                    "$USU_RESP3 TEXT)"

        private const val SQL_CREAR_SINIESTROS =
            "CREATE TABLE $TABLA_SINIESTROS (" +
                    "$SIN_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$SIN_NUMERO TEXT NOT NULL UNIQUE, " +
                    "$SIN_TIPO TEXT NOT NULL, " +
                    "$SIN_DESCRIPCION TEXT, " +
                    "$SIN_FECHA TEXT NOT NULL, " +
                    "$SIN_ESTADO TEXT NOT NULL, " +
                    "$SIN_ESTADO_SOLICITADO TEXT, " +
                    "$SIN_PLACA TEXT, " +
                    "$SIN_PRIORIDAD TEXT NOT NULL DEFAULT 'Media', " +
                    "$SIN_DOCS_PENDIENTES INTEGER NOT NULL DEFAULT 0, " +
                    "$SIN_COMENTARIO TEXT NOT NULL DEFAULT '', " +
                    "$SIN_ASEGURADO INTEGER NOT NULL REFERENCES $TABLA_USUARIOS($USU_ID), " +
                    "$SIN_LIQUIDADOR INTEGER REFERENCES $TABLA_USUARIOS($USU_ID))"

        private const val SQL_CREAR_DOCUMENTOS =
            "CREATE TABLE $TABLA_DOCUMENTOS (" +
                    "$DOC_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$DOC_SINIESTRO TEXT NOT NULL REFERENCES $TABLA_SINIESTROS($SIN_NUMERO), " +
                    "$DOC_NOMBRE TEXT NOT NULL, " +
                    "$DOC_RECIBIDO INTEGER NOT NULL DEFAULT 0)"

        private const val SQL_CREAR_EVIDENCIA =
            "CREATE TABLE $TABLA_EVIDENCIA (" +
                    "$EVI_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$EVI_SINIESTRO TEXT NOT NULL REFERENCES $TABLA_SINIESTROS($SIN_NUMERO), " +
                    "$EVI_NOMBRE TEXT NOT NULL, " +
                    "$EVI_ES_IMAGEN INTEGER NOT NULL, " +
                    "$EVI_URL TEXT NOT NULL, " +
                    "$EVI_FECHA DATETIME DEFAULT CURRENT_TIMESTAMP)"

        private const val SQL_PRECARGAR_ROLES =
            "INSERT INTO $TABLA_ROLES ($ROL_ID, $ROL_NOMBRE) VALUES " +
                    "(1, 'ASEGURADO'), (2, 'LIQUIDADOR'), (3, 'ANALISTA')"

        private const val SQL_SELECT_USUARIOS =
            "SELECT u.*, r.$ROL_NOMBRE AS $ROL_NOMBRE " +
                    "FROM $TABLA_USUARIOS u " +
                    "INNER JOIN $TABLA_ROLES r ON u.$USU_ROL = r.$ROL_ID"

        fun hashearClave(clave: String): String =
            MessageDigest.getInstance("SHA-256")
                .digest(clave.toByteArray())
                .joinToString("") { "%02x".format(it) }
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(SQL_CREAR_ROLES)
        db.execSQL(SQL_CREAR_USUARIOS)
        db.execSQL(SQL_PRECARGAR_ROLES)
        precargarUsuarios(db)
        db.execSQL(SQL_CREAR_SINIESTROS)
        precargarSiniestros(db)
        db.execSQL(SQL_CREAR_DOCUMENTOS)
        precargarDocumentos(db)
        db.execSQL(SQL_CREAR_EVIDENCIA)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        obtenerCarpetaEvidencias().listFiles()?.forEach { it.delete() }
        db.execSQL("DROP TABLE IF EXISTS $TABLA_EVIDENCIA")
        db.execSQL("DROP TABLE IF EXISTS $TABLA_DOCUMENTOS")
        db.execSQL("DROP TABLE IF EXISTS $TABLA_SINIESTROS")
        db.execSQL("DROP TABLE IF EXISTS $TABLA_USUARIOS")
        db.execSQL("DROP TABLE IF EXISTS $TABLA_ROLES")
        onCreate(db)
    }

    private fun precargarUsuarios(db: SQLiteDatabase) {
        val p1 = BANCO_PREGUNTAS_SEGURIDAD[0]
        val p2 = BANCO_PREGUNTAS_SEGURIDAD[1]
        val p3 = BANCO_PREGUNTAS_SEGURIDAD[2]

        val ejemplos = listOf(
            arrayOf("Camila Rojas Fuentes", "15842371-5", "camila.rojas@correo.ejemplo", 1L, "Cachupin", "Santiago", "Titanic"),
            arrayOf("Jorge Pizarro Contreras", "9418552-1", "jorge.pizarro@correo.ejemplo", 1L, "Bobby", "Valparaiso", "Avatar"),
            arrayOf("Valentina Soto Muñoz", "19205884-8", "vale.soto@correo.ejemplo", 1L, "Luna", "Concepcion", "Inception"),
            arrayOf("Paulina Fernández Ruiz", "11111111-1", "paulina.fernandez@andes-bpo.ejemplo", 2L, "Max", "Temuco", "Matrix"),
            arrayOf("Matías Gallardo Silva", "12222222-2", "matias.gallardo@andes-bpo.ejemplo", 2L, "Rocky", "La Serena", "Gladiador"),
            arrayOf("Natalia Reyes Campos", "13333333-3", "natalia.reyes@andes-bpo.ejemplo", 3L, "Kira", "Antofagasta", "Interstellar")
        )
        val hash = hashearClave(CLAVE_DEMO)
        ejemplos.forEach { e ->
            val valores = ContentValues().apply {
                put(USU_NOMBRE, e[0] as String)
                put(USU_RUT, e[1] as String)
                put(USU_CORREO, e[2] as String)
                put(USU_CLAVE, hash)
                put(USU_ACTIVO, 1)
                put(USU_ESTADO_VERIFICACION, "APROBADO")
                put(USU_ROL, e[3] as Long)
                put(USU_PREG1, p1)
                put(USU_RESP1, e[4] as String)
                put(USU_PREG2, p2)
                put(USU_RESP2, e[5] as String)
                put(USU_PREG3, p3)
                put(USU_RESP3, e[6] as String)
            }
            db.insert(TABLA_USUARIOS, null, valores)
        }
    }

    private fun precargarSiniestros(db: SQLiteDatabase) {
        val ejemplos = listOf(
            arrayOf<Any?>("SIN-26-008942", "Daño vehicular", "Choque trasero", "2026-10-23", "En evaluación", "ABC123", "Media", 1, 1L, 4L),
            arrayOf<Any?>("SIN-26-006871", "Robo total", "Robo del vehículo", "2026-10-22", "Recibido", "DEF456", "Alta", 0, 2L, 4L),
            arrayOf<Any?>("SIN-26-006810", "Daño a propiedad", "Daño a portón", "2026-10-22", "En liquidación", "GHI789", "Baja", 0, 3L, 4L),
            arrayOf<Any?>("SIN-26-004567", "Daño vehicular", "Granizo en techo", "2026-10-05", "Cerrado", "JKL012", "Baja", 0, 1L, 4L),
            arrayOf<Any?>("SIN-26-001234", "Robo parcial", "Robo de accesorios", "2026-10-12", "En evaluación", "MNO345", "Media", 2, 2L, 5L),
            arrayOf<Any?>("SIN-26-009105", "Daño vehicular", "Impacto lateral", "2026-11-15", "Recibido", "PQR987", "Alta", 0, 1L, null),
            arrayOf<Any?>("SIN-26-009210", "Robo parcial", "Robo de espejos", "2026-11-16", "Recibido", "XYZ555", "Media", 0, 3L, null)
        )
        ejemplos.forEach { e ->
            val v = ContentValues().apply {
                put(SIN_NUMERO, e[0] as String)
                put(SIN_TIPO, e[1] as String)
                put(SIN_DESCRIPCION, e[2] as String)
                put(SIN_FECHA, e[3] as String)
                put(SIN_ESTADO, e[4] as String)
                putNull(SIN_ESTADO_SOLICITADO)
                put(SIN_PLACA, e[5] as String)
                put(SIN_PRIORIDAD, e[6] as String)
                put(SIN_DOCS_PENDIENTES, e[7] as Int)
                put(SIN_ASEGURADO, e[8] as Long)
                val idLiquidador = e[9] as Long?
                if (idLiquidador != null) put(SIN_LIQUIDADOR, idLiquidador) else putNull(SIN_LIQUIDADOR)
            }
            db.insert(TABLA_SINIESTROS, null, v)
        }
    }

    private fun precargarDocumentos(db: SQLiteDatabase) {
        val docs = listOf(
            Triple("SIN-26-008942", "Reporte inicial", 1),
            Triple("SIN-26-008942", "Fotos del daño", 1),
            Triple("SIN-26-008942", "Presupuesto de reparación", 0),
            Triple("SIN-26-006871", "Reporte inicial", 1),
            Triple("SIN-26-006810", "Reporte inicial", 1)
        )
        docs.forEach { (numero, nombre, recibido) ->
            val v = ContentValues().apply {
                put(DOC_SINIESTRO, numero)
                put(DOC_NOMBRE, nombre)
                put(DOC_RECIBIDO, recibido)
            }
            db.insert(TABLA_DOCUMENTOS, null, v)
        }
    }

    private fun obtenerCarpetaEvidencias(): File {
        val carpeta = File(appContext.filesDir, "evidencias")
        if (!carpeta.exists()) {
            carpeta.mkdirs()
        }
        return carpeta
    }

    private fun crearArchivoDestino(numeroSiniestro: String, nombreOriginal: String): File {
        val nombreSeguro = nombreOriginal.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return File(
            obtenerCarpetaEvidencias(),
            "${numeroSiniestro}_${System.currentTimeMillis()}_$nombreSeguro"
        )
    }

    private fun registrarUrlEvidencia(
        numeroSiniestro: String,
        nombre: String,
        esImagen: Boolean,
        archivoDestino: File
    ): String? {
        val urlArchivo = Uri.fromFile(archivoDestino).toString()
        val valores = ContentValues().apply {
            put(EVI_SINIESTRO, numeroSiniestro)
            put(EVI_NOMBRE, nombre)
            put(EVI_ES_IMAGEN, if (esImagen) 1 else 0)
            put(EVI_URL, urlArchivo)
        }
        return if (writableDatabase.insert(TABLA_EVIDENCIA, null, valores) != -1L) {
            urlArchivo
        } else {
            archivoDestino.delete()
            null
        }
    }

    fun guardarEvidenciaDesdeUri(
        numeroSiniestro: String,
        nombre: String,
        esImagen: Boolean,
        uriOrigen: Uri
    ): String? {
        return try {
            val archivoDestino = crearArchivoDestino(numeroSiniestro, nombre)
            appContext.contentResolver.openInputStream(uriOrigen)?.use { input ->
                FileOutputStream(archivoDestino).use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            registrarUrlEvidencia(numeroSiniestro, nombre, esImagen, archivoDestino)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun guardarEvidenciaDesdeBitmap(
        numeroSiniestro: String,
        nombre: String,
        bitmap: Bitmap
    ): String? {
        return try {
            val archivoDestino = crearArchivoDestino(numeroSiniestro, nombre)
            FileOutputStream(archivoDestino).use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output)
            }
            registrarUrlEvidencia(numeroSiniestro, nombre, esImagen = true, archivoDestino = archivoDestino)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun obtenerEvidencias(numeroSiniestro: String): List<EvidenciaArchivo> {
        val lista = mutableListOf<EvidenciaArchivo>()
        readableDatabase.rawQuery(
            "SELECT $EVI_NOMBRE, $EVI_ES_IMAGEN, $EVI_URL FROM $TABLA_EVIDENCIA WHERE $EVI_SINIESTRO = ?",
            arrayOf(numeroSiniestro)
        ).use { cursor ->
            while (cursor.moveToNext()) {
                lista.add(
                    EvidenciaArchivo(
                        nombre = cursor.getString(0),
                        esImagen = cursor.getInt(1) == 1,
                        urlArchivo = cursor.getString(2)
                    )
                )
            }
        }
        return lista
    }

    fun verificarEstadoRegistro(correo: String): String? {
        readableDatabase.rawQuery(
            "SELECT $USU_ESTADO_VERIFICACION FROM $TABLA_USUARIOS WHERE LOWER($USU_CORREO) = LOWER(?)",
            arrayOf(correo.trim())
        ).use { c ->
            if (c.moveToFirst()) {
                return when (c.getString(0)) {
                    "PENDIENTE" -> "Tu cuenta está pendiente de aprobación por un analista."
                    "RECHAZADO" -> "Tu solicitud de registro fue desaprobada."
                    else -> null
                }
            }
        }
        return null
    }

    fun validarLogin(correo: String, clave: String): Usuario? =
        consultarUsuarios(
            "$SQL_SELECT_USUARIOS WHERE u.$USU_CORREO = ? AND u.$USU_CLAVE = ? AND u.$USU_ACTIVO = 1",
            arrayOf(correo.trim().lowercase(), hashearClave(clave))
        ).firstOrNull()

    fun esAnalista(idUsuario: Long): Boolean =
        readableDatabase.rawQuery(
            "SELECT 1 FROM $TABLA_USUARIOS u " +
                    "INNER JOIN $TABLA_ROLES r ON u.$USU_ROL = r.$ROL_ID " +
                    "WHERE u.$USU_ID = ? AND u.$USU_ACTIVO = 1 AND r.$ROL_NOMBRE = 'ANALISTA'",
            arrayOf(idUsuario.toString())
        ).use { it.moveToFirst() }

    fun buscarPorId(id: Long): Usuario? =
        consultarUsuarios("$SQL_SELECT_USUARIOS WHERE u.$USU_ID = ?", arrayOf(id.toString()))
            .firstOrNull()

    fun listarLiquidadores(): List<Usuario> =
        consultarUsuarios(
            "$SQL_SELECT_USUARIOS WHERE u.$USU_ROL = 2 AND u.$USU_ACTIVO = 1 ORDER BY u.$USU_NOMBRE ASC",
            null
        )

    private fun consultarUsuarios(sql: String, args: Array<String>?): List<Usuario> {
        val lista = mutableListOf<Usuario>()
        readableDatabase.rawQuery(sql, args).use { cursor ->
            while (cursor.moveToNext()) {
                lista.add(leerUsuario(cursor))
            }
        }
        return lista
    }

    private fun leerUsuario(cursor: Cursor) = Usuario(
        id = cursor.getLong(cursor.getColumnIndexOrThrow(USU_ID)),
        nombre = cursor.getString(cursor.getColumnIndexOrThrow(USU_NOMBRE)),
        rut = cursor.getString(cursor.getColumnIndexOrThrow(USU_RUT)),
        correo = cursor.getString(cursor.getColumnIndexOrThrow(USU_CORREO)),
        rolId = cursor.getLong(cursor.getColumnIndexOrThrow(USU_ROL)),
        rolNombre = cursor.getString(cursor.getColumnIndexOrThrow(ROL_NOMBRE))
    )

    fun registrarUsuario(
        nombre: String,
        rut: String,
        correo: String,
        claveTextoPlano: String,
        preg1: String,
        resp1: String,
        preg2: String,
        resp2: String,
        preg3: String,
        resp3: String,
        idRol: Long = 1L
    ): Boolean {
        val valores = ContentValues().apply {
            put(USU_NOMBRE, nombre.trim())
            put(USU_RUT, rut.trim())
            put(USU_CORREO, correo.trim().lowercase())
            put(USU_CLAVE, hashearClave(claveTextoPlano))
            put(USU_ACTIVO, 0)
            put(USU_ESTADO_VERIFICACION, "PENDIENTE")
            put(USU_ROL, idRol)
            put(USU_PREG1, preg1.trim())
            put(USU_RESP1, resp1.trim())
            put(USU_PREG2, preg2.trim())
            put(USU_RESP2, resp2.trim())
            put(USU_PREG3, preg3.trim())
            put(USU_RESP3, resp3.trim())
        }
        return writableDatabase.insert(TABLA_USUARIOS, null, valores) != -1L
    }

    fun listarSolicitudesPendientes(): List<SolicitudRegistro> {
        val lista = mutableListOf<SolicitudRegistro>()
        val sql = """
            SELECT u.$USU_ID, u.$USU_NOMBRE, u.$USU_RUT, u.$USU_CORREO,
                   (SELECT COUNT(*) FROM $TABLA_SINIESTROS s WHERE s.$SIN_ASEGURADO = u.$USU_ID) AS total_sin
            FROM $TABLA_USUARIOS u
            WHERE u.$USU_ESTADO_VERIFICACION = 'PENDIENTE'
            ORDER BY u.$USU_ID DESC
        """.trimIndent()

        readableDatabase.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) {
                lista.add(
                    SolicitudRegistro(
                        idUsuario = c.getLong(0),
                        nombre = c.getString(1),
                        rut = c.getString(2),
                        correo = c.getString(3),
                        cantidadSiniestros = c.getInt(4)
                    )
                )
            }
        }
        return lista
    }

    fun aprobarSolicitudRegistro(idAnalista: Long, idUsuario: Long): String? {
        if (!esAnalista(idAnalista)) return "No tienes permisos de analista para aprobar registros."

        val valores = ContentValues().apply {
            put(USU_ACTIVO, 1)
            put(USU_ESTADO_VERIFICACION, "APROBADO")
        }
        val filas = writableDatabase.update(
            TABLA_USUARIOS,
            valores,
            "$USU_ID = ?",
            arrayOf(idUsuario.toString())
        )
        return if (filas > 0) null else "No se pudo aprobar la solicitud."
    }

    fun desaprobarSolicitudRegistro(idAnalista: Long, idUsuario: Long): String? {
        if (!esAnalista(idAnalista)) return "No tienes permisos de analista para desaprobar registros."

        val valores = ContentValues().apply {
            put(USU_ACTIVO, 0)
            put(USU_ESTADO_VERIFICACION, "RECHAZADO")
        }
        val filas = writableDatabase.update(
            TABLA_USUARIOS,
            valores,
            "$USU_ID = ?",
            arrayOf(idUsuario.toString())
        )
        return if (filas > 0) null else "No se pudo desaprobar la solicitud."
    }

    fun existeSiniestro(numero: String): Boolean =
        readableDatabase.rawQuery(
            "SELECT 1 FROM $TABLA_SINIESTROS WHERE $SIN_NUMERO = ?",
            arrayOf(numero)
        ).use { it.moveToFirst() }

    fun todosLosSiniestrosAdmin(): List<SiniestroAdmin> {
        val lista = mutableListOf<SiniestroAdmin>()
        val sql = """
            SELECT s.$SIN_NUMERO, s.$SIN_TIPO, s.$SIN_DESCRIPCION, s.$SIN_FECHA,
                   s.$SIN_ESTADO, s.$SIN_PLACA, s.$SIN_PRIORIDAD,
                   a.$USU_NOMBRE, s.$SIN_LIQUIDADOR, l.$USU_NOMBRE
            FROM $TABLA_SINIESTROS s
            INNER JOIN $TABLA_USUARIOS a ON s.$SIN_ASEGURADO = a.$USU_ID
            LEFT JOIN $TABLA_USUARIOS l ON s.$SIN_LIQUIDADOR = l.$USU_ID
            ORDER BY CASE WHEN s.$SIN_LIQUIDADOR IS NULL THEN 0 ELSE 1 END, s.$SIN_FECHA DESC
        """.trimIndent()

        readableDatabase.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) {
                val idLiq = if (c.isNull(8)) null else c.getLong(8)
                val nomLiq = if (c.isNull(9)) null else c.getString(9)
                lista.add(
                    SiniestroAdmin(
                        numero = c.getString(0),
                        tipo = c.getString(1),
                        descripcion = c.getString(2) ?: "",
                        fecha = c.getString(3),
                        estado = c.getString(4),
                        placa = c.getString(5) ?: "",
                        prioridad = c.getString(6),
                        aseguradoNombre = c.getString(7),
                        liquidadorId = idLiq,
                        liquidadorNombre = nomLiq
                    )
                )
            }
        }
        return lista
    }

    fun asignarLiquidador(numeroSiniestro: String, idLiquidador: Long): Boolean {
        val valores = ContentValues().apply {
            put(SIN_LIQUIDADOR, idLiquidador)
        }
        return writableDatabase.update(
            TABLA_SINIESTROS,
            valores,
            "$SIN_NUMERO = ?",
            arrayOf(numeroSiniestro)
        ) > 0
    }

    fun siniestrosDeLiquidador(idLiquidador: Long): List<SiniestroResumen> {
        val lista = mutableListOf<SiniestroResumen>()
        readableDatabase.rawQuery(
            "SELECT s.$SIN_NUMERO, u.$USU_NOMBRE, s.$SIN_TIPO, s.$SIN_ESTADO, s.$SIN_FECHA " +
                    "FROM $TABLA_SINIESTROS s INNER JOIN $TABLA_USUARIOS u ON s.$SIN_ASEGURADO = u.$USU_ID " +
                    "WHERE s.$SIN_LIQUIDADOR = ? ORDER BY s.$SIN_FECHA DESC",
            arrayOf(idLiquidador.toString())
        ).use { c ->
            while (c.moveToNext()) {
                lista.add(
                    SiniestroResumen(
                        numero = c.getString(0),
                        cliente = c.getString(1),
                        tipo = c.getString(2),
                        estado = c.getString(3),
                        fecha = c.getString(4)
                    )
                )
            }
        }
        return lista
    }

    fun mapaEstadosSolicitadosLiquidador(idLiquidador: Long): Map<String, String> {
        val mapa = mutableMapOf<String, String>()
        readableDatabase.rawQuery(
            "SELECT $SIN_NUMERO, $SIN_ESTADO_SOLICITADO FROM $TABLA_SINIESTROS " +
                    "WHERE $SIN_LIQUIDADOR = ? AND $SIN_ESTADO_SOLICITADO IS NOT NULL",
            arrayOf(idLiquidador.toString())
        ).use { c ->
            while (c.moveToNext()) {
                val sol = c.getString(1)
                if (!sol.isNullOrBlank()) {
                    mapa[c.getString(0)] = sol
                }
            }
        }
        return mapa
    }

    fun resumenLiquidador(idLiquidador: Long): ResumenPanel =
        readableDatabase.rawQuery(
            "SELECT COUNT(*), " +
                    "SUM(CASE WHEN $SIN_ESTADO = 'En evaluación' THEN 1 ELSE 0 END), " +
                    "SUM(CASE WHEN $SIN_DOCS_PENDIENTES > 0 THEN 1 ELSE 0 END), " +
                    "SUM(CASE WHEN $SIN_ESTADO = 'Cerrado' AND $SIN_FECHA >= date('now','start of month') THEN 1 ELSE 0 END) " +
                    "FROM $TABLA_SINIESTROS WHERE $SIN_LIQUIDADOR = ?",
            arrayOf(idLiquidador.toString())
        ).use { c ->
            c.moveToFirst()
            ResumenPanel(c.getInt(0), c.getInt(1), c.getInt(2), c.getInt(3))
        }

    fun detalleSiniestro(numero: String): DetalleSiniestro? {
        val db = readableDatabase
        val docs = mutableListOf<Documento>()
        db.rawQuery(
            "SELECT $DOC_NOMBRE, $DOC_RECIBIDO FROM $TABLA_DOCUMENTOS WHERE $DOC_SINIESTRO = ?",
            arrayOf(numero)
        ).use { c ->
            while (c.moveToNext()) {
                docs.add(Documento(c.getString(0), c.getInt(1) == 1))
            }
        }

        val evidencias = obtenerEvidencias(numero)

        return db.rawQuery(
            "SELECT s.$SIN_NUMERO, u.$USU_NOMBRE, s.$SIN_PLACA, s.$SIN_PRIORIDAD, s.$SIN_ESTADO, s.$SIN_COMENTARIO " +
                    "FROM $TABLA_SINIESTROS s INNER JOIN $TABLA_USUARIOS u ON s.$SIN_ASEGURADO = u.$USU_ID " +
                    "WHERE s.$SIN_NUMERO = ?",
            arrayOf(numero)
        ).use { c ->
            if (c.moveToFirst()) {
                DetalleSiniestro(
                    numero = c.getString(0),
                    cliente = c.getString(1),
                    placa = c.getString(2) ?: "",
                    prioridad = c.getString(3),
                    estado = c.getString(4),
                    comentario = c.getString(5) ?: "",
                    documentos = docs,
                    evidencias = evidencias
                )
            } else {
                null
            }
        }
    }

    fun solicitarCambioEstadoSiniestro(numero: String, nuevoEstado: String): Boolean {
        val actual = readableDatabase.rawQuery(
            "SELECT $SIN_ESTADO FROM $TABLA_SINIESTROS WHERE $SIN_NUMERO = ?",
            arrayOf(numero)
        ).use { if (it.moveToFirst()) it.getString(0) else null } ?: return false

        val indiceActual = ORDEN_ESTADOS.indexOfFirst { it.equals(actual, ignoreCase = true) }
        val indiceNuevo = ORDEN_ESTADOS.indexOfFirst { it.equals(nuevoEstado, ignoreCase = true) }

        if (indiceNuevo == -1 || (indiceActual != -1 && indiceNuevo <= indiceActual)) {
            return false
        }

        val valores = ContentValues().apply {
            put(SIN_ESTADO_SOLICITADO, nuevoEstado)
        }
        return writableDatabase.update(
            TABLA_SINIESTROS,
            valores,
            "$SIN_NUMERO = ?",
            arrayOf(numero)
        ) > 0
    }

    fun listarSolicitudesCambioEstado(): List<SolicitudCambioEstado> {
        val lista = mutableListOf<SolicitudCambioEstado>()
        val sql = """
            SELECT s.$SIN_NUMERO, s.$SIN_TIPO, a.$USU_NOMBRE,
                   COALESCE(l.$USU_NOMBRE, 'Liquidador asignado'),
                   s.$SIN_ESTADO, s.$SIN_ESTADO_SOLICITADO
            FROM $TABLA_SINIESTROS s
            INNER JOIN $TABLA_USUARIOS a ON s.$SIN_ASEGURADO = a.$USU_ID
            LEFT JOIN $TABLA_USUARIOS l ON s.$SIN_LIQUIDADOR = l.$USU_ID
            WHERE s.$SIN_ESTADO_SOLICITADO IS NOT NULL AND s.$SIN_ESTADO_SOLICITADO <> ''
            ORDER BY s.$SIN_ID DESC
        """.trimIndent()

        readableDatabase.rawQuery(sql, null).use { c ->
            while (c.moveToNext()) {
                lista.add(
                    SolicitudCambioEstado(
                        numeroSiniestro = c.getString(0),
                        tipoSiniestro = c.getString(1),
                        aseguradoNombre = c.getString(2),
                        liquidadorNombre = c.getString(3),
                        estadoActual = c.getString(4),
                        estadoSolicitado = c.getString(5)
                    )
                )
            }
        }
        return lista
    }

    fun aprobarCambioEstado(idAnalista: Long, numeroSiniestro: String): String? {
        if (!esAnalista(idAnalista)) return "No tienes permisos de analista para aprobar cambios de estado."

        val nuevoEstado = readableDatabase.rawQuery(
            "SELECT $SIN_ESTADO_SOLICITADO FROM $TABLA_SINIESTROS WHERE $SIN_NUMERO = ?",
            arrayOf(numeroSiniestro)
        ).use { if (it.moveToFirst()) it.getString(0) else null }

        if (nuevoEstado.isNullOrBlank()) return "No existe una solicitud pendiente para este siniestro."

        val valores = ContentValues().apply {
            put(SIN_ESTADO, nuevoEstado)
            putNull(SIN_ESTADO_SOLICITADO)
        }
        val filas = writableDatabase.update(
            TABLA_SINIESTROS,
            valores,
            "$SIN_NUMERO = ?",
            arrayOf(numeroSiniestro)
        )
        return if (filas > 0) null else "No se pudo aprobar el cambio de estado."
    }

    fun rechazarCambioEstado(idAnalista: Long, numeroSiniestro: String): String? {
        if (!esAnalista(idAnalista)) return "No tienes permisos de analista para rechazar cambios de estado."

        val valores = ContentValues().apply {
            putNull(SIN_ESTADO_SOLICITADO)
        }
        val filas = writableDatabase.update(
            TABLA_SINIESTROS,
            valores,
            "$SIN_NUMERO = ?",
            arrayOf(numeroSiniestro)
        )
        return if (filas > 0) null else "No se pudo rechazar la solicitud."
    }

    fun actualizarComentarioSiniestro(numero: String, comentario: String): Boolean {
        val valores = ContentValues().apply { put(SIN_COMENTARIO, comentario) }
        return writableDatabase.update(TABLA_SINIESTROS, valores, "$SIN_NUMERO = ?", arrayOf(numero)) > 0
    }

    fun solicitarDocumento(numero: String, nombre: String) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.execSQL(
                "INSERT INTO $TABLA_DOCUMENTOS ($DOC_SINIESTRO, $DOC_NOMBRE, $DOC_RECIBIDO) VALUES (?, ?, 0)",
                arrayOf<Any?>(numero, nombre)
            )
            db.execSQL(
                "UPDATE $TABLA_SINIESTROS SET $SIN_DOCS_PENDIENTES = $SIN_DOCS_PENDIENTES + 1 WHERE $SIN_NUMERO = ?",
                arrayOf<Any?>(numero)
            )
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun buscarSiniestroPorNumero(numero: String): Siniestro? {
        val db = readableDatabase
        val query = """
            SELECT s.$SIN_ID, s.$SIN_NUMERO, u.$USU_NOMBRE, s.$SIN_TIPO, s.$SIN_FECHA, s.$SIN_ESTADO, s.$SIN_COMENTARIO
            FROM $TABLA_SINIESTROS s
            INNER JOIN $TABLA_USUARIOS u ON s.$SIN_ASEGURADO = u.$USU_ID
            WHERE s.$SIN_NUMERO = ?
        """.trimIndent()

        var siniestro: Siniestro? = null
        db.rawQuery(query, arrayOf(numero.trim().uppercase())).use { cursor ->
            if (cursor.moveToFirst()) {
                val estadoStr = cursor.getString(5)
                val comentarioLiquidador = cursor.getString(6) ?: ""

                val idEtapaCalculado = when (estadoStr) {
                    "Recibido" -> 1L
                    "En evaluación" -> 2L
                    "En liquidación" -> 3L
                    "Cerrado" -> 4L
                    else -> 1L
                }

                siniestro = Siniestro(
                    idSiniestro = cursor.getLong(0),
                    numero = cursor.getString(1),
                    aseguradoNombre = cursor.getString(2),
                    companiaNombre = "Seguros BPO",
                    tipoSiniestro = cursor.getString(3),
                    fechaOcurrencia = cursor.getString(4),
                    idEtapa = idEtapaCalculado,
                    etapaNombre = estadoStr,
                    fechaUltimaActualizacion = cursor.getString(4),
                    comentario = comentarioLiquidador
                )
            }
        }
        return siniestro
    }

    fun buscarSiniestroSeguro(numero: String, idUsuario: Long): Siniestro? {
        val db = readableDatabase
        val query = """
            SELECT s.$SIN_ID, s.$SIN_NUMERO, u.$USU_NOMBRE, s.$SIN_TIPO, s.$SIN_FECHA, s.$SIN_ESTADO, s.$SIN_COMENTARIO
            FROM $TABLA_SINIESTROS s
            INNER JOIN $TABLA_USUARIOS u ON s.$SIN_ASEGURADO = u.$USU_ID
            WHERE s.$SIN_NUMERO = ? AND s.$SIN_ASEGURADO = ?
        """.trimIndent()

        var siniestro: Siniestro? = null
        db.rawQuery(query, arrayOf(numero.trim().uppercase(), idUsuario.toString())).use { cursor ->
            if (cursor.moveToFirst()) {
                val estadoStr = cursor.getString(5)
                val comentarioLiquidador = cursor.getString(6) ?: ""

                val idEtapaCalculado = when (estadoStr) {
                    "Recibido" -> 1L
                    "En evaluación" -> 2L
                    "En liquidación" -> 3L
                    "Cerrado" -> 4L
                    else -> 1L
                }

                siniestro = Siniestro(
                    idSiniestro = cursor.getLong(0),
                    numero = cursor.getString(1),
                    aseguradoNombre = cursor.getString(2),
                    companiaNombre = "Seguros BPO",
                    tipoSiniestro = cursor.getString(3),
                    fechaOcurrencia = cursor.getString(4),
                    idEtapa = idEtapaCalculado,
                    etapaNombre = estadoStr,
                    fechaUltimaActualizacion = cursor.getString(4),
                    comentario = comentarioLiquidador
                )
            }
        }
        return siniestro
    }

    fun validarRespuestasSeguridad(
        correo: String,
        preg1: String,
        resp1: String,
        preg2: String,
        resp2: String,
        preg3: String,
        resp3: String
    ): Boolean {
        val query = """
            SELECT $USU_PREG1, $USU_RESP1, $USU_PREG2, $USU_RESP2, $USU_PREG3, $USU_RESP3
            FROM $TABLA_USUARIOS
            WHERE $USU_CORREO = ? AND $USU_ACTIVO = 1
        """.trimIndent()

        readableDatabase.rawQuery(query, arrayOf(correo.trim().lowercase())).use { cursor ->
            if (!cursor.moveToFirst()) return false

            val guardadas = mapOf(
                (cursor.getString(0) ?: "") to (cursor.getString(1) ?: "").trim().lowercase(),
                (cursor.getString(2) ?: "") to (cursor.getString(3) ?: "").trim().lowercase(),
                (cursor.getString(4) ?: "") to (cursor.getString(5) ?: "").trim().lowercase()
            )

            val ingresadas = listOf(
                preg1.trim() to resp1.trim().lowercase(),
                preg2.trim() to resp2.trim().lowercase(),
                preg3.trim() to resp3.trim().lowercase()
            )

            if (ingresadas.map { it.first }.toSet().size != 3) return false
            return ingresadas.all { (pregunta, respuesta) ->
                respuesta.isNotBlank() && guardadas[pregunta] == respuesta
            }
        }
    }

    fun actualizarContrasena(correo: String, nuevaClave: String): Boolean {
        val valores = ContentValues().apply {
            put(USU_CLAVE, hashearClave(nuevaClave))
        }
        return writableDatabase.update(TABLA_USUARIOS, valores, "$USU_CORREO = ?", arrayOf(correo.trim().lowercase())) > 0
    }

    fun actualizarPerfil(idUsuario: Long, nombre: String, correo: String): Boolean {
        val correoLimpio = correo.trim().lowercase()
        val correoDuplicado = readableDatabase.rawQuery(
            "SELECT 1 FROM $TABLA_USUARIOS WHERE $USU_CORREO = ? AND $USU_ID <> ?",
            arrayOf(correoLimpio, idUsuario.toString())
        ).use { it.moveToFirst() }

        if (correoDuplicado) return false

        val valores = ContentValues().apply {
            put(USU_NOMBRE, nombre.trim())
            put(USU_CORREO, correoLimpio)
        }
        return writableDatabase.update(
            TABLA_USUARIOS,
            valores,
            "$USU_ID = ?",
            arrayOf(idUsuario.toString())
        ) > 0
    }

    fun resumenAsegurado(idAsegurado: Long): ResumenAsegurado =
        readableDatabase.rawQuery(
            "SELECT COUNT(*), " +
                    "SUM(CASE WHEN $SIN_ESTADO <> 'Cerrado' THEN 1 ELSE 0 END), " +
                    "SUM(CASE WHEN $SIN_ESTADO = 'Cerrado' THEN 1 ELSE 0 END) " +
                    "FROM $TABLA_SINIESTROS WHERE $SIN_ASEGURADO = ?",
            arrayOf(idAsegurado.toString())
        ).use { c ->
            c.moveToFirst()
            ResumenAsegurado(c.getInt(0), c.getInt(1), c.getInt(2))
        }

    fun siniestrosDeAsegurado(idAsegurado: Long, filtro: FiltroSiniestro): List<SiniestroAsegurado> {
        val condicion = when (filtro) {
            FiltroSiniestro.TODOS -> ""
            FiltroSiniestro.EN_PROCESO -> " AND $SIN_ESTADO <> 'Cerrado'"
            FiltroSiniestro.COMPLETADOS -> " AND $SIN_ESTADO = 'Cerrado'"
        }
        val lista = mutableListOf<SiniestroAsegurado>()
        readableDatabase.rawQuery(
            "SELECT $SIN_NUMERO, $SIN_TIPO, $SIN_DESCRIPCION, $SIN_ESTADO, $SIN_FECHA " +
                    "FROM $TABLA_SINIESTROS WHERE $SIN_ASEGURADO = ?$condicion " +
                    "ORDER BY $SIN_FECHA DESC",
            arrayOf(idAsegurado.toString())
        ).use { c ->
            while (c.moveToNext()) {
                lista.add(
                    SiniestroAsegurado(
                        numero = c.getString(0),
                        tipo = c.getString(1),
                        descripcion = c.getString(2) ?: "",
                        estado = c.getString(3),
                        fecha = c.getString(4)
                    )
                )
            }
        }
        return lista
    }

    fun alertasDocumentos(idAsegurado: Long): List<AlertaDocumento> {
        val lista = mutableListOf<AlertaDocumento>()
        readableDatabase.rawQuery(
            "SELECT d.$DOC_SINIESTRO, d.$DOC_NOMBRE FROM $TABLA_DOCUMENTOS d " +
                    "INNER JOIN $TABLA_SINIESTROS s ON d.$DOC_SINIESTRO = s.$SIN_NUMERO " +
                    "WHERE s.$SIN_ASEGURADO = ? AND d.$DOC_RECIBIDO = 0 " +
                    "ORDER BY d.$DOC_ID DESC",
            arrayOf(idAsegurado.toString())
        ).use { c ->
            while (c.moveToNext()) {
                lista.add(AlertaDocumento(c.getString(0), c.getString(1)))
            }
        }
        return lista
    }

    fun marcarDocumentoRecibido(numero: String, nombre: String) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.execSQL(
                "UPDATE $TABLA_DOCUMENTOS SET $DOC_RECIBIDO = 1 " +
                        "WHERE $DOC_SINIESTRO = ? AND $DOC_NOMBRE = ?",
                arrayOf<Any?>(numero, nombre)
            )
            db.execSQL(
                "UPDATE $TABLA_SINIESTROS SET $SIN_DOCS_PENDIENTES = " +
                        "MAX($SIN_DOCS_PENDIENTES - 1, 0) WHERE $SIN_NUMERO = ?",
                arrayOf<Any?>(numero)
            )
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun cambiarClave(idUsuario: Long, claveActual: String, claveNueva: String): Boolean {
        val db = writableDatabase
        val coincide = db.rawQuery(
            "SELECT 1 FROM $TABLA_USUARIOS WHERE $USU_ID = ? AND $USU_CLAVE = ?",
            arrayOf(idUsuario.toString(), hashearClave(claveActual))
        ).use { it.moveToFirst() }
        if (!coincide) return false
        val valores = ContentValues().apply { put(USU_CLAVE, hashearClave(claveNueva)) }
        return db.update(TABLA_USUARIOS, valores, "$USU_ID = ?", arrayOf(idUsuario.toString())) > 0
    }
}
```

## app/src/main/java/cl/duocuc/miregistro/data/remote/AnalistaApi.kt
```kotlin
package cl.duocuc.miregistro.data.remote

import cl.duocuc.miregistro.data.remote.dto.AsignarLiquidadorRequestDto
import cl.duocuc.miregistro.data.remote.dto.AutorizarAseguradoRequestDto
import cl.duocuc.miregistro.data.remote.dto.AutorizarAseguradoResponseDto
import cl.duocuc.miregistro.data.remote.dto.ConfirmarSiniestroRequestDto
import cl.duocuc.miregistro.data.remote.dto.LiquidadorResumenDto
import cl.duocuc.miregistro.data.remote.dto.PanelAnalistaResponseDto
import cl.duocuc.miregistro.data.remote.dto.SiniestroAnalistaDto
import cl.duocuc.miregistro.data.remote.dto.SiniestroDetalleRemotoDto
import cl.duocuc.miregistro.data.remote.dto.UsuarioRemotoDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface AnalistaApi {

    @GET("analista/panel")
    suspend fun obtenerPanel(
        @Header("Authorization") authorization: String,
        @Query("estado") estado: String = "TODOS"
    ): Response<PanelAnalistaResponseDto>

    @GET("analista/siniestros")
    suspend fun listarSiniestros(
        @Header("Authorization") authorization: String,
        @Query("estado") estado: String = "TODOS"
    ): Response<List<SiniestroAnalistaDto>>

    @GET("analista/siniestros/{numero}")
    suspend fun obtenerDetalleSiniestro(
        @Header("Authorization") authorization: String,
        @Path("numero") numero: String
    ): Response<SiniestroDetalleRemotoDto>

    @GET("analista/liquidadores")
    suspend fun listarLiquidadores(
        @Header("Authorization") authorization: String
    ): Response<List<LiquidadorResumenDto>>

    @PUT("analista/siniestros/{numero}/confirmar")
    suspend fun confirmarSiniestro(
        @Header("Authorization") authorization: String,
        @Path("numero") numero: String,
        @Body request: ConfirmarSiniestroRequestDto = ConfirmarSiniestroRequestDto()
    ): Response<SiniestroAnalistaDto>

    @PUT("analista/siniestros/{numero}/asignar")
    suspend fun asignarLiquidador(
        @Header("Authorization") authorization: String,
        @Path("numero") numero: String,
        @Body request: AsignarLiquidadorRequestDto
    ): Response<SiniestroAnalistaDto>

    @GET("analista/usuarios/pendientes")
    suspend fun listarUsuariosPendientes(
        @Header("Authorization") authorization: String
    ): Response<List<UsuarioRemotoDto>>

    @PUT("analista/usuarios/{id}/autorizar")
    suspend fun autorizarUsuario(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long,
        @Body request: AutorizarAseguradoRequestDto
    ): Response<AutorizarAseguradoResponseDto>
}

```

## app/src/main/java/cl/duocuc/miregistro/data/remote/ApiModelos.kt
```kotlin
package cl.duocuc.miregistro.data.remote

import cl.duocuc.miregistro.model.DetalleSiniestro
import cl.duocuc.miregistro.model.Documento
import cl.duocuc.miregistro.model.Siniestro
import cl.duocuc.miregistro.model.SiniestroAsegurado
import cl.duocuc.miregistro.model.SiniestroResumen
import cl.duocuc.miregistro.model.Usuario
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LoginRequest(
    val correo: String,
    val contrasena: String
)

data class RegistroRequest(
    val nombre: String,
    val rut: String,
    val correo: String,
    val contrasena: String,
    val respuesta1: String,
    val respuesta2: String,
    val respuesta3: String
)

data class UsuarioResponse(
    val id: Long,
    val nombre: String,
    val rut: String,
    val correo: String,
    val rol: String,
    val estado: String = "ACTIVO",
    val claveTemporal: Boolean = false
)

data class LoginResponse(
    val token: String,
    val usuario: UsuarioResponse
)

data class CrearUsuarioInternoRequest(
    val nombre: String,
    val apellido: String,
    val rut: String,
    val rol: String,
    val correoPersonal: String
)

data class UsuarioInternoResponse(
    val id: Long,
    val nombre: String,
    val rut: String,
    val correo: String,
    val correoPersonal: String = "",
    val rol: String,
    val estado: String,
    val claveTemporal: String? = null,
    val mensaje: String
)

data class AutorizarAseguradoRequest(
    val aprobado: Boolean,
    val observacion: String? = null
)

data class AutorizarAseguradoResponse(
    val idUsuario: Long,
    val nombre: String,
    val rut: String,
    val correo: String,
    val rol: String,
    val estado: String,
    val mensaje: String
)

data class ValidarRespuestasRequest(
    val correo: String,
    val respuesta1: String,
    val respuesta2: String,
    val respuesta3: String
)

data class ResetTokenResponse(
    val resetToken: String
)

data class NuevaContrasenaRequest(
    val resetToken: String,
    val nuevaContrasena: String
)

data class CambiarContrasenaRequest(
    val contrasenaActual: String,
    val nuevaContrasena: String
)

data class MensajeResponse(
    val mensaje: String
)

fun UsuarioResponse.aUsuario(): Usuario {
    val idRol = when (rol.uppercase()) {
        "ASEGURADO" -> 1L
        "LIQUIDADOR" -> 2L
        "ANALISTA" -> 3L
        "ADMIN" -> 4L
        else -> 1L
    }
    return Usuario(
        id = id,
        nombre = nombre,
        rut = rut,
        correo = correo,
        rolId = idRol,
        rolNombre = rol.uppercase(),
        estado = estado,
        claveTemporal = claveTemporal
    )
}

data class SiniestroResumenResponse(
    val numero: String,
    val tipo: String,
    val descripcion: String? = null,
    val fechaSiniestro: String? = null,
    val estado: String,
    val idAsegurado: Long? = null,
    val idLiquidador: Long? = null,
    val nombreAsegurado: String? = null,
    val fechaCreacion: String? = null
)

data class DocumentoResponse(
    val id: Long,
    val nombre: String,
    val descripcion: String? = null,
    val recibido: Boolean,
    val mensaje: String? = null,
    val fechaSolicitud: String? = null
)

data class SiniestroDetalleResponse(
    val numero: String,
    val tipo: String,
    val descripcion: String? = null,
    val fechaSiniestro: String? = null,
    val estado: String,
    val idAsegurado: Long = 0L,
    val idLiquidador: Long? = null,
    val nombreAsegurado: String? = null,
    val fechaCreacion: String? = null,
    val documentos: List<DocumentoResponse> = emptyList()
)

data class CrearSiniestroRequest(
    val idAsegurado: Long,
    val tipo: String,
    val descripcion: String?,
    val fechaSiniestro: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
)

data class CrearSiniestroAseguradoRequest(
    val tipo: String,
    val descripcion: String,
    val fechaSiniestro: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
)

data class CambiarEstadoRequest(
    val estado: String
)

data class SolicitarDocumentoRequest(
    val nombre: String,
    val descripcion: String? = null
)

fun formatearEstadoSiniestro(estadoRaw: String?): String = when (estadoRaw?.trim()?.uppercase()) {
    "PENDIENTE" -> "Pendiente de aprobación"
    "CONFIRMADO" -> "Confirmado"
    "RECIBIDO" -> "Recibido"
    "EN_REVISION", "EN EVALUACION", "EN EVALUACIÓN" -> "En evaluación"
    "DOCUMENTACION_PENDIENTE", "DOCUMENTACIÓN PENDIENTE" -> "En evaluación"
    "EN_LIQUIDACION", "EN LIQUIDACION", "EN LIQUIDACIÓN" -> "En liquidación"
    "LIQUIDADO", "CERRADO" -> "Cerrado"
    "RECHAZADO" -> "Rechazado"
    else -> estadoRaw?.takeIf { it.isNotBlank() } ?: "Pendiente de aprobación"
}

fun aEstadoBackend(estadoUi: String): String = when (estadoUi.trim().lowercase()) {
    "pendiente", "pendiente de aprobación", "pendiente de aprobacion" -> "PENDIENTE"
    "confirmado" -> "CONFIRMADO"
    "recibido" -> "RECIBIDO"
    "en evaluación", "en evaluacion", "en_revision" -> "EN_REVISION"
    "en liquidación", "en liquidacion", "en_liquidacion" -> "EN_LIQUIDACION"
    "cerrado", "liquidado" -> "LIQUIDADO"
    "rechazado" -> "RECHAZADO"
    else -> estadoUi.trim().uppercase().replace(" ", "_")
}

fun SiniestroResumenResponse.aSiniestroResumen() = SiniestroResumen(
    numero = numero,
    cliente = nombreAsegurado ?: "Asegurado #${idAsegurado ?: 0}",
    tipo = tipo,
    estado = formatearEstadoSiniestro(estado),
    fecha = fechaSiniestro ?: fechaCreacion ?: "",
    descripcion = descripcion ?: "",
    idAsegurado = idAsegurado,
    idLiquidador = idLiquidador
)

fun SiniestroResumen.aSiniestroAsegurado() = SiniestroAsegurado(
    numero = numero,
    tipo = tipo,
    descripcion = descripcion,
    estado = estado,
    fecha = fecha
)

fun SiniestroDetalleResponse.aDetalleSiniestro() = DetalleSiniestro(
    numero = numero,
    cliente = nombreAsegurado ?: "Asegurado #$idAsegurado",
    placa = "",
    prioridad = "Media",
    estado = formatearEstadoSiniestro(estado),
    comentario = descripcion ?: "",
    documentos = documentos.map {
        Documento(
            nombre = it.nombre,
            recibido = it.recibido,
            id = it.id,
            descripcion = it.descripcion ?: it.mensaje
        )
    },
    tipo = tipo,
    fecha = fechaSiniestro ?: fechaCreacion ?: "",
    idAsegurado = idAsegurado
)

fun DetalleSiniestro.aSiniestro(): Siniestro {
    val idEtapaCalculado = when {
        estado.equals("Pendiente de aprobación", ignoreCase = true) ||
        estado.equals("Recibido", ignoreCase = true) -> 1L
        estado.equals("Confirmado", ignoreCase = true) ||
        estado.equals("En evaluación", ignoreCase = true) -> 2L
        estado.equals("En liquidación", ignoreCase = true) -> 3L
        estado.equals("Cerrado", ignoreCase = true) ||
        estado.equals("Rechazado", ignoreCase = true) -> 4L
        else -> 1L
    }
    return Siniestro(
        numero = numero,
        aseguradoNombre = cliente,
        companiaNombre = "Seguros BPO",
        tipoSiniestro = tipo.ifBlank { "Siniestro" },
        fechaOcurrencia = fecha,
        idEtapa = idEtapaCalculado,
        etapaNombre = estado,
        fechaUltimaActualizacion = fecha,
        comentario = comentario
    )
}

```

## app/src/main/java/cl/duocuc/miregistro/data/remote/AuthApi.kt
```kotlin
package cl.duocuc.miregistro.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface AuthApi {

    @POST("auth/registro")
    suspend fun registrar(@Body datos: RegistroRequest): UsuarioResponse

    @POST("auth/login")
    suspend fun login(@Body datos: LoginRequest): LoginResponse

    @POST("auth/usuarios/interno")
    suspend fun crearUsuarioInterno(
        @Header("Authorization") authorization: String,
        @Body datos: CrearUsuarioInternoRequest
    ): UsuarioInternoResponse

    @GET("auth/usuarios")
    suspend fun listarUsuariosPorRol(
        @Header("Authorization") authorization: String,
        @Query("rol") rol: String
    ): List<UsuarioResponse>

    @GET("auth/usuarios/pendientes")
    suspend fun usuariosPendientes(
        @Header("Authorization") authorization: String
    ): List<UsuarioResponse>

    @PUT("auth/usuarios/{id}/autorizar")
    suspend fun autorizarUsuario(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long,
        @Body datos: AutorizarAseguradoRequest
    ): AutorizarAseguradoResponse

    @POST("auth/recuperar/validar")
    suspend fun validarRespuestas(@Body datos: ValidarRespuestasRequest): ResetTokenResponse

    @POST("auth/recuperar/nueva-contrasena")
    suspend fun nuevaContrasena(@Body datos: NuevaContrasenaRequest): MensajeResponse

    @PUT("auth/cambiar-contrasena")
    suspend fun cambiarContrasena(
        @Header("Authorization") authorization: String,
        @Body datos: CambiarContrasenaRequest
    ): MensajeResponse

    @GET("auth/me")
    suspend fun me(
        @Header("Authorization") authorization: String
    ): UsuarioResponse

    @GET("auth/usuarios/{id}")
    suspend fun usuarioPorId(
        @Header("Authorization") authorization: String,
        @Path("id") id: Long
    ): UsuarioResponse
}

```

## app/src/main/java/cl/duocuc/miregistro/data/remote/LiquidadorApi.kt
```kotlin
package cl.duocuc.miregistro.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface LiquidadorApi {

    @GET("liquidador/siniestros")
    suspend fun listar(
        @Header("Authorization") authorization: String,
        @Query("estado") estado: String? = null
    ): List<SiniestroResumenResponse>

    @GET("liquidador/siniestros/{numero}")
    suspend fun detalle(
        @Header("Authorization") authorization: String,
        @Path("numero") numero: String
    ): SiniestroDetalleResponse

    @POST("liquidador/siniestros")
    suspend fun crear(
        @Header("Authorization") authorization: String,
        @Body datos: CrearSiniestroRequest
    ): SiniestroDetalleResponse

    @PUT("liquidador/siniestros/{numero}/estado")
    suspend fun cambiarEstado(
        @Header("Authorization") authorization: String,
        @Path("numero") numero: String,
        @Body datos: CambiarEstadoRequest
    ): SiniestroDetalleResponse

    @POST("liquidador/siniestros/{numero}/documentos")
    suspend fun solicitarDocumento(
        @Header("Authorization") authorization: String,
        @Path("numero") numero: String,
        @Body datos: SolicitarDocumentoRequest
    ): DocumentoResponse

    @PUT("liquidador/siniestros/{numero}/documentos/{idDocumento}/recibido")
    suspend fun marcarRecibido(
        @Header("Authorization") authorization: String,
        @Path("numero") numero: String,
        @Path("idDocumento") idDocumento: Long
    ): SiniestroDetalleResponse

    @DELETE("liquidador/siniestros/{numero}/documentos/{idDocumento}")
    suspend fun eliminarDocumento(
        @Header("Authorization") authorization: String,
        @Path("numero") numero: String,
        @Path("idDocumento") idDocumento: Long
    ): SiniestroDetalleResponse

    @POST("liquidador/consultas/asegurado/siniestros")
    suspend fun crearAsegurado(
        @Header("Authorization") authorization: String,
        @Body datos: CrearSiniestroAseguradoRequest
    ): SiniestroDetalleResponse

    @GET("liquidador/consultas/asegurado/siniestros")
    suspend fun listarAsegurado(
        @Header("Authorization") authorization: String
    ): List<SiniestroResumenResponse>

    @GET("liquidador/consultas/asegurado/siniestros/{numero}")
    suspend fun detalleAsegurado(
        @Header("Authorization") authorization: String,
        @Path("numero") numero: String
    ): SiniestroDetalleResponse
}

```

## app/src/main/java/cl/duocuc/miregistro/data/remote/RetrofitClient.kt
```kotlin
package cl.duocuc.miregistro.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // Punto de entrada único a través de api-gateway (puerto 8090) desde el emulador Android:
    // - /auth/**       -> redirige a auth-service (8081)
    // - /liquidador/** -> redirige a liquidador-service (8084)
    // - /analista/**   -> redirige a analista-service (8085)
    private const val URL_GATEWAY = "https://2qd32s9z-8090.brs.devtunnels.ms/"

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(URL_GATEWAY)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val authApi: AuthApi by lazy {
        retrofit.create(AuthApi::class.java)
    }

    val liquidadorApi: LiquidadorApi by lazy {
        retrofit.create(LiquidadorApi::class.java)
    }

    val analistaApi: AnalistaApi by lazy {
        retrofit.create(AnalistaApi::class.java)
    }

    fun bearer(token: String): String = "Bearer $token"
}
```

## app/src/main/java/cl/duocuc/miregistro/data/remote/dto/AnalistaRemoteDtos.kt
```kotlin
package cl.duocuc.miregistro.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AsignarLiquidadorRequestDto(
    @SerializedName("idLiquidador") val idLiquidador: Long
)

data class UsuarioRemotoDto(
    @SerializedName("id") val id: Long,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("rut") val rut: String,
    @SerializedName("correo") val correo: String,
    @SerializedName("rol") val rol: String,
    @SerializedName("estado") val estado: String?
)

data class AutorizarAseguradoRequestDto(
    @SerializedName("aprobado") val aprobado: Boolean,
    @SerializedName("observacion") val observacion: String? = null
)

data class AutorizarAseguradoResponseDto(
    @SerializedName("idUsuario") val idUsuario: Long,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("rut") val rut: String,
    @SerializedName("correo") val correo: String,
    @SerializedName("rol") val rol: String,
    @SerializedName("estado") val estado: String,
    @SerializedName("mensaje") val mensaje: String
)

data class SiniestroAnalistaDto(
    @SerializedName("numero") val numero: String,
    @SerializedName("idAsegurado") val idAsegurado: Long?,
    @SerializedName("nombreAsegurado") val nombreAsegurado: String?,
    @SerializedName("idLiquidador") val idLiquidador: Long?,
    @SerializedName("nombreLiquidador") val nombreLiquidador: String?,
    @SerializedName("tipo") val tipo: String?,
    @SerializedName("descripcion") val descripcion: String?,
    @SerializedName("estado") val estado: String?,
    @SerializedName("fechaSiniestro") val fechaSiniestro: String?,
    @SerializedName("fechaCreacion") val fechaCreacion: String?,
    @SerializedName("documentosPendientes") val documentosPendientes: Int?
)

data class LiquidadorResumenDto(
    @SerializedName("id") val id: Long,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("correo") val correo: String,
    @SerializedName("siniestrosActivos") val siniestrosActivos: Long,
    @SerializedName("siniestrosTotales") val siniestrosTotales: Long
)

data class MetricasPanelDto(
    @SerializedName("total") val total: Long,
    @SerializedName("activos") val activos: Long,
    @SerializedName("cerrados") val cerrados: Long,
    @SerializedName("porEstado") val porEstado: Map<String, Long>?
)

data class PanelAnalistaResponseDto(
    @SerializedName("metricas") val metricas: MetricasPanelDto?,
    @SerializedName("siniestros") val siniestros: List<SiniestroAnalistaDto>?,
    @SerializedName("liquidadores") val liquidadores: List<LiquidadorResumenDto>?
)

data class DocumentoRemotoDto(
    @SerializedName("id") val id: Long?,
    @SerializedName("nombre") val nombre: String?,
    @SerializedName("descripcion") val descripcion: String?,
    @SerializedName("mensaje") val mensaje: String?,
    @SerializedName("recibido") val recibido: Boolean?,
    @SerializedName("fechaSolicitud") val fechaSolicitud: String?
)

data class SiniestroDetalleRemotoDto(
    @SerializedName("numero") val numero: String,
    @SerializedName("idAsegurado") val idAsegurado: Long?,
    @SerializedName("nombreAsegurado") val nombreAsegurado: String?,
    @SerializedName("tipo") val tipo: String?,
    @SerializedName("descripcion") val descripcion: String?,
    @SerializedName("estado") val estado: String?,
    @SerializedName("fechaSiniestro") val fechaSiniestro: String?,
    @SerializedName("fechaCreacion") val fechaCreacion: String?,
    @SerializedName("documentos") val documentos: List<DocumentoRemotoDto>?
)

```

## app/src/main/java/cl/duocuc/miregistro/data/remote/dto/ConfirmarSiniestroRequestDto.kt
```kotlin
package cl.duocuc.miregistro.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ConfirmarSiniestroRequestDto(
    @SerializedName("aprobado") val aprobado: Boolean = true,
    @SerializedName("observacion") val observacion: String? = null
)

```

## app/src/main/java/cl/duocuc/miregistro/data/repository/AnalistaRepository.kt
```kotlin
package cl.duocuc.miregistro.data.repository

import android.content.Context
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.data.SiniestroAdmin
import cl.duocuc.miregistro.data.SolicitudCambioEstado
import cl.duocuc.miregistro.data.SolicitudRegistro
import cl.duocuc.miregistro.data.remote.AnalistaApi
import cl.duocuc.miregistro.data.remote.RetrofitClient
import cl.duocuc.miregistro.data.remote.dto.AsignarLiquidadorRequestDto
import cl.duocuc.miregistro.data.remote.dto.AutorizarAseguradoRequestDto
import cl.duocuc.miregistro.data.remote.dto.ConfirmarSiniestroRequestDto
import cl.duocuc.miregistro.data.remote.dto.LiquidadorResumenDto
import cl.duocuc.miregistro.data.remote.dto.SiniestroAnalistaDto
import cl.duocuc.miregistro.data.remote.dto.UsuarioRemotoDto
import cl.duocuc.miregistro.model.Usuario
import org.json.JSONObject

class AnalistaRepository(
    context: Context,
    private val api: AnalistaApi = RetrofitClient.analistaApi,
    private val tokenProvider: () -> String? = {
        SesionPreferencias(context).leerToken().ifBlank { SesionUsuario.token }
    }
) {

    suspend fun obtenerSiniestros(estadoFiltro: String = "TODOS"): List<SiniestroAdmin> {
        val token = tokenProvider().orEmpty()
        if (token.isBlank()) return emptyList()
        val res = runCatching {
            api.listarSiniestros(RetrofitClient.bearer(token), estadoFiltro)
        }.getOrNull() ?: return emptyList()
        return if (res.isSuccessful) {
            res.body().orEmpty().map { it.aSiniestroAdmin() }
        } else {
            emptyList()
        }
    }

    suspend fun obtenerLiquidadores(): List<Usuario> {
        val token = tokenProvider().orEmpty()
        if (token.isBlank()) return emptyList()
        val res = runCatching {
            api.listarLiquidadores(RetrofitClient.bearer(token))
        }.getOrNull() ?: return emptyList()
        return if (res.isSuccessful) {
            res.body().orEmpty().map { it.aUsuarioLiquidador() }
        } else {
            emptyList()
        }
    }

    suspend fun obtenerSolicitudesCambioEstado(): List<SolicitudCambioEstado> {
        return emptyList()
    }

    suspend fun obtenerSolicitudesCuenta(): List<SolicitudRegistro> {
        val token = tokenProvider().orEmpty()
        if (token.isBlank()) return emptyList()
        val res = runCatching {
            api.listarUsuariosPendientes(RetrofitClient.bearer(token))
        }.getOrNull() ?: return emptyList()
        return if (res.isSuccessful) {
            res.body().orEmpty().map { it.aSolicitudRegistro() }
        } else {
            emptyList()
        }
    }

    suspend fun asignarLiquidador(numeroSiniestro: String, idLiquidador: Long): Boolean {
        return confirmarYAsignarLiquidador(numeroSiniestro, idLiquidador) == null
    }

    suspend fun confirmarYAsignarLiquidador(
        numeroSiniestro: String,
        idLiquidador: Long,
        estadoActual: String? = null
    ): String? {
        val token = tokenProvider().orEmpty()
        if (token.isBlank()) return "Sesión expirada. Vuelve a iniciar sesión."
        val bearer = RetrofitClient.bearer(token)

        return try {
            val requiereConfirmacion = when {
                estadoActual != null -> esEstadoPendiente(estadoActual)
                else -> {
                    val detalleRes = api.obtenerDetalleSiniestro(bearer, numeroSiniestro)
                    detalleRes.isSuccessful && esEstadoPendiente(detalleRes.body()?.estado)
                }
            }

            if (requiereConfirmacion) {
                val resConfirmar = api.confirmarSiniestro(
                    authorization = bearer,
                    numero = numeroSiniestro,
                    request = ConfirmarSiniestroRequestDto(
                        aprobado = true,
                        observacion = "Confirmado por analista"
                    )
                )
                if (!resConfirmar.isSuccessful) {
                    return extraerMensajeError(
                        raw = resConfirmar.errorBody()?.string(),
                        fallback = "No se pudo confirmar el siniestro (${resConfirmar.code()})"
                    )
                }
            }

            val resAsignar = api.asignarLiquidador(
                authorization = bearer,
                numero = numeroSiniestro,
                request = AsignarLiquidadorRequestDto(idLiquidador = idLiquidador)
            )
            if (resAsignar.isSuccessful) {
                null
            } else {
                extraerMensajeError(
                    raw = resAsignar.errorBody()?.string(),
                    fallback = "No se pudo asignar el liquidador (${resAsignar.code()})"
                )
            }
        } catch (e: Exception) {
            e.message ?: "No se pudo conectar con analista-service"
        }
    }

    suspend fun aprobarCambioEstado(idAnalista: Long, numeroSiniestro: String): String? {
        return "Endpoint de aprobación de estado no disponible en analista-service"
    }

    suspend fun rechazarCambioEstado(idAnalista: Long, numeroSiniestro: String): String? {
        return "Endpoint de rechazo de estado no disponible en analista-service"
    }

    suspend fun aprobarSolicitudCuenta(idAnalista: Long, idUsuarioSolicitud: Long): String? {
        val token = tokenProvider().orEmpty()
        if (token.isBlank()) return "Sesión expirada. Vuelve a iniciar sesión."
        return ejecutarAutorizacion(
            token = token,
            idUsuario = idUsuarioSolicitud,
            aprobado = true,
            observacion = "Aprobado por analista"
        )
    }

    suspend fun desaprobarSolicitudCuenta(idAnalista: Long, idUsuarioSolicitud: Long): String? {
        val token = tokenProvider().orEmpty()
        if (token.isBlank()) return "Sesión expirada. Vuelve a iniciar sesión."
        return ejecutarAutorizacion(
            token = token,
            idUsuario = idUsuarioSolicitud,
            aprobado = false,
            observacion = "Rechazado por analista"
        )
    }

    private suspend fun ejecutarAutorizacion(
        token: String,
        idUsuario: Long,
        aprobado: Boolean,
        observacion: String
    ): String? {
        return try {
            val res = api.autorizarUsuario(
                authorization = RetrofitClient.bearer(token),
                id = idUsuario,
                request = AutorizarAseguradoRequestDto(
                    aprobado = aprobado,
                    observacion = observacion
                )
            )
            if (res.isSuccessful) {
                null
            } else {
                extraerMensajeError(
                    raw = res.errorBody()?.string(),
                    fallback = "Error al autorizar usuario (${res.code()})"
                )
            }
        } catch (e: Exception) {
            e.message ?: "No se pudo conectar con analista-service"
        }
    }

    private fun esEstadoPendiente(estado: String?): Boolean {
        val limpio = estado?.trim()?.uppercase().orEmpty()
        return limpio == "PENDIENTE" || limpio == "PENDIENTE DE APROBACIÓN" || limpio == "PENDIENTE DE APROBACION"
    }

    private fun extraerMensajeError(raw: String?, fallback: String): String {
        if (raw.isNullOrBlank()) return fallback
        val jsonMsg = runCatching {
            val obj = JSONObject(raw)
            listOf("mensaje", "message", "error", "detail")
                .firstNotNullOfOrNull { key -> obj.optString(key).takeIf { it.isNotBlank() } }
        }.getOrNull()
        return jsonMsg ?: raw.trim().take(180).ifBlank { fallback }
    }

    private fun SiniestroAnalistaDto.aSiniestroAdmin(): SiniestroAdmin {
        val estadoVisible = when (estado?.trim()?.uppercase()) {
            "PENDIENTE" -> "Pendiente de aprobación"
            "CONFIRMADO" -> "Confirmado"
            "RECIBIDO" -> "Recibido"
            "EN_REVISION" -> "En evaluación"
            "DOCUMENTACION_PENDIENTE" -> "Documentación pendiente"
            "EN_LIQUIDACION" -> "En liquidación"
            "LIQUIDADO" -> "Cerrado"
            "RECHAZADO" -> "Rechazado"
            else -> estado ?: "En evaluación"
        }
        return SiniestroAdmin(
            numero = numero,
            tipo = tipo ?: "Siniestro",
            descripcion = descripcion ?: "",
            fecha = fechaSiniestro ?: fechaCreacion ?: "",
            estado = estadoVisible,
            placa = "",
            prioridad = "Media",
            aseguradoNombre = nombreAsegurado ?: "Asegurado #${idAsegurado ?: 0}",
            liquidadorId = idLiquidador,
            liquidadorNombre = nombreLiquidador
        )
    }

    private fun LiquidadorResumenDto.aUsuarioLiquidador(): Usuario {
        return Usuario(
            id = id,
            nombre = nombre,
            rut = "",
            correo = correo,
            rolId = 2L,
            rolNombre = "LIQUIDADOR"
        )
    }

    private fun UsuarioRemotoDto.aSolicitudRegistro(): SolicitudRegistro {
        return SolicitudRegistro(
            idUsuario = id,
            nombre = nombre,
            rut = rut,
            correo = correo,
            cantidadSiniestros = 0
        )
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/model/ConsultaUiState.kt
```kotlin
package cl.duocuc.miregistro.model


data class ConsultaUiState(
    val numero: String = "",
    val error: String? = null,
    val siniestroEncontrado: String? = null
)
```

## app/src/main/java/cl/duocuc/miregistro/model/InicioAseguradoModelo.kt
```kotlin

package cl.duocuc.miregistro.model

data class ResumenAsegurado(
    val total: Int,
    val enProceso: Int,
    val completados: Int
)

data class SiniestroAsegurado(
    val numero: String,
    val tipo: String,
    val descripcion: String,
    val estado: String,
    val fecha: String
)


data class AlertaDocumento(
    val numeroSiniestro: String,
    val nombreDocumento: String
)

enum class FiltroSiniestro { TODOS, EN_PROCESO, COMPLETADOS }

```

## app/src/main/java/cl/duocuc/miregistro/model/LoginUiState.kt
```kotlin
package cl.duocuc.miregistro.model

import androidx.annotation.StringRes

data class LoginUiState(
    val correo: String = "",
    val contrasena: String = "",
    val contrasenaVisible: Boolean = false,
    @StringRes val errorCorreo: Int? = null,
    @StringRes val errorContrasena: Int? = null,
    @StringRes val errorGeneral: Int? = null,
    val mensajeBloqueo: String? = null,
    val cargando: Boolean = false,
    val usuario: Usuario? = null
)
```

## app/src/main/java/cl/duocuc/miregistro/model/PanelModelos.kt
```kotlin
package cl.duocuc.miregistro.model

val ESTADOS = listOf("Recibido", "En evaluación", "En liquidación", "Cerrado")

fun estadosPermitidosDesde(estadoActual: String): List<String> {
    val indice = ESTADOS.indexOfFirst { it.equals(estadoActual, ignoreCase = true) }
    return if (indice == -1) ESTADOS else ESTADOS.drop(indice)
}

data class SiniestroResumen(
    val numero: String,
    val cliente: String,
    val tipo: String,
    val estado: String,
    val fecha: String,
    val estadoSolicitado: String? = null,
    val descripcion: String = "",
    val idAsegurado: Long? = null,
    val idLiquidador: Long? = null
)

data class ResumenPanel(
    val asignados: Int = 0,
    val enEvaluacion: Int = 0,
    val pendientesDocs: Int = 0,
    val cerradosMes: Int = 0
)

data class Documento(
    val nombre: String,
    val recibido: Boolean,
    val id: Long = 0L,
    val descripcion: String? = null
)

data class EvidenciaArchivo(
    val nombre: String,
    val esImagen: Boolean,
    val urlArchivo: String
)

data class DetalleSiniestro(
    val numero: String,
    val cliente: String,
    val placa: String,
    val prioridad: String,
    val estado: String,
    val comentario: String,
    val documentos: List<Documento>,
    val evidencias: List<EvidenciaArchivo> = emptyList(),
    val estadoSolicitado: String? = null,
    val tipo: String = "",
    val fecha: String = "",
    val idAsegurado: Long = 0L
)

data class PanelUiState(
    val cargando: Boolean = true,
    val resumen: ResumenPanel = ResumenPanel(),
    val siniestros: List<SiniestroResumen> = emptyList(),
    val seleccionado: DetalleSiniestro? = null,
    val mensaje: String? = null
)

```

## app/src/main/java/cl/duocuc/miregistro/model/RolUsuario.kt
```kotlin
package cl.duocuc.miregistro.model

enum class RolUsuario(val id: Long) {
    ASEGURADO(1L),
    LIQUIDADOR(2L),
    ANALISTA(3L),
    ADMIN(4L);

    companion object {
        fun desdeId(id: Long): RolUsuario? = entries.firstOrNull { it.id == id }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/model/Siniestro.kt
```kotlin
package cl.duocuc.miregistro.model

data class Siniestro(
    val idSiniestro: Long = 0,
    val numero: String,
    val aseguradoNombre: String,
    val companiaNombre: String,
    val tipoSiniestro: String,
    val fechaOcurrencia: String,
    val idEtapa: Long,
    val etapaNombre: String,
    val fechaUltimaActualizacion: String,
    val comentario: String = ""

)
```

## app/src/main/java/cl/duocuc/miregistro/model/Usuario.kt
```kotlin
package cl.duocuc.miregistro.model

data class Usuario(
    val id: Long = 0,
    val nombre: String,
    val rut: String,
    val correo: String,
    val rolId: Long,
    val rolNombre: String = "",
    val estado: String = "ACTIVO",
    val claveTemporal: Boolean = false
)

```

## app/src/main/java/cl/duocuc/miregistro/ui/components/AseguradoComponents.kt
```kotlin
package cl.duocuc.miregistro.ui.components

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import cl.duocuc.miregistro.data.AvatarStore
import cl.duocuc.miregistro.model.AlertaDocumento
import cl.duocuc.miregistro.ui.theme.Acento
import cl.duocuc.miregistro.ui.theme.AcentoOscuro
import cl.duocuc.miregistro.ui.theme.Dimens
import cl.duocuc.miregistro.ui.theme.Exito
import cl.duocuc.miregistro.ui.theme.Primario
import cl.duocuc.miregistro.ui.theme.PrimarioOscuro
import cl.duocuc.miregistro.ui.theme.Secundario

val coloresAvatar = listOf(Primario, Secundario, Acento, Exito, PrimarioOscuro, AcentoOscuro)

@Composable
fun AvatarUsuario(
    nombre: String,
    colorFondo: Color,
    foto: Bitmap?,
    tamano: Dp,
    modifier: Modifier = Modifier
) {
    val iniciales = nombre.trim().split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .map { it.first().uppercaseChar() }
        .joinToString("")

    Box(
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .background(colorFondo),
        contentAlignment = Alignment.Center
    ) {
        if (foto != null) {
            Image(
                bitmap = foto.asImageBitmap(),
                contentDescription = "Foto de perfil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = iniciales,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = (tamano.value * 0.36f).sp
            )
        }
    }
}

@Composable
fun TarjetaResumen(
    numero: Int,
    etiqueta: String,
    color: Color,
    seleccionada: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = if (seleccionada) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = numero.toString(),
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                color = color
            )
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HojaAlertasLiquidador(
    alertas: List<AlertaDocumento>,
    onDismiss: () -> Unit,
    onAdjuntarDocumento: (String) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.espacioPantalla)
                .padding(bottom = Dimens.espacioGrande),
            verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio)
        ) {
            Text(
                text = "Mensajes de tu liquidador",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (alertas.isEmpty()) {
                Text(
                    text = "No tienes alertas pendientes",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            alertas.forEach { alerta ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Acento)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Falta adjuntar: ${alerta.nombreDocumento}",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "Siniestro ${alerta.numeroSiniestro}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 32.dp, bottom = 8.dp)
                        )
                        Button(
                            onClick = {
                                onDismiss()
                                onAdjuntarDocumento(alerta.numeroSiniestro)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Adjuntar documento")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DialogoEditarAvatar(
    idUsuario: Long,
    indiceColor: Int,
    tieneFoto: Boolean,
    avatarStore: AvatarStore,
    onCambioGuardado: () -> Unit,
    onDismiss: () -> Unit
) {
    val contexto = LocalContext.current

    fun procesarUriGaleria(uri: android.net.Uri?) {
        if (uri == null) return
        if (avatarStore.guardarFotoDesdeUri(idUsuario, uri)) {
            onCambioGuardado()
            onDismiss()
        } else {
            Toast.makeText(contexto, "No se pudo cargar la imagen", Toast.LENGTH_SHORT).show()
        }
    }

    val galeriaFallback = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        procesarUriGaleria(uri)
    }

    val galeria = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        procesarUriGaleria(uri)
    }

    val camara = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            avatarStore.guardarFoto(idUsuario, bitmap)
            onCambioGuardado()
            onDismiss()
        }
    }

    val permisoCamara = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            camara.launch(null)
        } else {
            Toast.makeText(contexto, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Foto de perfil") },
        text = {
            Column {
                Text("Color de las iniciales", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    coloresAvatar.forEachIndexed { i, color ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .then(
                                    if (i == indiceColor)
                                        Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    else Modifier
                                )
                                .clickable {
                                    avatarStore.guardarColor(idUsuario, i)
                                    onCambioGuardado()
                                }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                TextButton(onClick = {
                    try {
                        galeria.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    } catch (_: ActivityNotFoundException) {
                        galeriaFallback.launch("image/*")
                    }
                }) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Elegir de la galería")
                }
                TextButton(onClick = {
                    val tienePermiso = ContextCompat.checkSelfPermission(
                        contexto, Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                    if (tienePermiso) {
                        camara.launch(null)
                    } else {
                        permisoCamara.launch(Manifest.permission.CAMERA)
                    }
                }) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tomar una foto")
                }
                if (tieneFoto) {
                    TextButton(onClick = {
                        avatarStore.quitarFoto(idUsuario)
                        onCambioGuardado()
                        onDismiss()
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Quitar foto")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Listo") }
        }
    )
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/components/BotonPrincipal.kt
```kotlin
package cl.duocuc.miregistro.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duocuc.miregistro.R
import cl.duocuc.miregistro.ui.styles.EstilosBoton
import cl.duocuc.miregistro.ui.styles.estiloAltoBoton
import cl.duocuc.miregistro.ui.theme.MiRegistroTheme


@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    @DrawableRes icono: Int? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier.estiloAltoBoton(),          // height: 52dp
        enabled = habilitado,
        shape = EstilosBoton.forma,                     // border-radius
        colors = EstilosBoton.coloresPrincipal(),       // background / color
        elevation = EstilosBoton.elevacion(),           // box-shadow
        contentPadding = EstilosBoton.relleno           // padding
    ) {
        // El contenido del botón es un "slot": aquí se ordena en fila
        if (icono != null) {
            Icon(
                painter = painterResource(id = icono),
                contentDescription = null,              // decorativo: el texto ya describe
                modifier = Modifier.size(ButtonDefaults.IconSize)
            )
            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
        }
        Text(text = texto)
    }
}

// @Preview: ver el componente en Android Studio SIN ejecutar la app (vista Split).
@Preview(showBackground = true)
@Composable
private fun BotonPrincipalPreview() {
    MiRegistroTheme {
        Column(Modifier.padding(16.dp)) {
            BotonPrincipal(texto = "Registrarme", onClick = {}, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.size(8.dp))
            BotonPrincipal(texto = "Con ícono", onClick = {}, icono = R.drawable.ic_check, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.size(8.dp))
            BotonPrincipal(texto = "Deshabilitado", onClick = {}, habilitado = false, modifier = Modifier.fillMaxWidth())
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/components/BotonSecundario.kt
```kotlin
package cl.duocuc.miregistro.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duocuc.miregistro.ui.styles.EstilosBoton
import cl.duocuc.miregistro.ui.styles.estiloAltoBoton
import cl.duocuc.miregistro.ui.theme.MiRegistroTheme

// =====================================================================
//  BotonSecundario.kt  —  Acción de menor importancia (Limpiar, Cancelar).
//  Parte de OutlinedButton (solo borde) y aplica NUESTROS estilos.
// =====================================================================

@Composable
fun BotonSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.estiloAltoBoton(),
        shape = EstilosBoton.forma,
        colors = EstilosBoton.coloresSecundario(),
        border = EstilosBoton.bordeSecundario(),       // border: 2px solid
        contentPadding = EstilosBoton.relleno
    ) {
        Text(text = texto)
    }
}

@Preview(showBackground = true)
@Composable
private fun BotonSecundarioPreview() {
    MiRegistroTheme {
        BotonSecundario(texto = "Limpiar", onClick = {}, modifier = Modifier.padding(16.dp))
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/components/CampoContrasena.kt
```kotlin
package cl.duocuc.miregistro.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duocuc.miregistro.R
import cl.duocuc.miregistro.ui.styles.EstilosCampo
import cl.duocuc.miregistro.ui.theme.Dimens
import cl.duocuc.miregistro.ui.theme.MiRegistroTheme

// =====================================================================
//  CampoContrasena.kt  —  Campo con puntos (••••) y botón "ojo".
//  ---------------------------------------------------------------------
//  visualTransformation cambia CÓMO se muestra el texto, no lo que vale:
//   - PasswordVisualTransformation() -> ••••••
//   - VisualTransformation.None      -> texto normal
//  Si la contraseña se ve o no es ESTADO: lo decide el ViewModel.
// =====================================================================

@Composable
fun CampoContrasena(
    valor: String,
    onValorCambia: (String) -> Unit,
    etiqueta: String,
    visible: Boolean,
    onAlternarVisible: () -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorCambia,
        modifier = modifier.fillMaxWidth(),
        label = { Text(etiqueta) },
        leadingIcon = {
            Icon(
                painter = painterResource(R.drawable.ic_candado),
                contentDescription = null,
                modifier = Modifier.size(Dimens.tamanoIcono)
            )
        },
        trailingIcon = {                                   // ícono a la DERECHA, presionable
            IconButton(onClick = onAlternarVisible) {
                Icon(
                    painter = painterResource(
                        if (visible) R.drawable.ic_ojo_tachado else R.drawable.ic_ojo
                    ),
                    contentDescription = stringResource(
                        if (visible) R.string.login_ocultar_contrasena else R.string.login_mostrar_contrasena
                    ),
                    modifier = Modifier.size(Dimens.tamanoIcono)
                )
            }
        },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        isError = error != null,
        supportingText = { if (error != null) Text(error) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        shape = EstilosCampo.forma,
        colors = EstilosCampo.colores()
    )
}

@Preview(showBackground = true)
@Composable
private fun CampoContrasenaPreview() {
    MiRegistroTheme {
        CampoContrasena(
            valor = "secreto",
            onValorCambia = {},
            etiqueta = "Contraseña",
            visible = false,
            onAlternarVisible = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/components/CampoTexto.kt
```kotlin
package cl.duocuc.miregistro.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duocuc.miregistro.R
import cl.duocuc.miregistro.ui.styles.EstilosCampo
import cl.duocuc.miregistro.ui.theme.Dimens
import cl.duocuc.miregistro.ui.theme.MiRegistroTheme

// =====================================================================
//  CampoTexto.kt  —  CAMPO DE TEXTO REUTILIZABLE (el <input> de HTML)
//  ---------------------------------------------------------------------
//  IMPORTANTE: en Compose un campo NO guarda su propio texto.
//   - "valor" es lo que se muestra (viene del estado del ViewModel).
//   - "onValorCambia" avisa cada vez que el usuario escribe una letra.
//  Si no actualizamos el estado en onValorCambia, el campo NO cambia.
//  Esto se llama "estado elevado" (state hoisting).
// =====================================================================

/**
 * @param error      mensaje de error bajo el campo; null = sin error.
 * @param tipoTeclado Text, Email, Number, Phone... (cambia el teclado del celular)
 */
@Composable
fun CampoTexto(
    valor: String,
    onValorCambia: (String) -> Unit,
    etiqueta: String,
    @DrawableRes icono: Int,
    modifier: Modifier = Modifier,
    error: String? = null,
    tipoTeclado: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onValorCambia,
        modifier = modifier.fillMaxWidth(),
        label = { Text(etiqueta) },                       // texto flotante (como <label>)
        leadingIcon = {                                   // ícono a la izquierda
            Icon(
                painter = painterResource(id = icono),
                contentDescription = null,
                modifier = Modifier.size(Dimens.tamanoIcono)
            )
        },
        isError = error != null,                          // borde rojo si hay error
        supportingText = { if (error != null) Text(error) }, // texto de ayuda bajo el campo
        singleLine = true,                                // una sola línea
        keyboardOptions = KeyboardOptions(
            keyboardType = tipoTeclado,
            imeAction = ImeAction.Next                    // botón "Siguiente" en el teclado
        ),
        shape = EstilosCampo.forma,
        colors = EstilosCampo.colores()
    )
}

@Preview(showBackground = true)
@Composable
private fun CampoTextoPreview() {
    MiRegistroTheme {
        CampoTexto(
            valor = "ana@",
            onValorCambia = {},
            etiqueta = "Correo electrónico",
            icono = R.drawable.ic_correo,
            error = "Ingresa un correo válido",
            modifier = Modifier.padding(16.dp)
        )
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/components/ControlesSeleccion.kt
```kotlin
package cl.duocuc.miregistro.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duocuc.miregistro.ui.theme.Dimens
import cl.duocuc.miregistro.ui.theme.MiRegistroTheme

// =====================================================================
//  ControlesSeleccion.kt  —  Checkbox, Switch y RadioButton con texto.
//  ---------------------------------------------------------------------
//  Los tres usan el contenedor ROW (fila): control a un lado, texto al otro.
//     Row(verticalAlignment = Alignment.CenterVertically)  ~  display:flex; align-items:center
//
//  Truco de usabilidad: hacemos presionable TODA la fila (toggleable /
//  selectable) y al control le pasamos onCheckedChange = null. Así el
//  usuario puede tocar el texto y no solo el cuadradito.
//  Un archivo puede tener VARIOS componentes pequeños relacionados.
// =====================================================================

/** Checkbox + texto (por ejemplo, aceptar términos). */
@Composable
fun CasillaConTexto(
    texto: String,
    marcado: Boolean,
    onCambio: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(value = marcado, onValueChange = onCambio, role = Role.Checkbox)
            .padding(vertical = Dimens.espacioMini),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = marcado, onCheckedChange = null)
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = Dimens.espacioChico)
        )
    }
}

/** Texto + Switch (interruptor encendido/apagado). */
@Composable
fun InterruptorConTexto(
    texto: String,
    activado: Boolean,
    onCambio: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(value = activado, onValueChange = onCambio, role = Role.Switch)
            .padding(vertical = Dimens.espacioMini),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween  // texto a la izquierda, switch a la derecha
    ) {
        Text(text = texto, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = activado, onCheckedChange = null)
    }
}

/**
 * Grupo de RadioButton: se elige UNA opción entre varias.
 * Es genérico <T>: sirve para cualquier lista (aquí la usamos con un enum).
 * @param textoDe función que convierte cada opción en el texto a mostrar.
 */
@Composable
fun <T> GrupoRadio(
    opciones: List<T>,
    seleccionada: T,
    onSeleccionar: (T) -> Unit,
    textoDe: (T) -> String,
    modifier: Modifier = Modifier
) {
    // Column = contenedor vertical (una opción debajo de otra)
    Column(modifier = modifier.selectableGroup()) {
        opciones.forEach { opcion ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = opcion == seleccionada,
                        onClick = { onSeleccionar(opcion) },
                        role = Role.RadioButton
                    )
                    .padding(vertical = Dimens.espacioMini),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = opcion == seleccionada, onClick = null)
                Text(
                    text = textoDe(opcion),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(start = Dimens.espacioChico)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ControlesSeleccionPreview() {
    MiRegistroTheme {
        Column(Modifier.padding(16.dp)) {
            CasillaConTexto(texto = "Acepto los términos", marcado = true, onCambio = {})
            InterruptorConTexto(texto = "Recibir novedades", activado = false, onCambio = {})
            GrupoRadio(
                opciones = listOf("Uno", "Dos", "Tres"),
                seleccionada = "Dos",
                onSeleccionar = {},
                textoDe = { it }
            )
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/components/EncabezadoEmpresa.kt
```kotlin
package cl.duocuc.miregistro.ui.components


import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun EncabezadoEmpresa(
    modifier: Modifier = Modifier,
    nombreEmpresa: String = "Seguros BPO",
    nombreApp: String = "MiRegistro · Gestión de Siniestros",
    @DrawableRes logoRes: Int? = null,
    onVolver: (() -> Unit)? = null
) {
    val degradadoCorporativo = Brush.verticalGradient(
        colors = listOf(
            AzulPrincipal,
            Color(0xFF0D47A1)
        )
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
        shadowElevation = 6.dp,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(degradadoCorporativo)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 20.dp)
        ) {
            if (onVolver != null) {
                IconButton(
                    onClick = onVolver,
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (onVolver != null) 8.dp else 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    if (logoRes != null) {
                        Image(
                            painter = painterResource(id = logoRes),
                            contentDescription = nombreEmpresa,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = nombreEmpresa,
                            tint = AzulPrincipal,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = nombreEmpresa.uppercase(),
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.16f))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = nombreApp,
                        color = Color.White.copy(alpha = 0.95f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}
```

## app/src/main/java/cl/duocuc/miregistro/ui/components/EtiquetaInteres.kt
```kotlin
package cl.duocuc.miregistro.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duocuc.miregistro.ui.theme.Dimens
import cl.duocuc.miregistro.ui.theme.MiRegistroTheme

// =====================================================================
//  EtiquetaInteres.kt  —  "Chip" o etiqueta con forma de píldora.
//  ---------------------------------------------------------------------
//  Surface = el contenedor más simple de Material: pinta un fondo con
//  forma y color, y pone su contenido encima. (Card está hecha con Surface.)
//  En CSS: <span class="chip"> con background, border-radius:50px y padding.
// =====================================================================

@Composable
fun EtiquetaInteres(
    texto: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),                        // 50 % = píldora
        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
        contentColor = MaterialTheme.colorScheme.secondary
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = Dimens.espacioMedio, vertical = Dimens.espacioChico)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun EtiquetaInteresPreview() {
    MiRegistroTheme {
        EtiquetaInteres(texto = "Kotlin", modifier = Modifier.padding(16.dp))
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/components/MenuLateralUsuario.kt
```kotlin
package cl.duocuc.miregistro.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import cl.duocuc.miregistro.data.AjustesTema
import cl.duocuc.miregistro.data.AuthRepository
import cl.duocuc.miregistro.data.AvatarStore
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.model.RolUsuario
import cl.duocuc.miregistro.ui.theme.Dimens
import cl.duocuc.miregistro.ui.theme.Primario
import kotlinx.coroutines.launch

private data class OpcionMenuLateral(
    val ruta: String,
    val etiqueta: String,
    val icono: ImageVector,
    val badge: Int = 0,
    val colorBadge: Color = Color(0xFFD32F2F),
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContenedorConMenuLateral(
    idUsuario: Long,
    titulo: String,
    rutaActual: String,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
    onIrInicioAsegurado: () -> Unit = {},
    onCrearSiniestro: () -> Unit = {},
    onConsultarSiniestro: () -> Unit = {},
    onIrPanelPrincipal: () -> Unit = {},
    onIrSiniestrosAnalista: () -> Unit = {},
    onIrCambiosEstadoAnalista: () -> Unit = {},
    onIrSolicitudesCuentaAnalista: () -> Unit = {},
    badgeSinAsignar: Int? = null,
    badgeCambiosEstado: Int? = null,
    badgeSolicitudesCuenta: Int? = null,
    onIrTodosCasosLiquidador: (() -> Unit)? = null,
    onIrActivosLiquidador: (() -> Unit)? = null,
    onIrPendientesLiquidador: (() -> Unit)? = null,
    onIrCerradosLiquidador: (() -> Unit)? = null,
    badgeCasosLiquidador: Int? = null,
    badgeActivosLiquidador: Int? = null,
    badgePendientesLiquidador: Int? = null,
    onEditarPerfil: () -> Unit = {},
    accionesExtra: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    contenido: @Composable (PaddingValues) -> Unit
) {
    val contexto = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()
    val sesionPrefs = remember { SesionPreferencias(contexto) }
    val authRepository = remember { AuthRepository() }
    val avatarStore = remember { AvatarStore(contexto) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    var version by remember { mutableIntStateOf(0) }
    var mostrarEditarAvatar by remember { mutableStateOf(false) }
    var mostrarConfirmarSalida by remember { mutableStateOf(false) }
    var usuario by remember(idUsuario) {
        mutableStateOf(SesionUsuario.usuarioActual ?: sesionPrefs.leerUsuario())
    }

    LaunchedEffect(idUsuario) {
        val token = sesionPrefs.leerToken().ifBlank { SesionUsuario.token }
        if (token.isNotBlank() && usuario == null) {
            runCatching { authRepository.obtenerPerfilActual(token) }
                .onSuccess { cargado ->
                    usuario = cargado
                    sesionPrefs.guardarUsuario(cargado, token)
                }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                usuario = SesionUsuario.usuarioActual ?: sesionPrefs.leerUsuario() ?: usuario
                version++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val foto = remember(idUsuario, version) { avatarStore.leerFoto(idUsuario) }
    val indiceColor = remember(idUsuario, version) { avatarStore.leerColor(idUsuario) }
    val colorAvatar = coloresAvatar.getOrElse(indiceColor) { Primario }

    val nombre = usuario?.nombre?.ifBlank { "Usuario" } ?: "Usuario"
    val correo = usuario?.correo ?: ""
    val rol = usuario?.rolNombre?.takeIf { it.isNotBlank() }
        ?: RolUsuario.desdeId(sesionPrefs.leerRol())?.name
        ?: "ASEGURADO"

    val countSinAsignar = badgeSinAsignar ?: 0
    val countEstados = badgeCambiosEstado ?: 0
    val countCuentas = badgeSolicitudesCuenta ?: 0
    val countTodosLiq = badgeCasosLiquidador ?: 0
    val countActivosLiq = badgeActivosLiquidador ?: 0
    val countPendientesLiq = badgePendientesLiquidador ?: 0

    val opcionesNavegacion = when (rol) {
        "ASEGURADO" -> listOf(
            OpcionMenuLateral("inicio", "Historial de siniestros", Icons.Default.History, onClick = onIrInicioAsegurado),
            OpcionMenuLateral("crear_siniestro", "Reportar siniestro", Icons.Default.AddCircleOutline, onClick = onCrearSiniestro),
            OpcionMenuLateral("consulta", "Consultar siniestro", Icons.Default.Search, onClick = onConsultarSiniestro),
            OpcionMenuLateral("editar_perfil", "Editar perfil", Icons.Default.Edit, onClick = onEditarPerfil)
        )
        "LIQUIDADOR" -> listOf(
            OpcionMenuLateral(
                ruta = "liquidador_inicio",
                etiqueta = "Inicio",
                icono = Icons.Default.Home,
                onClick = onIrPanelPrincipal
            ),
            OpcionMenuLateral(
                ruta = "liquidador_todos",
                etiqueta = "Todos mis casos",
                icono = Icons.AutoMirrored.Filled.Assignment,
                badge = countTodosLiq,
                colorBadge = Primario,
                onClick = onIrTodosCasosLiquidador ?: onIrPanelPrincipal
            ),
            OpcionMenuLateral(
                ruta = "liquidador_activos",
                etiqueta = "En evaluación y activos",
                icono = Icons.Default.Schedule,
                badge = countActivosLiq,
                colorBadge = Color(0xFFD97706),
                onClick = onIrActivosLiquidador ?: onIrPanelPrincipal
            ),
            OpcionMenuLateral(
                ruta = "liquidador_pendientes",
                etiqueta = "Pendientes de docs.",
                icono = Icons.Default.Warning,
                badge = countPendientesLiq,
                colorBadge = Color(0xFFDC2626),
                onClick = onIrPendientesLiquidador ?: onIrPanelPrincipal
            ),
            OpcionMenuLateral(
                ruta = "liquidador_cerrados",
                etiqueta = "Casos cerrados",
                icono = Icons.Default.CheckCircle,
                onClick = onIrCerradosLiquidador ?: onIrPanelPrincipal
            ),
            OpcionMenuLateral(
                ruta = "editar_perfil_staff",
                etiqueta = "Editar perfil",
                icono = Icons.Default.Edit,
                onClick = onEditarPerfil
            )
        )
        "ANALISTA" -> listOf(
            OpcionMenuLateral(
                ruta = "analista_inicio",
                etiqueta = "Inicio",
                icono = Icons.Default.Home,
                onClick = onIrPanelPrincipal
            ),
            OpcionMenuLateral(
                ruta = "analista_siniestros",
                etiqueta = "Gestión de siniestros",
                icono = Icons.AutoMirrored.Filled.Assignment,
                badge = countSinAsignar,
                colorBadge = Color(0xFFD97706),
                onClick = onIrSiniestrosAnalista
            ),
            OpcionMenuLateral(
                ruta = "analista_estados",
                etiqueta = "Cambios de estado",
                icono = Icons.Default.SwapHoriz,
                badge = countEstados,
                colorBadge = Primario,
                onClick = onIrCambiosEstadoAnalista
            ),
            OpcionMenuLateral(
                ruta = "analista_cuentas",
                etiqueta = "Solicitudes de cuenta",
                icono = Icons.Default.HowToReg,
                badge = countCuentas,
                colorBadge = Color(0xFF15803D),
                onClick = onIrSolicitudesCuentaAnalista
            ),
            OpcionMenuLateral(
                ruta = "editar_perfil_staff",
                etiqueta = "Editar perfil",
                icono = Icons.Default.Edit,
                onClick = onEditarPerfil
            )
        )
        else -> emptyList()
    }

    val coloresItemMenu = NavigationDrawerItemDefaults.colors(
        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.primary
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        modifier = modifier,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface
            ) {
                Column(modifier = Modifier.padding(Dimens.espacioGrande)) {
                    Box {
                        AvatarUsuario(
                            nombre = nombre,
                            colorFondo = colorAvatar,
                            foto = foto,
                            tamano = 72.dp,
                            modifier = Modifier.clickable { mostrarEditarAvatar = true }
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Primario)
                                .clickable { mostrarEditarAvatar = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.CameraAlt,
                                contentDescription = "Editar foto",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = correo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    ) {
                        Text(
                            text = rol,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                HorizontalDivider()
                Spacer(modifier = Modifier.height(8.dp))

                opcionesNavegacion.forEach { opcion ->
                    val seleccionada = rutaActual == opcion.ruta
                    NavigationDrawerItem(
                        label = {
                            Text(
                                text = opcion.etiqueta,
                                fontWeight = if (seleccionada) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        icon = { Icon(opcion.icono, contentDescription = null) },
                        badge = if (opcion.badge > 0) {
                            {
                                Badge(
                                    containerColor = opcion.colorBadge,
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = opcion.badge.toString(),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        } else null,
                        selected = seleccionada,
                        colors = coloresItemMenu,
                        onClick = {
                            scope.launch { drawerState.close() }
                            if (!seleccionada) {
                                opcion.onClick()
                            }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.DarkMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Modo oscuro",
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Switch(
                        checked = AjustesTema.oscuro,
                        onCheckedChange = { AjustesTema.cambiar(contexto, it) }
                    )
                }

                val enEditarPerfil = rutaActual == "editar_perfil" || rutaActual == "editar_perfil_staff"
                NavigationDrawerItem(
                    label = { Text("Cambiar contraseña") },
                    icon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    selected = false,
                    colors = coloresItemMenu,
                    onClick = {
                        scope.launch { drawerState.close() }
                        if (!enEditarPerfil) {
                            onEditarPerfil()
                        }
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                NavigationDrawerItem(
                    label = { Text("Cerrar sesión", color = MaterialTheme.colorScheme.error) },
                    icon = {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                    },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        mostrarConfirmarSalida = true
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        }
    ) {
        Scaffold(
            contentWindowInsets = WindowInsets(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    windowInsets = WindowInsets(),
                    title = { Text(titulo, fontWeight = FontWeight.SemiBold) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Abrir menú")
                        }
                    },
                    actions = {
                        accionesExtra()
                        AvatarUsuario(
                            nombre = nombre,
                            colorFondo = colorAvatar,
                            foto = foto,
                            tamano = 36.dp,
                            modifier = Modifier.clickable { scope.launch { drawerState.open() } }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                )
            },
            bottomBar = bottomBar,
            content = contenido
        )
    }

    if (mostrarEditarAvatar) {
        DialogoEditarAvatar(
            idUsuario = idUsuario,
            indiceColor = indiceColor,
            tieneFoto = foto != null,
            avatarStore = avatarStore,
            onCambioGuardado = { version++ },
            onDismiss = { mostrarEditarAvatar = false }
        )
    }

    if (mostrarConfirmarSalida) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmarSalida = false },
            title = { Text("Cerrar sesión") },
            text = { Text("¿Seguro que quieres salir?") },
            confirmButton = {
                TextButton(onClick = {
                    mostrarConfirmarSalida = false
                    sesionPrefs.borrar()
                    SesionUsuario.limpiarSesion()
                    onCerrarSesion()
                }) { Text("Salir") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmarSalida = false }) { Text("Cancelar") }
            }
        )
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/components/MiRegistroTopBar.kt
```kotlin
package cl.duocuc.miregistro.ui.components


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duocuc.miregistro.model.Usuario
import cl.duocuc.miregistro.ui.theme.Primario

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MiRegistroTopBar(
    titulo: String = "MiRegistro",
    usuario: Usuario?,
    mostrarVolver: Boolean = false,
    onVolver: () -> Unit = {},
    onVerMisSiniestros: () -> Unit = {},
    onEditarPerfil: () -> Unit = {},
    onCerrarSesion: () -> Unit = {}
) {
    var menuAbierto by remember { mutableStateOf(false) }

    val iniciales = remember(usuario?.nombre) {
        val partes = usuario?.nombre?.trim()?.split(" ")?.filter { it.isNotBlank() }.orEmpty()
        when {
            partes.size >= 2 -> "${partes[0].first()}${partes[1].first()}".uppercase()
            partes.size == 1 -> partes[0].take(2).uppercase()
            else -> "US"
        }
    }

    val primerNombre = remember(usuario?.nombre) {
        usuario?.nombre?.trim()?.split(" ")?.firstOrNull() ?: "Perfil"
    }

    TopAppBar(
        title = {
            Text(
                text = titulo,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White
            )
        },
        navigationIcon = {
            if (mostrarVolver) {
                IconButton(onClick = onVolver) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Volver",
                        tint = Color.White
                    )
                }
            }
        },
        actions = {
            Box(modifier = Modifier.padding(end = 8.dp)) {
                // Botón píldora con iniciales y nombre
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .clickable { menuAbierto = true }
                        .padding(start = 6.dp, end = 10.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = iniciales,
                            color = Primario,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = primerNombre,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Opciones de perfil",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Menú desplegable de usuario
                DropdownMenu(
                    expanded = menuAbierto,
                    onDismissRequest = { menuAbierto = false },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = Color.White
                ) {
                    // Cabecera con datos del usuario
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = usuario?.nombre ?: "Usuario",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF1C1B22)
                        )
                        Text(
                            text = usuario?.correo ?: "",
                            fontSize = 12.sp,
                            color = Color(0xFF5F6368)
                        )
                    }

                    HorizontalDivider()

                    DropdownMenuItem(
                        text = { Text("Mis siniestros", fontWeight = FontWeight.Medium) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.List,
                                contentDescription = null,
                                tint = Primario
                            )
                        },
                        onClick = {
                            menuAbierto = false
                            onVerMisSiniestros()
                        }
                    )

                    DropdownMenuItem(
                        text = { Text("Editar perfil", fontWeight = FontWeight.Medium) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                tint = Primario
                            )
                        },
                        onClick = {
                            menuAbierto = false
                            onEditarPerfil()
                        }
                    )

                    HorizontalDivider()

                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "Cerrar sesión",
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.ExitToApp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                        },
                        onClick = {
                            menuAbierto = false
                            onCerrarSesion()
                        }
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Primario,
            titleContentColor = Color.White
        )
    )
}
```

## app/src/main/java/cl/duocuc/miregistro/ui/components/SelectorPreguntaSeguridad.kt
```kotlin
package cl.duocuc.miregistro.ui.components



import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duocuc.miregistro.R

val AzulPrincipal = Color(0xFF1565C0)
val AzulOscuro = Color(0xFF0D47A1)
val AzulFondoSuave = Color(0xFFF3F8FF)

val BANCO_PREGUNTAS_SEGURIDAD = listOf(
    "¿Cuál es el nombre de tu primera mascota?",
    "¿En qué ciudad naciste?",
    "¿Cuál es tu película favorita?",
    "¿Cuál es el nombre de tu colegio básico?",
    "¿Cuál es tu comida favorita?",
    "¿Cuál es el segundo nombre de tu madre?"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BloquePreguntaSeguridad(
    numeroPregunta: Int,
    preguntaSeleccionada: String,
    preguntasExcluidas: List<String>,
    onPreguntaSelected: (String) -> Unit,
    respuesta: String,
    onRespuestaChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }
    val opcionesDisponibles = BANCO_PREGUNTAS_SEGURIDAD.filter { it !in preguntasExcluidas }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Pregunta de seguridad $numeroPregunta",
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            color = AzulPrincipal,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        ExposedDropdownMenuBox(
            expanded = expandido,
            onExpandedChange = { expandido = !expandido },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = preguntaSeleccionada,
                onValueChange = {},
                readOnly = true,
                placeholder = { Text("Selecciona una pregunta...") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido)
                },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AzulPrincipal,
                    unfocusedBorderColor = AzulPrincipal.copy(alpha = 0.5f),
                    focusedTrailingIconColor = AzulPrincipal,
                    unfocusedTrailingIconColor = AzulPrincipal
                ),
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expandido,
                onDismissRequest = { expandido = false },
                containerColor = Color.White
            ) {
                opcionesDisponibles.forEach { opcion ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = opcion,
                                color = Color(0xFF1C1B1F)
                            )
                        },
                        onClick = {
                            onPreguntaSelected(opcion)
                            expandido = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        CampoTexto(
            valor = respuesta,
            onValorCambia = onRespuestaChange,
            etiqueta = "Respuesta $numeroPregunta",
            icono = R.drawable.ic_candado
        )
    }
}
```

## app/src/main/java/cl/duocuc/miregistro/ui/components/TarjetaEstadistica.kt
```kotlin
package cl.duocuc.miregistro.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duocuc.miregistro.ui.styles.EstilosTarjeta
import cl.duocuc.miregistro.ui.theme.Dimens
import cl.duocuc.miregistro.ui.theme.MiRegistroTheme

// =====================================================================
//  TarjetaEstadistica.kt  —  Número grande + etiqueta (ej. "128 Seguidores").
//  Se usa dentro de una Row con Modifier.weight(1f) para que las tres
//  tarjetas midan lo mismo (como flex: 1 en CSS).
// =====================================================================

@Composable
fun TarjetaEstadistica(
    valor: String,
    etiqueta: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = EstilosTarjeta.forma,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Dimens.espacioMedio),
            horizontalAlignment = Alignment.CenterHorizontally // text-align: center
        ) {
            Text(
                text = valor,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TarjetaEstadisticaPreview() {
    MiRegistroTheme {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TarjetaEstadistica("128", "Seguidores", Modifier.weight(1f))
            TarjetaEstadistica("96", "Siguiendo", Modifier.weight(1f))
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/components/TarjetaSeccion.kt
```kotlin
package cl.duocuc.miregistro.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duocuc.miregistro.ui.styles.EstilosTarjeta
import cl.duocuc.miregistro.ui.theme.Dimens
import cl.duocuc.miregistro.ui.theme.MiRegistroTheme

// =====================================================================
//  TarjetaSeccion.kt  —  CONTENEDOR CARD CON TÍTULO + "SLOT"
//  ---------------------------------------------------------------------
//  Card = contenedor Material con fondo, esquinas redondeadas y sombra
//         (en la web: un <div class="tarjeta">).
//
//  Este componente recibe su contenido como PARÁMETRO:
//      contenido: @Composable ColumnScope.() -> Unit
//  Eso se llama "slot": quien lo usa decide qué va adentro:
//      TarjetaSeccion(titulo = "Datos") {
//          CampoTexto(...)
//          CampoTexto(...)
//      }
//  "ColumnScope" significa que lo de adentro se ordena en una Column.
// =====================================================================

@Composable
fun TarjetaSeccion(
    titulo: String,
    modifier: Modifier = Modifier,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = EstilosTarjeta.forma,
        colors = EstilosTarjeta.colores(),
        elevation = EstilosTarjeta.elevacion()
    ) {
        Column(
            modifier = Modifier.padding(Dimens.espacioMedio),
            verticalArrangement = Arrangement.spacedBy(Dimens.espacioChico) // gap entre hijos
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            contenido()   // <- aquí se dibuja lo que venga entre llaves
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TarjetaSeccionPreview() {
    MiRegistroTheme {
        TarjetaSeccion(titulo = "Sobre mí", modifier = Modifier.padding(16.dp)) {
            Text("Cualquier contenido puede ir aquí dentro.")
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/navigation/AppNavigation.kt
```kotlin
package cl.duocuc.miregistro.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.data.remote.aSiniestro
import cl.duocuc.miregistro.data.repository.LiquidadorRepository
import cl.duocuc.miregistro.model.Siniestro
import cl.duocuc.miregistro.ui.screens.AdjuntarEvidenciaScreen
import cl.duocuc.miregistro.ui.screens.CambiarClaveTemporalScreen
import cl.duocuc.miregistro.ui.screens.ConsultaSiniestroScreen
import cl.duocuc.miregistro.ui.screens.CrearSiniestroScreen
import cl.duocuc.miregistro.ui.screens.DetalleSiniestroScreen
import cl.duocuc.miregistro.ui.screens.EditarPerfilScreen
import cl.duocuc.miregistro.ui.screens.EditarPerfilStaffScreen
import cl.duocuc.miregistro.ui.screens.InicioAseguradoScreen
import cl.duocuc.miregistro.ui.screens.LoginScreen
import cl.duocuc.miregistro.ui.screens.NuevaContrasenaScreen
import cl.duocuc.miregistro.ui.screens.PanelAdminScreen
import cl.duocuc.miregistro.ui.screens.PanelAnalistaScreen
import cl.duocuc.miregistro.ui.screens.PanelLiquidadorScreen
import cl.duocuc.miregistro.ui.screens.RecuperarClaveScreen
import cl.duocuc.miregistro.ui.screens.RegistroScreen
import cl.duocuc.miregistro.ui.screens.SiniestroCerradoScreen

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    var bienvenidaMostrada by rememberSaveable { mutableStateOf(false) }

    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = modifier
    ) {

        composable("registro") {
            RegistroScreen(
                onRegistroExitoso = {
                    navController.navigate("login") {
                        popUpTo("registro") { inclusive = true }
                    }
                },
                onNavegarLogin = { navController.navigate("login") }
            )
        }

        composable("login") {
            LoginScreen(
                onLoginExitoso = { usuario ->
                    bienvenidaMostrada = false
                    val destino = when {
                        usuario.claveTemporal -> "cambiar_clave_temporal"
                        usuario.rolNombre == "ADMIN" -> "admin"
                        usuario.rolNombre == "LIQUIDADOR" -> "panel/${usuario.id}"
                        usuario.rolNombre == "ANALISTA" -> "analista/${usuario.id}"
                        usuario.rolNombre == "ASEGURADO" -> "consulta/${usuario.id}"
                        else -> "home_temporal"
                    }
                    navController.navigate(destino) {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavegarRecuperar = { navController.navigate("recuperar_clave") },
                onNavegarRegistro = { navController.navigate("registro") }
            )
        }

        composable("cambiar_clave_temporal") {
            CambiarClaveTemporalScreen(
                onClaveActualizada = {
                    val usuario = SesionUsuario.usuarioActual
                    val destino = when (usuario?.rolNombre) {
                        "ADMIN" -> "admin"
                        "LIQUIDADOR" -> "panel/${usuario.id}"
                        "ANALISTA" -> "analista/${usuario.id}"
                        "ASEGURADO" -> "consulta/${usuario.id}"
                        else -> "login"
                    }
                    navController.navigate(destino) {
                        popUpTo("cambiar_clave_temporal") { inclusive = true }
                    }
                }
            )
        }

        composable("admin") {
            PanelAdminScreen(
                onCerrarSesion = {
                    bienvenidaMostrada = false
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable("recuperar_clave") {
            RecuperarClaveScreen(
                onVolver = { navController.popBackStack() },
                onRecuperarExitoso = { resetToken ->
                    val tokenCodificado = Uri.encode(resetToken)
                    navController.navigate("nueva_contrasena/$tokenCodificado") {
                        popUpTo("recuperar_clave") { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "nueva_contrasena/{resetToken}",
            arguments = listOf(navArgument("resetToken") { type = NavType.StringType })
        ) { entry ->
            val resetToken = Uri.decode(entry.arguments?.getString("resetToken") ?: "")
            NuevaContrasenaScreen(
                resetToken = resetToken,
                onContrasenaActualizada = {
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "panel/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            PanelLiquidadorScreen(
                idLiquidador = id,
                onEditarPerfil = { idUsuario ->
                    navController.navigate("editar_perfil_staff/$idUsuario") {
                        launchSingleTop = true
                    }
                },
                onCerrarSesion = {
                    bienvenidaMostrada = false
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "analista/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            PanelAnalistaScreen(
                idAnalista = id,
                onEditarPerfil = { idUsuario ->
                    navController.navigate("editar_perfil_staff/$idUsuario") {
                        launchSingleTop = true
                    }
                },
                onCerrarSesion = {
                    bienvenidaMostrada = false
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "editar_perfil_staff/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val idUsuario = entry.arguments?.getLong("id") ?: 0L
            EditarPerfilStaffScreen(
                idUsuario = idUsuario,
                onVolver = { navController.popBackStack() },
                onCerrarSesion = {
                    bienvenidaMostrada = false
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "consulta/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val idUsuario = entry.arguments?.getLong("id") ?: 0L
            ConsultaSiniestroScreen(
                idUsuario = idUsuario,
                mostrarBienvenida = !bienvenidaMostrada,
                onBienvenidaMostrada = { bienvenidaMostrada = true },
                onSiniestroEncontrado = { numero ->
                    navController.navigate("estado/$numero/$idUsuario")
                },
                onVerMisSiniestros = {
                    navController.navigate("inicio/$idUsuario") {
                        launchSingleTop = true
                    }
                },
                onCrearSiniestro = {
                    navController.navigate("crear_siniestro/$idUsuario") {
                        launchSingleTop = true
                    }
                },
                onEditarPerfil = {
                    navController.navigate("editar_perfil/$idUsuario") {
                        launchSingleTop = true
                    }
                },
                onCerrarSesion = {
                    bienvenidaMostrada = false
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "crear_siniestro/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val idUsuario = entry.arguments?.getLong("id") ?: 0L
            CrearSiniestroScreen(
                idUsuario = idUsuario,
                onVolver = { navController.popBackStack() },
                onSiniestroCreado = { numero ->
                    navController.navigate("estado/$numero/$idUsuario") {
                        popUpTo("crear_siniestro/$idUsuario") { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "editar_perfil/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val idUsuario = entry.arguments?.getLong("id") ?: 0L
            EditarPerfilScreen(
                idUsuario = idUsuario,
                onVolver = { navController.popBackStack() },
                onVerMisSiniestros = {
                    navController.navigate("inicio/$idUsuario") {
                        launchSingleTop = true
                    }
                },
                onConsultarSiniestro = {
                    navController.navigate("consulta/$idUsuario") {
                        launchSingleTop = true
                    }
                },
                onCerrarSesion = {
                    bienvenidaMostrada = false
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "inicio/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            InicioAseguradoScreen(
                idUsuario = id,
                onCrearSiniestro = {
                    navController.navigate("crear_siniestro/$id") {
                        launchSingleTop = true
                    }
                },
                onConsultarSiniestro = {
                    navController.navigate("consulta/$id") {
                        launchSingleTop = true
                    }
                },
                onEditarPerfil = {
                    navController.navigate("editar_perfil/$id") {
                        launchSingleTop = true
                    }
                },
                onAdjuntarDocumento = { numero ->
                    navController.navigate("evidencia/$numero")
                },
                onVerDetalle = { numero ->
                    navController.navigate("estado/$numero/$id")
                },
                onCerrarSesion = {
                    bienvenidaMostrada = false
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = "estado/{numero}/{id}",
            arguments = listOf(
                navArgument("numero") { type = NavType.StringType },
                navArgument("id") { type = NavType.LongType }
            )
        ) { entry ->
            val numeroIngresado = entry.arguments?.getString("numero") ?: ""
            val idUsuario = entry.arguments?.getLong("id") ?: 0L
            val contexto = LocalContext.current
            val token = remember {
                SesionPreferencias(contexto).leerToken().ifBlank { SesionUsuario.token }
            }
            val repository = remember { LiquidadorRepository() }

            var cargando by remember { mutableStateOf(true) }
            var siniestroReal by remember { mutableStateOf<Siniestro?>(null) }

            LaunchedEffect(numeroIngresado, idUsuario, token) {
                cargando = true
                runCatching { repository.detalleSiniestroAsegurado(token, numeroIngresado) }
                    .onSuccess { det ->
                        siniestroReal = if (det.idAsegurado == 0L || det.idAsegurado == idUsuario) {
                            det.aSiniestro()
                        } else {
                            null
                        }
                    }
                    .onFailure {
                        siniestroReal = null
                    }
                cargando = false
            }

            when {
                cargando -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                siniestroReal != null -> {
                    val siniestro = siniestroReal!!
                    if (
                        siniestro.etapaNombre.equals("Cerrado", ignoreCase = true) ||
                        siniestro.etapaNombre.equals("Rechazado", ignoreCase = true)
                    ) {
                        SiniestroCerradoScreen(
                            siniestro = siniestro,
                            onVolver = { navController.popBackStack() }
                        )
                    } else {
                        DetalleSiniestroScreen(
                            siniestro = siniestro,
                            onVolver = { navController.popBackStack() },
                            onAdjuntarEvidencia = {
                                navController.navigate("evidencia/${siniestro.numero}")
                            }
                        )
                    }
                }
                else -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Siniestro no encontrado o acceso denegado", fontWeight = FontWeight.Bold)
                            TextButton(onClick = { navController.popBackStack() }) {
                                Text("Volver al buscador")
                            }
                        }
                    }
                }
            }
        }

        composable("evidencia/{numero}") { entry ->
            val numero = entry.arguments?.getString("numero") ?: ""
            AdjuntarEvidenciaScreen(
                numeroSiniestro = numero,
                onVolver = { navController.popBackStack() }
            )
        }

        composable("home_temporal") {
            PlaceholderPantalla("Rol no reconocido") {}
        }
    }
}

@Composable
fun PlaceholderPantalla(titulo: String, onClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        TextButton(onClick = onClick) { Text(text = titulo) }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/screens/AdjuntarEvidenciaScreen.kt
```kotlin
package cl.duocuc.miregistro.ui.screens

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.data.repository.LiquidadorRepository
import cl.duocuc.miregistro.model.Documento
import kotlinx.coroutines.launch
import java.io.File

data class ArchivoSeleccionado(
    val uri: Uri,
    val nombre: String,
    val esImagen: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdjuntarEvidenciaScreen(
    numeroSiniestro: String,
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    val contentResolver = context.contentResolver
    val scope = rememberCoroutineScope()
    val repository = remember { LiquidadorRepository() }
    val token = remember {
        SesionPreferencias(context).leerToken().ifBlank { SesionUsuario.token }
    }

    val archivosSeleccionados = remember { mutableStateListOf<ArchivoSeleccionado>() }
    var documentosPendientes by remember { mutableStateOf<List<Documento>>(emptyList()) }
    var uriFotoTemporal by remember { mutableStateOf<Uri?>(null) }
    var nombreFotoTemporal by remember { mutableStateOf("") }
    var enviando by remember { mutableStateOf(false) }
    var guardadoExitoso by remember { mutableStateOf(false) }

    LaunchedEffect(numeroSiniestro, token) {
        if (token.isNotBlank()) {
            runCatching { repository.detalleSiniestro(token, numeroSiniestro) }
                .onSuccess { detalle ->
                    documentosPendientes = detalle.documentos.filter { !it.recibido }
                }
        }
    }

    val camaraAltaResLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { exito ->
        val uri = uriFotoTemporal
        if (exito && uri != null) {
            archivosSeleccionados.add(
                ArchivoSeleccionado(
                    uri = uri,
                    nombre = nombreFotoTemporal.ifBlank { "foto_${System.currentTimeMillis()}.jpg" },
                    esImagen = true
                )
            )
        }
    }

    fun abrirCamaraAltaResolucion() {
        try {
            val carpeta = File(context.cacheDir, "camara").apply { mkdirs() }
            val nombre = "evidencia_${numeroSiniestro}_${System.currentTimeMillis()}.jpg"
            val archivo = File(carpeta, nombre)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                archivo
            )
            uriFotoTemporal = uri
            nombreFotoTemporal = nombre
            camaraAltaResLauncher.launch(uri)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                context,
                "No se encontró una app de cámara disponible en el dispositivo",
                Toast.LENGTH_LONG
            ).show()
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "No se pudo iniciar la cámara",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val permisoCamaraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            abrirCamaraAltaResolucion()
        } else {
            Toast.makeText(
                context,
                "Debes conceder permiso de cámara para tomar fotografías",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val galeriaMultiLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        uris.forEach { uri ->
            var nombre = "foto_galeria_${System.currentTimeMillis()}.jpg"
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx != -1) nombre = cursor.getString(idx)
                }
            }
            archivosSeleccionados.add(ArchivoSeleccionado(uri = uri, nombre = nombre, esImagen = true))
        }
    }

    val docMultiLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        uris.forEach { uri ->
            var nombre = "documento_${System.currentTimeMillis()}"
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx != -1) nombre = cursor.getString(idx)
                }
            }
            val esImg = nombre.endsWith(".jpg", true) ||
                nombre.endsWith(".png", true) ||
                nombre.endsWith(".jpeg", true)
            archivosSeleccionados.add(ArchivoSeleccionado(uri = uri, nombre = nombre, esImagen = esImg))
        }
    }

    val colorPrincipal = MaterialTheme.colorScheme.primary

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Adjuntar Evidencia", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Siniestro: $numeroSiniestro",
                color = colorPrincipal,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Sube fotografías (Cámara/Galería) o documentos (PDF, Word) para agilizar tu caso.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                if (archivosSeleccionados.isEmpty()) {
                    Text("No hay archivos seleccionados", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        items(archivosSeleccionados) { archivo ->
                            Card(
                                modifier = Modifier.size(120.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    if (archivo.esImagen) {
                                        val bitmapUri = remember(archivo.uri) {
                                            try {
                                                val opts = BitmapFactory.Options().apply { inSampleSize = 4 }
                                                contentResolver.openInputStream(archivo.uri)?.use { stream ->
                                                    BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
                                                }
                                            } catch (_: Exception) {
                                                null
                                            }
                                        }
                                        if (bitmapUri != null) {
                                            Image(
                                                bitmap = bitmapUri,
                                                contentDescription = null,
                                                modifier = Modifier.size(70.dp).clip(RoundedCornerShape(6.dp)),
                                                contentScale = ContentScale.Crop
                                            )
                                        } else {
                                            Icon(
                                                Icons.Filled.Image,
                                                contentDescription = null,
                                                tint = colorPrincipal,
                                                modifier = Modifier.size(36.dp)
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.Description,
                                            contentDescription = null,
                                            tint = colorPrincipal,
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = archivo.nombre,
                                        fontSize = 9.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        val tienePermiso = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (tienePermiso) {
                            abrirCamaraAltaResolucion()
                        } else {
                            permisoCamaraLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) { Text("Cámara", fontSize = 11.sp) }

                OutlinedButton(
                    onClick = {
                        galeriaMultiLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) { Text("Galería", fontSize = 11.sp) }

                OutlinedButton(
                    onClick = { docMultiLauncher.launch(arrayOf("*/*")) },
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) { Text("Archivo", fontSize = 11.sp) }
            }

            Spacer(Modifier.weight(1f))

            if (guardadoExitoso) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFDCFCE7)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF15803D))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Evidencias enviadas correctamente",
                            color = Color(0xFF15803D),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Button(
                    onClick = {
                        enviando = true
                        scope.launch {
                            if (token.isNotBlank() && documentosPendientes.isNotEmpty()) {
                                documentosPendientes.forEach { doc ->
                                    if (doc.id > 0L) {
                                        runCatching {
                                            repository.marcarDocumentoRecibido(token, numeroSiniestro, doc.id)
                                        }
                                    }
                                }
                            }
                            enviando = false
                            guardadoExitoso = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    enabled = archivosSeleccionados.isNotEmpty() && !enviando,
                    colors = ButtonDefaults.buttonColors(containerColor = colorPrincipal)
                ) {
                    Text(
                        text = if (enviando) "Enviando..." else "Enviar evidencias (${archivosSeleccionados.size})",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/screens/CambiarClaveTemporalScreen.kt
```kotlin
package cl.duocuc.miregistro.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duocuc.miregistro.data.AuthRepository
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.ui.components.BotonPrincipal
import cl.duocuc.miregistro.ui.components.CampoContrasena
import cl.duocuc.miregistro.ui.components.EncabezadoEmpresa
import cl.duocuc.miregistro.ui.theme.Dimens
import kotlinx.coroutines.launch

@Composable
fun CambiarClaveTemporalScreen(
    onClaveActualizada: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { AuthRepository() }
    val token = remember {
        SesionPreferencias(context).leerToken().ifBlank { SesionUsuario.token }
    }

    var claveTemporal by remember { mutableStateOf("") }
    var nuevaClave by remember { mutableStateOf("") }
    var confirmarClave by remember { mutableStateOf("") }
    var visActual by remember { mutableStateOf(false) }
    var visNueva by remember { mutableStateOf(false) }
    var visConfirmar by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        EncabezadoEmpresa()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.espacioPantalla)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = Dimens.elevacionTarjeta)
            ) {
                Column(
                    modifier = Modifier.padding(Dimens.espacioGrande),
                    verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Actualiza tu contraseña temporal",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Por seguridad, debes definir una contraseña definitiva antes de ingresar a tu panel.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    CampoContrasena(
                        valor = claveTemporal,
                        onValorCambia = {
                            claveTemporal = it
                            error = null
                        },
                        etiqueta = "Contraseña temporal actual",
                        visible = visActual,
                        onAlternarVisible = { visActual = !visActual }
                    )

                    CampoContrasena(
                        valor = nuevaClave,
                        onValorCambia = {
                            nuevaClave = it
                            error = null
                        },
                        etiqueta = "Nueva contraseña",
                        visible = visNueva,
                        onAlternarVisible = { visNueva = !visNueva }
                    )

                    CampoContrasena(
                        valor = confirmarClave,
                        onValorCambia = {
                            confirmarClave = it
                            error = null
                        },
                        etiqueta = "Confirmar nueva contraseña",
                        visible = visConfirmar,
                        onAlternarVisible = { visConfirmar = !visConfirmar }
                    )

                    error?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    BotonPrincipal(
                        texto = "Guardar contraseña",
                        habilitado = !cargando,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (claveTemporal.isBlank() || nuevaClave.isBlank() || confirmarClave.isBlank()) {
                                error = "Completa todos los campos"
                                return@BotonPrincipal
                            }
                            if (nuevaClave != confirmarClave) {
                                error = "Las contraseñas nuevas no coinciden"
                                return@BotonPrincipal
                            }
                            cargando = true
                            scope.launch {
                                runCatching {
                                    repo.cambiarContrasena(token, claveTemporal, nuevaClave)
                                }.onSuccess {
                                    cargando = false
                                    SesionUsuario.usuarioActual = SesionUsuario.usuarioActual?.copy(claveTemporal = false)
                                    Toast.makeText(context, "Contraseña actualizada correctamente", Toast.LENGTH_SHORT).show()
                                    onClaveActualizada()
                                }.onFailure { err ->
                                    cargando = false
                                    error = err.message ?: "No se pudo actualizar la contraseña"
                                }
                            }
                        }
                    )

                    if (cargando) {
                        CircularProgressIndicator(modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/screens/ConsultaSiniestroScreen.kt
```kotlin
package cl.duocuc.miregistro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duocuc.miregistro.data.AuthRepository
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.data.remote.aSiniestroAsegurado
import cl.duocuc.miregistro.data.repository.LiquidadorRepository
import cl.duocuc.miregistro.model.ResumenAsegurado
import cl.duocuc.miregistro.model.SiniestroAsegurado
import cl.duocuc.miregistro.ui.components.ContenedorConMenuLateral
import cl.duocuc.miregistro.viewmodel.ConsultaSiniestroViewModel
import kotlinx.coroutines.launch

private val ColorEnProceso = Color(0xFFFFB74D)
private val ColorEnProcesoTexto = Color(0xFFE65100)
private val ColorCerrado = Color(0xFF81C784)
private val ColorCerradoTexto = Color(0xFF1B5E20)
private val ColorIndigoSuave = Color(0xFF3949AB)

@Composable
fun ConsultaSiniestroScreen(
    idUsuario: Long,
    mostrarBienvenida: Boolean = false,
    onBienvenidaMostrada: () -> Unit = {},
    onSiniestroEncontrado: (String) -> Unit,
    onVerMisSiniestros: () -> Unit = {},
    onCrearSiniestro: () -> Unit = {},
    onEditarPerfil: () -> Unit = {},
    onCerrarSesion: () -> Unit = {},
    viewModel: ConsultaSiniestroViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sesionPrefs = remember { SesionPreferencias(context) }
    val token = remember { sesionPrefs.leerToken().ifBlank { SesionUsuario.token } }
    val liquidadorRepository = remember { LiquidadorRepository() }
    val authRepository = remember { AuthRepository() }

    var usuario by remember(idUsuario) {
        mutableStateOf(SesionUsuario.usuarioActual ?: sesionPrefs.leerUsuario())
    }
    var resumen by remember { mutableStateOf(ResumenAsegurado(0, 0, 0)) }
    var misSiniestros by remember { mutableStateOf<List<SiniestroAsegurado>>(emptyList()) }
    var errorBusqueda by remember { mutableStateOf<String?>(null) }
    var buscando by remember { mutableStateOf(false) }

    LaunchedEffect(idUsuario, token) {
        if (token.isBlank()) return@LaunchedEffect
        if (usuario == null) {
            runCatching { authRepository.obtenerPerfilActual(token) }
                .onSuccess { usuario = it }
        }
        runCatching { liquidadorRepository.listarSiniestrosAsegurado(token) }
            .onSuccess { propios ->
                val cerrados = propios.count {
                    it.estado.equals("Cerrado", ignoreCase = true) ||
                    it.estado.equals("Rechazado", ignoreCase = true)
                }
                resumen = ResumenAsegurado(
                    total = propios.size,
                    enProceso = propios.size - cerrados,
                    completados = cerrados
                )
                misSiniestros = propios.take(3).map { it.aSiniestroAsegurado() }
            }
    }

    val ui by viewModel.ui.collectAsState()

    fun ejecutarBusquedaAsegurado() {
        val codigo = ui.numero.trim().uppercase()
        if (codigo.isBlank()) {
            errorBusqueda = "Ingresa un código de siniestro"
            return
        }
        errorBusqueda = null
        buscando = true
        scope.launch {
            runCatching { liquidadorRepository.detalleSiniestroAsegurado(token, codigo) }
                .onSuccess { detalle ->
                    buscando = false
                    onSiniestroEncontrado(detalle.numero)
                }
                .onFailure { err ->
                    buscando = false
                    errorBusqueda = err.message ?: "Siniestro no encontrado"
                }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (mostrarBienvenida) {
                onBienvenidaMostrada()
            }
        }
    }

    val cerrarSesionLimpio = {
        if (mostrarBienvenida) {
            onBienvenidaMostrada()
        }
        onCerrarSesion()
    }

    ContenedorConMenuLateral(
        idUsuario = idUsuario,
        titulo = "Consultar siniestro",
        rutaActual = "consulta",
        onIrInicioAsegurado = onVerMisSiniestros,
        onCrearSiniestro = onCrearSiniestro,
        onEditarPerfil = onEditarPerfil,
        onCerrarSesion = cerrarSesionLimpio
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            listOf(Color(0xFF1565C0), Color(0xFF1E88E5))
                        ),
                        shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 22.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Consulta tu Siniestro",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Ingresa tu código de seguimiento para revisar el estado en tiempo real.",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.9f),
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PildoraResumenConsulta(
                            etiqueta = "Total",
                            valor = resumen.total,
                            colorAcento = Color.White.copy(alpha = 0.22f),
                            modifier = Modifier.weight(1f)
                        )
                        PildoraResumenConsulta(
                            etiqueta = "En proceso",
                            valor = resumen.enProceso,
                            colorAcento = ColorEnProceso.copy(alpha = 0.30f),
                            modifier = Modifier.weight(1f)
                        )
                        PildoraResumenConsulta(
                            etiqueta = "Cerrados",
                            valor = resumen.completados,
                            colorAcento = ColorCerrado.copy(alpha = 0.30f),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Código de seguimiento",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        )

                        val mensajeErrorVisible = errorBusqueda ?: ui.error
                        OutlinedTextField(
                            value = ui.numero,
                            onValueChange = {
                                if (errorBusqueda != null) errorBusqueda = null
                                viewModel.onNumeroChange(it)
                            },
                            placeholder = {
                                Text(
                                    text = "Ej: SIN-26-008942",
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            },
                            textStyle = LocalTextStyle.current.copy(
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            isError = mensajeErrorVisible != null,
                            supportingText = {
                                mensajeErrorVisible?.let {
                                    Text(text = it, color = MaterialTheme.colorScheme.error)
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            ),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Search
                            ),
                            keyboardActions = KeyboardActions(onSearch = { ejecutarBusquedaAsegurado() }),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = { ejecutarBusquedaAsegurado() },
                            enabled = !buscando,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Icon(Icons.Filled.Search, contentDescription = null)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = if (buscando) "Buscando..." else "Buscar siniestro",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = ColorIndigoSuave,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Acceso rápido a tus casos",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        if (misSiniestros.isEmpty()) {
                            Text(
                                text = "Aún no tienes siniestros asociados a tu cuenta.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            misSiniestros.forEachIndexed { index, item ->
                                if (index > 0) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                }
                                val esCerrado = item.estado.equals("Cerrado", ignoreCase = true) ||
                                    item.estado.equals("Rechazado", ignoreCase = true)
                                val fondoEstado = if (esCerrado) ColorCerrado.copy(alpha = 0.22f) else ColorEnProceso.copy(alpha = 0.22f)
                                val textoEstado = if (esCerrado) ColorCerradoTexto else ColorEnProcesoTexto

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSiniestroEncontrado(item.numero) }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.numero,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = item.tipo,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = fondoEstado
                                            ) {
                                                Text(
                                                    text = item.estado,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = textoEstado,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Ver detalle",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = onCrearSiniestro,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.AddCircleOutline, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Reportar nuevo siniestro", fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = onVerMisSiniestros,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.List, contentDescription = null, tint = ColorIndigoSuave)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ver todos mis siniestros", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    if (mostrarBienvenida && usuario != null) {
        AlertDialog(
            onDismissRequest = onBienvenidaMostrada,
            title = {
                Text(
                    text = "Bienvenido, ${usuario?.nombre.orEmpty()}",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("Puedes buscar un siniestro por su código o reportar uno nuevo desde aquí o desde el menú superior.")
            },
            confirmButton = {
                TextButton(onClick = onBienvenidaMostrada) {
                    Text("Continuar", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun PildoraResumenConsulta(
    etiqueta: String,
    valor: Int,
    colorAcento: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = colorAcento,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = valor.toString(),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = etiqueta,
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.92f)
            )
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/screens/CrearSiniestroScreen.kt
```kotlin
package cl.duocuc.miregistro.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.data.repository.LiquidadorRepository
import cl.duocuc.miregistro.ui.theme.Dimens
import cl.duocuc.miregistro.ui.theme.Exito
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val TIPOS_SINIESTRO = listOf(
    "Daño vehicular",
    "Robo total",
    "Robo parcial",
    "Daño a propiedad",
    "Responsabilidad civil",
    "Otro"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearSiniestroScreen(
    idUsuario: Long,
    onVolver: () -> Unit,
    onSiniestroCreado: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sesionPrefs = remember { SesionPreferencias(context) }
    val token = remember { sesionPrefs.leerToken().ifBlank { SesionUsuario.token } }
    val liquidadorRepository = remember { LiquidadorRepository() }

    val formatoFecha = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    var tipo by remember { mutableStateOf(TIPOS_SINIESTRO.first()) }
    var menuTipoExpandido by remember { mutableStateOf(false) }
    var fechaSiniestro by remember { mutableStateOf(formatoFecha.format(Date())) }
    var patenteOReferencia by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var enviando by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf<String?>(null) }
    var numeroSiniestroCreado by remember { mutableStateOf<String?>(null) }

    fun abrirSelectorFecha() {
        val cal = Calendar.getInstance()
        val dialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                cal.set(year, month, dayOfMonth)
                fechaSiniestro = formatoFecha.format(cal.time)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.maxDate = System.currentTimeMillis()
        dialog.show()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Reportar siniestro", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(Dimens.espacioPantalla),
            verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = Dimens.elevacionTarjeta)
            ) {
                Column(
                    modifier = Modifier.padding(Dimens.espacioGrande),
                    verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio)
                ) {
                    Text(
                        text = "Nuevo reporte de siniestro",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Tu solicitud quedará en estado Pendiente hasta que un analista revise los antecedentes y asigne un liquidador.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    ExposedDropdownMenuBox(
                        expanded = menuTipoExpandido,
                        onExpandedChange = { menuTipoExpandido = !menuTipoExpandido }
                    ) {
                        OutlinedTextField(
                            value = tipo,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tipo de siniestro") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuTipoExpandido)
                            },
                            shape = RoundedCornerShape(Dimens.radioCampo),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = menuTipoExpandido,
                            onDismissRequest = { menuTipoExpandido = false }
                        ) {
                            TIPOS_SINIESTRO.forEach { opcion ->
                                DropdownMenuItem(
                                    text = { Text(opcion) },
                                    onClick = {
                                        tipo = opcion
                                        menuTipoExpandido = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = fechaSiniestro,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Fecha de ocurrencia") },
                        trailingIcon = {
                            IconButton(onClick = { abrirSelectorFecha() }) {
                                Icon(Icons.Default.CalendarToday, contentDescription = "Seleccionar fecha")
                            }
                        },
                        shape = RoundedCornerShape(Dimens.radioCampo),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { abrirSelectorFecha() }
                    )

                    OutlinedTextField(
                        value = patenteOReferencia,
                        onValueChange = { patenteOReferencia = it.uppercase() },
                        label = { Text("Patente o referencia (opcional)") },
                        placeholder = { Text("Ej: ABCD12") },
                        singleLine = true,
                        shape = RoundedCornerShape(Dimens.radioCampo),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = descripcion,
                        onValueChange = {
                            descripcion = it
                            if (mensajeError != null) mensajeError = null
                        },
                        label = { Text("Descripción de lo ocurrido") },
                        placeholder = { Text("Indica qué sucedió, lugar aproximado y daños visibles...") },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(Dimens.radioCampo),
                        modifier = Modifier.fillMaxWidth()
                    )

                    mensajeError?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Button(
                        onClick = {
                            val descLimpia = descripcion.trim()
                            when {
                                token.isBlank() -> {
                                    mensajeError = "No se pudo validar tu sesión. Vuelve a iniciar sesión."
                                }
                                tipo.isBlank() -> {
                                    mensajeError = "Selecciona el tipo de siniestro."
                                }
                                descLimpia.length < 10 -> {
                                    mensajeError = "Ingresa una descripción más detallada (mínimo 10 caracteres)."
                                }
                                else -> {
                                    mensajeError = null
                                    enviando = true
                                    val detalleFinal = if (patenteOReferencia.isNotBlank()) {
                                        "[Ref: ${patenteOReferencia.trim()}] $descLimpia"
                                    } else {
                                        descLimpia
                                    }
                                    scope.launch {
                                        runCatching {
                                            liquidadorRepository.crearSiniestroAsegurado(
                                                token = token,
                                                tipo = tipo,
                                                descripcion = detalleFinal,
                                                fechaSiniestro = fechaSiniestro
                                            )
                                        }.onSuccess { creado ->
                                            enviando = false
                                            numeroSiniestroCreado = creado.numero
                                        }.onFailure { err ->
                                            enviando = false
                                            mensajeError = err.message ?: "No se pudo enviar la solicitud de siniestro."
                                        }
                                    }
                                }
                            }
                        },
                        enabled = !enviando,
                        shape = RoundedCornerShape(Dimens.radioBoton),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Dimens.alturaBoton)
                    ) {
                        if (enviando) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Enviando solicitud...")
                        } else {
                            Icon(Icons.Default.ReportProblem, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Enviar solicitud de siniestro", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }
    }

    numeroSiniestroCreado?.let { numero ->
        AlertDialog(
            onDismissRequest = {
                numeroSiniestroCreado = null
                onSiniestroCreado(numero)
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Exito,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text("Solicitud enviada", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Tu reporte quedó en estado Pendiente. Debes esperar a que un analista revise y confirme los datos para asignar un liquidador."
                    )
                    Text(
                        text = "Código de seguimiento: $numero",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        numeroSiniestroCreado = null
                        onSiniestroCreado(numero)
                    }
                ) {
                    Text("Ver seguimiento", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        numeroSiniestroCreado = null
                        onVolver()
                    }
                ) {
                    Text("Volver")
                }
            }
        )
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/screens/DetalleSiniestroPanel.kt
```kotlin
package cl.duocuc.miregistro.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duocuc.miregistro.data.AjustesTema
import cl.duocuc.miregistro.model.DetalleSiniestro
import cl.duocuc.miregistro.model.estadosPermitidosDesde
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleSiniestroPanel(
    d: DetalleSiniestro,
    estadoSolicitado: String? = null,
    mensaje: String?,
    onGuardarEstado: (String) -> Unit,
    onEnviarComentario: (String) -> Unit,
    onSolicitarDocumento: (String) -> Unit
) {
    var estado by remember(d.numero, d.estado) { mutableStateOf(d.estado) }
    var comentario by remember(d.numero, d.comentario) { mutableStateOf(d.comentario) }
    var expandido by remember { mutableStateOf(false) }
    var errorComentario by remember { mutableStateOf(false) }
    var mensajeExitoComentario by remember(d.numero) { mutableStateOf(false) }

    val estadosPermitidos = remember(d.estado) {
        estadosPermitidosDesde(d.estado)
    }
    val estaCerrado = d.estado.equals("Cerrado", ignoreCase = true)
    val tieneSolicitudPendiente = !estadoSolicitado.isNullOrBlank()
    val bloqueoEstado = estaCerrado || tieneSolicitudPendiente

    val colorPrincipal = MaterialTheme.colorScheme.primary
    val colorVerde = if (AjustesTema.oscuro) Color(0xFF4ADE80) else Color(0xFF15803D)
    val colorNaranja = if (AjustesTema.oscuro) Color(0xFFFBBF24) else Color(0xFFD97706)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Detalle del siniestro",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = d.numero,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = colorPrincipal
            )
            Text(
                text = buildString {
                    append(d.cliente)
                    if (d.placa.isNotBlank()) append("  ·  Placa ${d.placa}")
                    if (d.tipo.isNotBlank()) append("  ·  ${d.tipo}")
                },
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (tieneSolicitudPendiente) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = if (AjustesTema.oscuro) Color(0xFF78350F) else Color(0xFFFEF3C7),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(10.dp)
                ) {
                    Text(
                        text = "Cambio a \"$estadoSolicitado\" pendiente de aprobación por un analista.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (AjustesTema.oscuro) Color(0xFFFDE68A) else Color(0xFF92400E)
                    )
                }
            }

            Text(
                text = "Estado actual",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            ExposedDropdownMenuBox(
                expanded = expandido && !bloqueoEstado,
                onExpandedChange = { if (!bloqueoEstado) expandido = it }
            ) {
                OutlinedTextField(
                    value = estado,
                    onValueChange = {},
                    readOnly = true,
                    enabled = !bloqueoEstado,
                    trailingIcon = {
                        if (bloqueoEstado) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            ExposedDropdownMenuDefaults.TrailingIcon(expandido)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colorPrincipal,
                        unfocusedBorderColor = colorPrincipal.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandido && !bloqueoEstado,
                    onDismissRequest = { expandido = false },
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    estadosPermitidos.forEach { e ->
                        DropdownMenuItem(
                            text = { Text(e, color = MaterialTheme.colorScheme.onSurface) },
                            onClick = {
                                estado = e
                                expandido = false
                            }
                        )
                    }
                }
            }

            Text(
                text = when {
                    estaCerrado -> "Este siniestro está cerrado y no admite cambios de estado."
                    tieneSolicitudPendiente -> "Debes esperar la respuesta del analista antes de solicitar otro cambio."
                    else -> "Selecciona la siguiente etapa para actualizar el estado en el sistema."
                },
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = { onGuardarEstado(estado) },
                enabled = !bloqueoEstado && estado != d.estado,
                modifier = Modifier.fillMaxWidth().height(44.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorPrincipal)
            ) {
                Text("Actualizar estado", fontWeight = FontWeight.Bold)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            Text(
                text = "Documentos del caso",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (d.documentos.isEmpty()) {
                Text(
                    text = "Sin documentos solicitados aún.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                d.documentos.forEach { doc ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (doc.recibido) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                            contentDescription = null,
                            tint = if (doc.recibido) colorVerde else colorNaranja,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (doc.recibido) doc.nombre else "Falta documento: ${doc.nombre}",
                            color = if (doc.recibido) colorVerde else colorNaranja,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Text(
                text = "Evidencias adjuntas por el asegurado",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (d.evidencias.isEmpty()) {
                Text(
                    text = "No se han adjuntado fotos ni evidencias aún.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    items(d.evidencias) { ev ->
                        if (ev.esImagen) {
                            val bitmap = remember(ev.urlArchivo) {
                                val ruta = Uri.parse(ev.urlArchivo).path
                                if (!ruta.isNullOrBlank() && File(ruta).exists()) {
                                    BitmapFactory.decodeFile(ruta)?.asImageBitmap()
                                } else {
                                    null
                                }
                            }
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap,
                                    contentDescription = ev.nombre,
                                    modifier = Modifier.size(90.dp).clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Card(
                                    modifier = Modifier.size(90.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize().padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Image,
                                            contentDescription = "Imagen",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = ev.nombre,
                                            fontSize = 10.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        } else {
                            Card(
                                modifier = Modifier.size(90.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Default.Description,
                                        contentDescription = "Documento",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = ev.nombre,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "Comentario para el usuario",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedTextField(
                value = comentario,
                onValueChange = {
                    comentario = it
                    if (it.isNotBlank()) errorComentario = false
                },
                minLines = 3,
                isError = errorComentario,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorPrincipal,
                    unfocusedBorderColor = colorPrincipal.copy(alpha = 0.6f)
                ),
                supportingText = {
                    if (errorComentario) {
                        Text("El comentario no puede estar vacío para enviarlo", color = MaterialTheme.colorScheme.error)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        if (comentario.isBlank()) {
                            errorComentario = true
                        } else {
                            errorComentario = false
                            onEnviarComentario(comentario)
                            mensajeExitoComentario = true
                        }
                    },
                    border = BorderStroke(1.dp, colorPrincipal),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colorPrincipal),
                    modifier = Modifier.weight(1f)
                ) { Text("Enviar comentario", fontSize = 12.sp) }

                OutlinedButton(
                    onClick = { onSolicitarDocumento("Presupuesto de reparación") },
                    border = BorderStroke(1.dp, colorPrincipal),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colorPrincipal),
                    modifier = Modifier.weight(1f)
                ) { Text("Solicitar documento", fontSize = 12.sp) }
            }

            if (mensajeExitoComentario || mensaje != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = if (AjustesTema.oscuro) Color(0xFF14532D) else Color(0xFFDCFCE7),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = colorVerde, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = mensaje ?: "Guardado correctamente",
                            color = colorVerde,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/screens/DetalleSiniestroScreen.kt
```kotlin
package cl.duocuc.miregistro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duocuc.miregistro.R
import cl.duocuc.miregistro.model.Siniestro

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleSiniestroScreen(
    siniestro: Siniestro,
    onVolver: () -> Unit,
    onAdjuntarEvidencia: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorFondo = MaterialTheme.colorScheme.background
    val colorTextPrincipal = MaterialTheme.colorScheme.onBackground
    val colorTextSecundario = MaterialTheme.colorScheme.onSurfaceVariant

    val colorActual = colorResource(id = R.color.estado_actual)
    val colorCompletado = colorResource(id = R.color.estado_completado)
    val colorPendiente = colorResource(id = R.color.estado_pendiente)
    val colorLinea = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Detalle del siniestro",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = colorTextPrincipal,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver", tint = colorTextPrincipal, modifier = Modifier.size(20.dp))
                    }
                },
                actions = {
                    Spacer(modifier = Modifier.width(48.dp))
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colorFondo)
            )
        },
        containerColor = colorFondo
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = siniestro.numero,
                            fontSize = 20.sp,
                            color = colorTextPrincipal,
                            fontWeight = FontWeight.Bold
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(colorResource(id = R.color.insignia_evaluacion_fondo))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = siniestro.etapaNombre.uppercase(),
                                color = colorResource(id = R.color.insignia_evaluacion_texto),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Cliente / Asegurado", fontSize = 11.sp, color = colorTextSecundario)
                            Text(siniestro.aseguradoNombre, fontSize = 14.sp, color = colorTextPrincipal, fontWeight = FontWeight.Medium)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Vehículo / Tipo", fontSize = 11.sp, color = colorTextSecundario)
                            Text(siniestro.tipoSiniestro, fontSize = 14.sp, color = colorTextPrincipal, fontWeight = FontWeight.Medium)
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp), color = colorFondo)

                    Text(
                        text = "Última actualización · ${siniestro.fechaUltimaActualizacion}",
                        fontSize = 11.sp,
                        color = colorTextSecundario
                    )

                    if (siniestro.comentario.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp).padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Observación del liquidador:",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = siniestro.comentario,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Seguimiento del caso", fontSize = 18.sp, color = colorTextPrincipal, fontWeight = FontWeight.Bold)
                Text("Consulta el avance de tu siniestro en tiempo real", fontSize = 12.sp, color = colorTextSecundario)

                Spacer(modifier = Modifier.height(16.dp))

                val etapas = listOf(
                    Pair("Recibido", "Reporte registrado correctamente"),
                    Pair("En evaluación", "Nuestro equipo está analizando tu caso"),
                    Pair("En liquidación", "Pendiente de revisión y aprobación"),
                    Pair("Cerrado", "Te notificaremos cuando el caso finalice")
                )

                etapas.forEachIndexed { index, etapa ->
                    val idEtapaFila = index + 1L
                    val estaCompletado = idEtapaFila < siniestro.idEtapa || (idEtapaFila == 4L && siniestro.idEtapa == 4L)
                    val esActual = idEtapaFila == siniestro.idEtapa && idEtapaFila != 4L

                    val colorPunto = when {
                        estaCompletado -> colorCompletado
                        esActual -> colorActual
                        else -> colorPendiente
                    }

                    val textoEstado = when {
                        estaCompletado -> siniestro.fechaUltimaActualizacion
                        esActual -> "Estado actual"
                        idEtapaFila == siniestro.idEtapa + 1 -> "Próximo hito"
                        else -> "Pendiente"
                    }

                    val textoDescripcion = if (idEtapaFila == 4L && siniestro.idEtapa == 4L) {
                        "El caso ha sido cerrado y resuelto exitosamente"
                    } else {
                        etapa.second
                    }

                    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(32.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(colorPunto),
                                contentAlignment = Alignment.Center
                            ) {
                                if (estaCompletado) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                } else if (esActual) {
                                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color.White))
                                }
                            }
                            if (index < etapas.size - 1) {
                                Box(modifier = Modifier.width(2.dp).weight(1f).background(colorLinea))
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f).padding(bottom = 28.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = etapa.first,
                                    fontSize = 14.sp,
                                    fontWeight = if (esActual || estaCompletado) FontWeight.Bold else FontWeight.Normal,
                                    color = if (esActual || estaCompletado) colorTextPrincipal else colorTextSecundario
                                )
                                Text(
                                    text = textoEstado,
                                    fontSize = 10.sp,
                                    color = colorPunto,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(text = textoDescripcion, fontSize = 12.sp, color = colorTextSecundario)
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "¿Tienes documentación adicional?",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorTextPrincipal
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Adjunta fotos o archivos para agilizar la evaluación.",
                            fontSize = 11.sp,
                            color = colorTextSecundario,
                            lineHeight = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = onAdjuntarEvidencia,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Adjuntar\nevidencia", fontSize = 10.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}
```

## app/src/main/java/cl/duocuc/miregistro/ui/screens/EditarPerfilScreen.kt
```kotlin
package cl.duocuc.miregistro.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duocuc.miregistro.data.AuthRepository
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.ui.components.BotonPrincipal
import cl.duocuc.miregistro.ui.components.CampoContrasena
import cl.duocuc.miregistro.ui.components.ContenedorConMenuLateral
import cl.duocuc.miregistro.ui.theme.Exito
import kotlinx.coroutines.launch

@Composable
fun EditarPerfilScreen(
    idUsuario: Long,
    onVolver: () -> Unit,
    onVerMisSiniestros: () -> Unit,
    onConsultarSiniestro: () -> Unit = {},
    onCerrarSesion: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sesionPrefs = remember { SesionPreferencias(context) }
    val authRepository = remember { AuthRepository() }
    val token = remember { sesionPrefs.leerToken().ifBlank { SesionUsuario.token } }

    var usuario by remember(idUsuario) {
        mutableStateOf(SesionUsuario.usuarioActual ?: sesionPrefs.leerUsuario())
    }

    LaunchedEffect(idUsuario, token) {
        if (token.isNotBlank()) {
            runCatching { authRepository.obtenerPerfilActual(token) }
                .onSuccess { cargado ->
                    usuario = cargado
                    sesionPrefs.guardarUsuario(cargado, token)
                }
        }
    }

    var claveActual by remember { mutableStateOf("") }
    var claveNueva by remember { mutableStateOf("") }
    var claveConfirmar by remember { mutableStateOf("") }
    var visibleActual by remember { mutableStateOf(false) }
    var visibleNueva by remember { mutableStateOf(false) }
    var visibleConfirmar by remember { mutableStateOf(false) }

    var cargando by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf<String?>(null) }
    var mensajeExito by remember { mutableStateOf<String?>(null) }

    ContenedorConMenuLateral(
        idUsuario = idUsuario,
        titulo = "Mi perfil",
        rutaActual = "editar_perfil",
        onIrInicioAsegurado = onVerMisSiniestros,
        onConsultarSiniestro = onConsultarSiniestro,
        onCerrarSesion = onCerrarSesion
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Datos de la cuenta",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        ) {
                            Text(
                                text = usuario?.rolNombre ?: "ASEGURADO",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "Nombre: ${usuario?.nombre ?: "-"}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "RUT: ${usuario?.rut ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Correo: ${usuario?.correo ?: "-"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "Cambiar contraseña",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    CampoContrasena(
                        valor = claveActual,
                        onValorCambia = {
                            claveActual = it
                            mensajeError = null
                            mensajeExito = null
                        },
                        etiqueta = "Contraseña actual",
                        visible = visibleActual,
                        onAlternarVisible = { visibleActual = !visibleActual }
                    )

                    CampoContrasena(
                        valor = claveNueva,
                        onValorCambia = {
                            claveNueva = it
                            mensajeError = null
                            mensajeExito = null
                        },
                        etiqueta = "Nueva contraseña",
                        visible = visibleNueva,
                        onAlternarVisible = { visibleNueva = !visibleNueva }
                    )

                    CampoContrasena(
                        valor = claveConfirmar,
                        onValorCambia = {
                            claveConfirmar = it
                            mensajeError = null
                            mensajeExito = null
                        },
                        etiqueta = "Confirmar nueva contraseña",
                        visible = visibleConfirmar,
                        onAlternarVisible = { visibleConfirmar = !visibleConfirmar }
                    )

                    mensajeError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    mensajeExito?.let {
                        Text(
                            text = it,
                            color = Exito,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    BotonPrincipal(
                        texto = "Actualizar contraseña",
                        habilitado = !cargando,
                        onClick = {
                            if (claveActual.isBlank()) {
                                mensajeError = "Ingresa tu contraseña actual"
                                return@BotonPrincipal
                            }

                            if (claveNueva != claveConfirmar) {
                                mensajeError = "Las contraseñas nuevas no coinciden"
                                return@BotonPrincipal
                            }

                            val esValida = claveNueva.length >= 8 &&
                                claveNueva.any { it.isUpperCase() } &&
                                claveNueva.any { it.isDigit() } &&
                                claveNueva.any { !it.isLetterOrDigit() }

                            if (!esValida) {
                                mensajeError = "La nueva contraseña debe tener 8 caracteres, 1 mayúscula, 1 número y 1 símbolo"
                                return@BotonPrincipal
                            }

                            cargando = true
                            scope.launch {
                                runCatching {
                                    authRepository.cambiarContrasena(token, claveActual, claveNueva)
                                }.onSuccess { msg ->
                                    cargando = false
                                    claveActual = ""
                                    claveNueva = ""
                                    claveConfirmar = ""
                                    mensajeError = null
                                    mensajeExito = msg.ifBlank { "Contraseña actualizada correctamente" }
                                }.onFailure { err ->
                                    cargando = false
                                    mensajeError = err.message ?: "No se pudo actualizar la contraseña"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (cargando) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    }
                }
            }
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/screens/EditarPerfilStaffScreen.kt
```kotlin
package cl.duocuc.miregistro.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duocuc.miregistro.data.AuthRepository
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.ui.components.BotonPrincipal
import cl.duocuc.miregistro.ui.components.CampoContrasena
import cl.duocuc.miregistro.ui.components.ContenedorConMenuLateral
import cl.duocuc.miregistro.ui.theme.Dimens
import kotlinx.coroutines.launch

private fun esClaveStaffValida(password: String): Boolean =
    password.length >= 8 &&
        password.any { it.isUpperCase() } &&
        password.any { it.isDigit() } &&
        password.any { !it.isLetterOrDigit() }

@Composable
fun EditarPerfilStaffScreen(
    idUsuario: Long,
    onVolver: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sesionPrefs = remember { SesionPreferencias(context) }
    val authRepository = remember { AuthRepository() }
    val token = remember { sesionPrefs.leerToken().ifBlank { SesionUsuario.token } }

    var usuario by remember(idUsuario) {
        mutableStateOf(SesionUsuario.usuarioActual ?: sesionPrefs.leerUsuario())
    }

    var claveActual by remember { mutableStateOf("") }
    var claveNueva by remember { mutableStateOf("") }
    var claveConfirmar by remember { mutableStateOf("") }
    var visibleActual by remember { mutableStateOf(false) }
    var visibleNueva by remember { mutableStateOf(false) }
    var visibleConfirmar by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var errorClave by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(idUsuario, token) {
        if (token.isNotBlank()) {
            runCatching { authRepository.obtenerPerfilActual(token) }
                .onSuccess { cargado ->
                    usuario = cargado
                    sesionPrefs.guardarUsuario(cargado, token)
                }
        }
    }

    ContenedorConMenuLateral(
        idUsuario = idUsuario,
        titulo = "Mi perfil",
        rutaActual = "editar_perfil_staff",
        onIrPanelPrincipal = onVolver,
        onCerrarSesion = onCerrarSesion
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(Dimens.espacioPantalla),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = Dimens.elevacionTarjeta)
            ) {
                Column(
                    modifier = Modifier.padding(Dimens.espacioGrande),
                    verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Datos personales",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        ) {
                            Text(
                                text = usuario?.rolNombre ?: "PERSONAL",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = "Nombre: ${usuario?.nombre ?: "-"}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "RUT: ${usuario?.rut ?: "-"}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Correo: ${usuario?.correo ?: "-"}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = Dimens.elevacionTarjeta)
            ) {
                Column(
                    modifier = Modifier.padding(Dimens.espacioGrande),
                    verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio)
                ) {
                    Text(
                        text = "Cambiar contraseña",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    HorizontalDivider()

                    CampoContrasena(
                        valor = claveActual,
                        onValorCambia = {
                            claveActual = it
                            errorClave = null
                        },
                        etiqueta = "Contraseña actual",
                        visible = visibleActual,
                        onAlternarVisible = { visibleActual = !visibleActual }
                    )

                    CampoContrasena(
                        valor = claveNueva,
                        onValorCambia = {
                            claveNueva = it
                            errorClave = null
                        },
                        etiqueta = "Nueva contraseña",
                        visible = visibleNueva,
                        onAlternarVisible = { visibleNueva = !visibleNueva }
                    )

                    CampoContrasena(
                        valor = claveConfirmar,
                        onValorCambia = {
                            claveConfirmar = it
                            errorClave = null
                        },
                        etiqueta = "Confirmar nueva contraseña",
                        visible = visibleConfirmar,
                        onAlternarVisible = { visibleConfirmar = !visibleConfirmar }
                    )

                    errorClave?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    BotonPrincipal(
                        texto = "Actualizar contraseña",
                        habilitado = !cargando,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            when {
                                claveActual.isBlank() || claveNueva.isBlank() || claveConfirmar.isBlank() ->
                                    errorClave = "Completa todos los campos de contraseña"
                                claveNueva != claveConfirmar ->
                                    errorClave = "Las contraseñas nuevas no coinciden"
                                !esClaveStaffValida(claveNueva) ->
                                    errorClave = "Debe tener al menos 8 caracteres, 1 mayúscula, 1 número y 1 carácter especial"
                                else -> {
                                    cargando = true
                                    scope.launch {
                                        runCatching {
                                            authRepository.cambiarContrasena(token, claveActual, claveNueva)
                                        }.onSuccess { msg ->
                                            cargando = false
                                            claveActual = ""
                                            claveNueva = ""
                                            claveConfirmar = ""
                                            Toast.makeText(
                                                context,
                                                msg.ifBlank { "Contraseña actualizada" },
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }.onFailure { err ->
                                            cargando = false
                                            errorClave = err.message ?: "No se pudo actualizar la contraseña"
                                        }
                                    }
                                }
                            }
                        }
                    )

                    if (cargando) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/screens/InicioAseguradoScreen.kt
```kotlin
package cl.duocuc.miregistro.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duocuc.miregistro.data.AuthRepository
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.data.remote.aSiniestroAsegurado
import cl.duocuc.miregistro.data.repository.LiquidadorRepository
import cl.duocuc.miregistro.model.AlertaDocumento
import cl.duocuc.miregistro.model.FiltroSiniestro
import cl.duocuc.miregistro.model.ResumenAsegurado
import cl.duocuc.miregistro.model.SiniestroAsegurado
import cl.duocuc.miregistro.ui.components.BotonPrincipal
import cl.duocuc.miregistro.ui.components.ContenedorConMenuLateral
import cl.duocuc.miregistro.ui.components.HojaAlertasLiquidador
import cl.duocuc.miregistro.ui.components.TarjetaResumen
import cl.duocuc.miregistro.ui.theme.Acento
import cl.duocuc.miregistro.ui.theme.Dimens
import cl.duocuc.miregistro.ui.theme.Exito

@Composable
fun InicioAseguradoScreen(
    idUsuario: Long,
    onConsultarSiniestro: () -> Unit,
    onAdjuntarDocumento: (String) -> Unit,
    onVerDetalle: (String) -> Unit,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
    onCrearSiniestro: () -> Unit = {},
    onEditarPerfil: () -> Unit = {}
) {
    val contexto = LocalContext.current
    val sesionPrefs = remember { SesionPreferencias(contexto) }
    val token = remember { sesionPrefs.leerToken().ifBlank { SesionUsuario.token } }
    val liquidadorRepository = remember { LiquidadorRepository() }
    val authRepository = remember { AuthRepository() }

    var recarga by remember { mutableIntStateOf(0) }
    var cargando by remember { mutableStateOf(true) }
    var filtro by remember { mutableStateOf(FiltroSiniestro.TODOS) }
    var mostrarAlertas by remember { mutableStateOf(false) }

    var usuario by remember(idUsuario) {
        mutableStateOf(SesionUsuario.usuarioActual ?: sesionPrefs.leerUsuario())
    }
    var todosSiniestros by remember { mutableStateOf<List<SiniestroAsegurado>>(emptyList()) }
    var alertas by remember { mutableStateOf<List<AlertaDocumento>>(emptyList()) }

    LaunchedEffect(idUsuario, token, recarga) {
        if (token.isBlank()) {
            cargando = false
            return@LaunchedEffect
        }
        cargando = true
        if (usuario == null) {
            runCatching { authRepository.obtenerPerfilActual(token) }
                .onSuccess { usuario = it }
        }
        runCatching { liquidadorRepository.listarSiniestrosAsegurado(token) }
            .onSuccess { lista ->
                todosSiniestros = lista.map { it.aSiniestroAsegurado() }

                val alertasEncontradas = mutableListOf<AlertaDocumento>()
                lista.filter {
                    !it.estado.equals("Cerrado", ignoreCase = true) &&
                    !it.estado.equals("Rechazado", ignoreCase = true)
                }.forEach { s ->
                    runCatching { liquidadorRepository.detalleSiniestroAsegurado(token, s.numero) }
                        .onSuccess { det ->
                            det.documentos.filter { !it.recibido }.forEach { doc ->
                                alertasEncontradas.add(AlertaDocumento(det.numero, doc.nombre))
                            }
                        }
                }
                alertas = alertasEncontradas
            }
        cargando = false
    }

    val resumen = remember(todosSiniestros) {
        val cerrados = todosSiniestros.count {
            it.estado.equals("Cerrado", ignoreCase = true) ||
            it.estado.equals("Rechazado", ignoreCase = true)
        }
        ResumenAsegurado(
            total = todosSiniestros.size,
            enProceso = todosSiniestros.size - cerrados,
            completados = cerrados
        )
    }

    val lista = remember(todosSiniestros, filtro) {
        when (filtro) {
            FiltroSiniestro.TODOS -> todosSiniestros
            FiltroSiniestro.EN_PROCESO -> todosSiniestros.filter {
                !it.estado.equals("Cerrado", ignoreCase = true) &&
                !it.estado.equals("Rechazado", ignoreCase = true)
            }
            FiltroSiniestro.COMPLETADOS -> todosSiniestros.filter {
                it.estado.equals("Cerrado", ignoreCase = true) ||
                it.estado.equals("Rechazado", ignoreCase = true)
            }
        }
    }

    val nombre = usuario?.nombre ?: "Usuario"
    val primerNombre = nombre.trim().split(" ").firstOrNull() ?: nombre

    val cerrarSesionLimpio = {
        mostrarAlertas = false
        onCerrarSesion()
    }

    ContenedorConMenuLateral(
        idUsuario = idUsuario,
        titulo = "Mi panel",
        rutaActual = "inicio",
        onCrearSiniestro = onCrearSiniestro,
        onConsultarSiniestro = onConsultarSiniestro,
        onEditarPerfil = onEditarPerfil,
        onCerrarSesion = cerrarSesionLimpio,
        modifier = modifier,
        accionesExtra = {
            IconButton(onClick = { mostrarAlertas = true }) {
                BadgedBox(
                    badge = { if (alertas.isNotEmpty()) Badge { Text(alertas.size.toString()) } }
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = "Alertas")
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.espacioPantalla, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BotonPrincipal(
                    texto = "Reportar nuevo siniestro",
                    onClick = onCrearSiniestro,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = onConsultarSiniestro,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Consultar estado de un siniestro")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.espacioPantalla),
            verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio)
        ) {
            Spacer(modifier = Modifier.height(Dimens.espacioChico))
            Text("Hola, $primerNombre", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
            Text("Este es el resumen de tus siniestros", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            if (alertas.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (alertas.size == 1) "Tienes 1 documento pendiente" else "Tienes ${alertas.size} documentos pendientes",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { mostrarAlertas = true }) { Text("Ver") }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TarjetaResumen(
                    numero = resumen.total,
                    etiqueta = "Total",
                    color = MaterialTheme.colorScheme.onSurface,
                    seleccionada = filtro == FiltroSiniestro.TODOS,
                    onClick = { filtro = FiltroSiniestro.TODOS },
                    modifier = Modifier.weight(1f)
                )
                TarjetaResumen(
                    numero = resumen.enProceso,
                    etiqueta = "En proceso",
                    color = Acento,
                    seleccionada = filtro == FiltroSiniestro.EN_PROCESO,
                    onClick = { filtro = FiltroSiniestro.EN_PROCESO },
                    modifier = Modifier.weight(1f)
                )
                TarjetaResumen(
                    numero = resumen.completados,
                    etiqueta = "Completados",
                    color = Exito,
                    seleccionada = filtro == FiltroSiniestro.COMPLETADOS,
                    onClick = { filtro = FiltroSiniestro.COMPLETADOS },
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = when (filtro) {
                    FiltroSiniestro.TODOS -> "Todos mis siniestros"
                    FiltroSiniestro.EN_PROCESO -> "Siniestros en proceso"
                    FiltroSiniestro.COMPLETADOS -> "Siniestros completados"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            if (cargando) {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (lista.isEmpty()) {
                Text(
                    text = when (filtro) {
                        FiltroSiniestro.COMPLETADOS -> "Aún no tienes siniestros completados"
                        FiltroSiniestro.EN_PROCESO -> "No tienes siniestros en proceso"
                        FiltroSiniestro.TODOS -> "Aún no tienes siniestros registrados"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                lista.forEach { s ->
                    Card(
                        onClick = { onVerDetalle(s.numero) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.elevacionTarjeta)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            val cerrado = s.estado.equals("Cerrado", ignoreCase = true) ||
                                s.estado.equals("Rechazado", ignoreCase = true)
                            Icon(
                                imageVector = if (cerrado) Icons.Default.CheckCircle else Icons.Default.Schedule,
                                contentDescription = null,
                                tint = if (cerrado) Exito else Acento
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.numero, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    "${s.descripcion.ifBlank { s.tipo }} · ${s.fecha}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                s.estado,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (cerrado) Exito else Acento
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(Dimens.espacioChico))
        }
    }

    if (mostrarAlertas) {
        HojaAlertasLiquidador(
            alertas = alertas,
            onDismiss = { mostrarAlertas = false },
            onAdjuntarDocumento = onAdjuntarDocumento
        )
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/screens/LoginScreen.kt
```kotlin
package cl.duocuc.miregistro.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duocuc.miregistro.R
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.model.LoginUiState
import cl.duocuc.miregistro.model.Usuario
import cl.duocuc.miregistro.ui.components.BotonPrincipal
import cl.duocuc.miregistro.ui.components.CampoContrasena
import cl.duocuc.miregistro.ui.components.CampoTexto
import cl.duocuc.miregistro.ui.components.EncabezadoEmpresa
import cl.duocuc.miregistro.ui.theme.Dimens
import cl.duocuc.miregistro.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    onLoginExitoso: (Usuario) -> Unit,
    onNavegarRecuperar: () -> Unit,
    onNavegarRegistro: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel? = null
) {
    val context = LocalContext.current
    val sesion = remember { SesionPreferencias(context) }
    val vm = viewModel ?: viewModel {
        LoginViewModel(
            onGuardarSesion = { id, rolId, token ->
                sesion.guardar(id, rolId, token)
                SesionUsuario.usuarioActual?.let { sesion.guardarUsuario(it, token) }
            }
        )
    }

    val estado by vm.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(estado.usuario) {
        estado.usuario?.let { usuario ->
            sesion.guardarUsuario(usuario, SesionUsuario.token)
            onLoginExitoso(usuario)
            vm.onLoginConsumido()
        }
    }

    LoginContenido(
        estado = estado,
        onCorreoCambia = vm::onCorreoCambia,
        onContrasenaCambia = vm::onContrasenaCambia,
        onAlternarVisibilidad = vm::onAlternarVisibilidad,
        onIngresar = vm::onIngresar,
        onNavegarRecuperar = onNavegarRecuperar,
        onNavegarRegistro = onNavegarRegistro,
        modifier = modifier
    )
}

@Composable
private fun LoginContenido(
    estado: LoginUiState,
    onCorreoCambia: (String) -> Unit,
    onContrasenaCambia: (String) -> Unit,
    onAlternarVisibilidad: () -> Unit,
    onIngresar: () -> Unit,
    onNavegarRecuperar: () -> Unit,
    onNavegarRegistro: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        EncabezadoEmpresa()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.espacioPantalla)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = Dimens.elevacionTarjeta
                )
            ) {
                Column(
                    modifier = Modifier.padding(Dimens.espacioGrande),
                    verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.login_titulo),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = stringResource(R.string.login_subtitulo),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(Dimens.espacioChico))

                    CampoTexto(
                        valor = estado.correo,
                        onValorCambia = onCorreoCambia,
                        etiqueta = stringResource(R.string.login_correo),
                        icono = R.drawable.ic_correo,
                        error = estado.errorCorreo?.let { stringResource(it) },
                        tipoTeclado = KeyboardType.Email
                    )

                    CampoContrasena(
                        valor = estado.contrasena,
                        onValorCambia = onContrasenaCambia,
                        etiqueta = stringResource(R.string.login_contrasena),
                        visible = estado.contrasenaVisible,
                        onAlternarVisible = onAlternarVisibilidad,
                        error = estado.errorContrasena?.let { stringResource(it) }
                    )

                    TextButton(
                        onClick = onNavegarRecuperar,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(
                            text = "¿Olvidaste tu contraseña?",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    estado.mensajeBloqueo?.let { aviso ->
                        Text(
                            text = aviso,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                    }

                    estado.errorGeneral?.let { idMensaje ->
                        Text(
                            text = stringResource(idMensaje),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                    }

                    BotonPrincipal(
                        texto = stringResource(R.string.login_boton),
                        onClick = onIngresar,
                        habilitado = !estado.cargando,
                        modifier = Modifier.fillMaxWidth()
                    )

                    TextButton(
                        onClick = onNavegarRegistro,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "¿No tienes una cuenta? Regístrate",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    if (estado.cargando) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/screens/NuevaContrasenaScreen.kt
```kotlin
package cl.duocuc.miregistro.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import cl.duocuc.miregistro.data.AuthRepository
import cl.duocuc.miregistro.ui.components.BotonPrincipal
import cl.duocuc.miregistro.ui.components.CampoContrasena
import cl.duocuc.miregistro.ui.components.EncabezadoEmpresa
import cl.duocuc.miregistro.ui.theme.Dimens
import kotlinx.coroutines.launch

private fun esContrasenaValida(password: String): Boolean {
    val longitudValida = password.length >= 8
    val tieneMayuscula = password.any { it.isUpperCase() }
    val tieneNumero = password.any { it.isDigit() }
    val tieneEspecial = password.any { !it.isLetterOrDigit() }
    return longitudValida && tieneMayuscula && tieneNumero && tieneEspecial
}

@Composable
fun NuevaContrasenaScreen(
    resetToken: String,
    onContrasenaActualizada: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authRepository = remember { AuthRepository() }

    var nuevaContrasena by remember { mutableStateOf("") }
    var confirmarContrasena by remember { mutableStateOf("") }
    var contrasenaVisible by remember { mutableStateOf(false) }
    var confirmarVisible by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        EncabezadoEmpresa()

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.espacioPantalla),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = Dimens.elevacionTarjeta)
        ) {
            Column(
                modifier = Modifier.padding(Dimens.espacioGrande),
                verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Identidad validada",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Ingresa tu nueva contraseña para completar la recuperación de acceso",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )

                CampoContrasena(
                    valor = nuevaContrasena,
                    onValorCambia = {
                        nuevaContrasena = it
                        mensajeError = null
                    },
                    etiqueta = "Nueva contraseña",
                    visible = contrasenaVisible,
                    onAlternarVisible = { contrasenaVisible = !contrasenaVisible }
                )

                CampoContrasena(
                    valor = confirmarContrasena,
                    onValorCambia = {
                        confirmarContrasena = it
                        mensajeError = null
                    },
                    etiqueta = "Confirmar contraseña",
                    visible = confirmarVisible,
                    onAlternarVisible = { confirmarVisible = !confirmarVisible }
                )

                mensajeError?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                }

                BotonPrincipal(
                    texto = "Actualizar contraseña",
                    habilitado = !cargando,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (nuevaContrasena.isBlank() || confirmarContrasena.isBlank()) {
                            mensajeError = "Ambos campos son obligatorios"
                        } else if (nuevaContrasena != confirmarContrasena) {
                            mensajeError = "Las contraseñas no coinciden"
                        } else if (!esContrasenaValida(nuevaContrasena)) {
                            mensajeError = "La contraseña debe tener al menos 8 caracteres, 1 mayúscula, 1 número y 1 carácter especial"
                        } else {
                            cargando = true
                            mensajeError = null
                            scope.launch {
                                runCatching {
                                    authRepository.nuevaContrasena(resetToken, nuevaContrasena)
                                }.onSuccess { msg ->
                                    cargando = false
                                    Toast.makeText(
                                        context,
                                        msg.ifBlank { "Contraseña actualizada con éxito" },
                                        Toast.LENGTH_LONG
                                    ).show()
                                    onContrasenaActualizada()
                                }.onFailure { err ->
                                    cargando = false
                                    mensajeError = err.message ?: "Error al actualizar la contraseña"
                                }
                            }
                        }
                    }
                )

                if (cargando) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/screens/PanelAdminScreen.kt
```kotlin
package cl.duocuc.miregistro.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duocuc.miregistro.R
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.ui.components.BotonPrincipal
import cl.duocuc.miregistro.ui.components.CampoTexto
import cl.duocuc.miregistro.ui.theme.Dimens
import cl.duocuc.miregistro.viewmodel.PanelAdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PanelAdminScreen(
    onCerrarSesion: () -> Unit,
    viewModel: PanelAdminViewModel = viewModel()
) {
    val context = LocalContext.current
    val sesionPrefs = remember { SesionPreferencias(context) }
    val token = remember { sesionPrefs.leerToken().ifBlank { SesionUsuario.token } }
    val ui by viewModel.ui.collectAsStateWithLifecycle()

    LaunchedEffect(token) {
        viewModel.cargarPersonal(token)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Administración BPO",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = {
                        sesionPrefs.borrar()
                        SesionUsuario.limpiarSesion()
                        onCerrarSesion()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Cerrar sesión"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(Dimens.espacioPantalla),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = Dimens.elevacionTarjeta)
            ) {
                Column(
                    modifier = Modifier.padding(Dimens.espacioGrande),
                    verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio)
                ) {
                    Text(
                        text = "Crear usuario interno",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Text(
                        text = "El sistema generará el correo corporativo (@bposeguros.cl) y enviará la contraseña temporal al correo personal del usuario.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf("LIQUIDADOR", "ANALISTA").forEach { rolOpcion ->
                            FilterChip(
                                selected = ui.rolSeleccionado == rolOpcion,
                                onClick = { viewModel.onRolCambia(rolOpcion) },
                                label = { Text(rolOpcion) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }

                    CampoTexto(
                        valor = ui.nombre,
                        onValorCambia = viewModel::onNombreCambia,
                        etiqueta = "Nombre",
                        icono = R.drawable.ic_persona
                    )

                    CampoTexto(
                        valor = ui.apellido,
                        onValorCambia = viewModel::onApellidoCambia,
                        etiqueta = "Apellido",
                        icono = R.drawable.ic_persona
                    )

                    CampoTexto(
                        valor = ui.rut,
                        onValorCambia = viewModel::onRutCambia,
                        etiqueta = "RUT (ej. 16543210-8)",
                        icono = R.drawable.ic_persona
                    )

                    CampoTexto(
                        valor = ui.correoPersonal,
                        onValorCambia = viewModel::onCorreoPersonalCambia,
                        etiqueta = "Correo personal (ej. usuario@gmail.com)",
                        icono = R.drawable.ic_persona
                    )

                    ui.error?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    BotonPrincipal(
                        texto = "Crear y enviar credenciales",
                        habilitado = !ui.cargando,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { viewModel.crearUsuarioInterno(token) }
                    )

                    if (ui.cargando) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
                    }
                }
            }

            ui.ultimoCreado?.let { creado ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.MarkEmailRead,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Credenciales enviadas por correo (${creado.rol})",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Text("Usuario: ${creado.nombre}", fontSize = 14.sp)
                        Text("Correo corporativo: ${creado.correo}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        if (creado.correoPersonal.isNotBlank()) {
                            Text("Enviado a: ${creado.correoPersonal}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                        Text(
                            text = "La contraseña temporal fue enviada al correo personal del usuario. Al ingresar por primera vez deberá cambiarla.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(Dimens.espacioGrande),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Personal interno registrado (${ui.personalInterno.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    if (ui.personalInterno.isEmpty()) {
                        Text(
                            text = "No hay liquidadores ni analistas cargados.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        ui.personalInterno.forEachIndexed { idx, miembro ->
                            if (idx > 0) HorizontalDivider()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(miembro.nombre, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text(miembro.correo, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                ) {
                                    Text(
                                        text = miembro.rolNombre,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/screens/PanelAnalistaScreen.kt
```kotlin
package cl.duocuc.miregistro.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AssignmentInd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duocuc.miregistro.data.SiniestroAdmin
import cl.duocuc.miregistro.data.SolicitudCambioEstado
import cl.duocuc.miregistro.data.SolicitudRegistro
import cl.duocuc.miregistro.model.Usuario
import cl.duocuc.miregistro.ui.components.ContenedorConMenuLateral
import cl.duocuc.miregistro.ui.theme.Exito
import cl.duocuc.miregistro.ui.theme.Primario
import cl.duocuc.miregistro.viewmodel.FiltroSiniestroAnalista
import cl.duocuc.miregistro.viewmodel.PanelAnalistaViewModel
import cl.duocuc.miregistro.viewmodel.SeccionAnalista

@Composable
fun PanelAnalistaScreen(
    idAnalista: Long,
    onEditarPerfil: (Long) -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: PanelAnalistaViewModel = viewModel()
) {
    val context = LocalContext.current
    val ui by viewModel.ui.collectAsState()

    var siniestroAAsignar by remember { mutableStateOf<SiniestroAdmin?>(null) }
    var mostrarAvisos by remember { mutableStateOf(false) }

    LaunchedEffect(idAnalista) {
        viewModel.cargar(idAnalista)
    }

    LaunchedEffect(ui.eventoToast) {
        ui.eventoToast?.let { mensaje ->
            Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
            viewModel.toastConsumido()
        }
    }

    BackHandler(enabled = ui.seccion != SeccionAnalista.INICIO) {
        viewModel.cambiarSeccion(SeccionAnalista.INICIO)
    }

    ContenedorConMenuLateral(
        idUsuario = idAnalista,
        titulo = ui.seccion.titulo,
        rutaActual = ui.seccion.ruta,
        onIrPanelPrincipal = { viewModel.cambiarSeccion(SeccionAnalista.INICIO) },
        onIrSiniestrosAnalista = { viewModel.cambiarSeccion(SeccionAnalista.SINIESTROS) },
        onIrCambiosEstadoAnalista = { viewModel.cambiarSeccion(SeccionAnalista.ESTADOS) },
        onIrSolicitudesCuentaAnalista = { viewModel.cambiarSeccion(SeccionAnalista.CUENTAS) },
        badgeSinAsignar = ui.sinAsignarCount,
        badgeCambiosEstado = ui.solicitudesEstado.size,
        badgeSolicitudesCuenta = ui.solicitudesPendientes.size,
        onEditarPerfil = { onEditarPerfil(idAnalista) },
        onCerrarSesion = onCerrarSesion,
        accionesExtra = {
            IconButton(onClick = { mostrarAvisos = true }) {
                BadgedBox(
                    badge = {
                        if (ui.totalAvisos > 0) {
                            Badge(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = Color.White
                            ) {
                                Text(
                                    text = ui.totalAvisos.toString(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (ui.totalAvisos > 0) Icons.Default.Notifications else Icons.Default.NotificationsNone,
                        contentDescription = "Notificaciones",
                        tint = if (ui.totalAvisos > 0) Primario else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    ) { innerPadding ->
        if (ui.cargando) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@ContenedorConMenuLateral
        }

        when (ui.seccion) {
            SeccionAnalista.INICIO -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        CabeceraResumenAnalista(
                            totalSiniestros = ui.todosSiniestros.size,
                            sinAsignar = ui.sinAsignarCount,
                            pendientesRevision = ui.totalAvisos
                        )
                    }

                    item {
                        Text(
                            text = "Apartados de gestión",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    item {
                        TarjetaApartadoAnalista(
                            titulo = "Gestión de siniestros",
                            descripcion = "Asigna o reasigna liquidadores a los casos ingresados",
                            icono = Icons.AutoMirrored.Filled.Assignment,
                            colorAcento = Primario,
                            colorFondoSuave = Color(0xFFDBEAFE),
                            etiquetaEstado = if (ui.sinAsignarCount > 0) "${ui.sinAsignarCount} sin asignar" else "Todos asignados",
                            colorEtiquetaTexto = if (ui.sinAsignarCount > 0) Color(0xFFB45309) else Color(0xFF15803D),
                            colorEtiquetaFondo = if (ui.sinAsignarCount > 0) Color(0xFFFEF3C7) else Color(0xFFDCFCE7),
                            onClick = { viewModel.cambiarSeccion(SeccionAnalista.SINIESTROS) }
                        )
                    }

                    item {
                        TarjetaApartadoAnalista(
                            titulo = "Cambios de estado",
                            descripcion = "Evalúa los avances de etapa solicitados por liquidadores",
                            icono = Icons.Default.SwapHoriz,
                            colorAcento = Color(0xFFD97706),
                            colorFondoSuave = Color(0xFFFEF3C7),
                            etiquetaEstado = if (ui.solicitudesEstado.isNotEmpty()) "${ui.solicitudesEstado.size} pendiente(s)" else "Al día",
                            colorEtiquetaTexto = if (ui.solicitudesEstado.isNotEmpty()) Color(0xFFB45309) else Color(0xFF15803D),
                            colorEtiquetaFondo = if (ui.solicitudesEstado.isNotEmpty()) Color(0xFFFEF3C7) else Color(0xFFDCFCE7),
                            onClick = { viewModel.cambiarSeccion(SeccionAnalista.ESTADOS) }
                        )
                    }

                    item {
                        TarjetaApartadoAnalista(
                            titulo = "Solicitudes de cuenta",
                            descripcion = "Aprueba o desaprueba el acceso de nuevos asegurados",
                            icono = Icons.Default.HowToReg,
                            colorAcento = Color(0xFF15803D),
                            colorFondoSuave = Color(0xFFDCFCE7),
                            etiquetaEstado = if (ui.solicitudesPendientes.isNotEmpty()) "${ui.solicitudesPendientes.size} por revisar" else "Al día",
                            colorEtiquetaTexto = if (ui.solicitudesPendientes.isNotEmpty()) Color(0xFF1D4ED8) else Color(0xFF15803D),
                            colorEtiquetaFondo = if (ui.solicitudesPendientes.isNotEmpty()) Color(0xFFDBEAFE) else Color(0xFFDCFCE7),
                            onClick = { viewModel.cambiarSeccion(SeccionAnalista.CUENTAS) }
                        )
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }

            SeccionAnalista.SINIESTROS -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        BarraVolverInicioAnalista(onVolver = { viewModel.cambiarSeccion(SeccionAnalista.INICIO) })
                    }

                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TarjetaResumenAnalista(
                                titulo = "Sin asignar",
                                valor = ui.sinAsignarCount,
                                color = if (ui.sinAsignarCount > 0) Color(0xFFD97706) else Exito,
                                colorFondo = if (ui.sinAsignarCount > 0) Color(0xFFFEF3C7).copy(alpha = 0.45f) else Color(0xFFDCFCE7).copy(alpha = 0.45f),
                                modifier = Modifier.weight(1f)
                            )
                            TarjetaResumenAnalista(
                                titulo = "En gestión",
                                valor = ui.activosCount,
                                color = Primario,
                                colorFondo = Color(0xFFDBEAFE).copy(alpha = 0.55f),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FiltroSiniestroAnalista.entries.forEach { opcion ->
                                FilterChip(
                                    selected = ui.filtroSiniestro == opcion,
                                    onClick = { viewModel.cambiarFiltro(opcion) },
                                    label = { Text(opcion.etiqueta) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                        selectedLabelColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                        }
                    }

                    if (ui.siniestrosFiltrados.isEmpty()) {
                        item {
                            TarjetaEstadoVacioAnalista(
                                titulo = "Sin siniestros en este filtro",
                                subtitulo = "No hay registros que coincidan con la selección actual."
                            )
                        }
                    } else {
                        items(ui.siniestrosFiltrados, key = { it.numero }) { siniestro ->
                            TarjetaSiniestroAnalista(
                                siniestro = siniestro,
                                onAsignarClick = { siniestroAAsignar = siniestro }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }

            SeccionAnalista.ESTADOS -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        BarraVolverInicioAnalista(onVolver = { viewModel.cambiarSeccion(SeccionAnalista.INICIO) })
                    }

                    if (ui.solicitudesEstado.isEmpty()) {
                        item {
                            TarjetaEstadoVacioAnalista(
                                titulo = "Sin cambios de estado pendientes",
                                subtitulo = "Cuando un liquidador solicite avanzar un caso de etapa, aparecerá aquí."
                            )
                        }
                    } else {
                        items(ui.solicitudesEstado, key = { "estado_${it.numeroSiniestro}" }) { sol ->
                            TarjetaSolicitudCambioEstado(
                                solicitud = sol,
                                onAprobar = { viewModel.aprobarCambioEstado(sol.numeroSiniestro, sol.estadoSolicitado) },
                                onRechazar = { viewModel.rechazarCambioEstado(sol.numeroSiniestro) }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }

            SeccionAnalista.CUENTAS -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        BarraVolverInicioAnalista(onVolver = { viewModel.cambiarSeccion(SeccionAnalista.INICIO) })
                    }

                    if (ui.solicitudesPendientes.isEmpty()) {
                        item {
                            TarjetaEstadoVacioAnalista(
                                titulo = "Sin solicitudes de cuenta",
                                subtitulo = "No hay registros nuevos esperando aprobación en este momento."
                            )
                        }
                    } else {
                        items(ui.solicitudesPendientes, key = { "usuario_${it.idUsuario}" }) { solicitud ->
                            TarjetaSolicitudCuenta(
                                solicitud = solicitud,
                                onAprobar = { viewModel.aprobarSolicitudCuenta(solicitud.idUsuario, solicitud.nombre) },
                                onDesaprobar = { viewModel.desaprobarSolicitudCuenta(solicitud.idUsuario, solicitud.nombre) }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }

    if (mostrarAvisos) {
        DialogoAvisosNotificacion(
            cantidadCuentas = ui.solicitudesPendientes.size,
            cantidadEstados = ui.solicitudesEstado.size,
            onDismiss = { mostrarAvisos = false },
            onIrCuentas = {
                mostrarAvisos = false
                viewModel.cambiarSeccion(SeccionAnalista.CUENTAS)
            },
            onIrEstados = {
                mostrarAvisos = false
                viewModel.cambiarSeccion(SeccionAnalista.ESTADOS)
            }
        )
    }

    siniestroAAsignar?.let { target ->
        DialogoAsignarLiquidadorAnalista(
            siniestro = target,
            liquidadores = ui.liquidadores,
            onDismiss = { siniestroAAsignar = null },
            onConfirmar = { idLiquidadorSeleccionado ->
                viewModel.asignarLiquidador(target.numero, idLiquidadorSeleccionado)
                siniestroAAsignar = null
            }
        )
    }
}

@Composable
private fun CabeceraResumenAnalista(
    totalSiniestros: Int,
    sinAsignar: Int,
    pendientesRevision: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color(0xFF1565C0), Color(0xFF1E88E5))
                )
            )
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Centro de control",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Selecciona un apartado para gestionar casos o revisar solicitudes",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 12.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DatoCabeceraAnalista("Siniestros", totalSiniestros, Modifier.weight(1f))
                DatoCabeceraAnalista("Sin asignar", sinAsignar, Modifier.weight(1f))
                DatoCabeceraAnalista("Por revisar", pendientesRevision, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DatoCabeceraAnalista(etiqueta: String, valor: Int, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.16f))
            .padding(vertical = 8.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = valor.toString(),
            color = Color.White,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = etiqueta,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 11.sp
        )
    }
}

@Composable
private fun TarjetaApartadoAnalista(
    titulo: String,
    descripcion: String,
    icono: ImageVector,
    colorAcento: Color,
    colorFondoSuave: Color,
    etiquetaEstado: String,
    colorEtiquetaTexto: Color,
    colorEtiquetaFondo: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, colorAcento.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colorFondoSuave),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = colorAcento,
                    modifier = Modifier.size(26.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = titulo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = descripcion,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = colorEtiquetaFondo
                ) {
                    Text(
                        text = etiquetaEstado,
                        color = colorEtiquetaTexto,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(colorFondoSuave.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colorAcento
                )
            }
        }
    }
}

@Composable
private fun DialogoAvisosNotificacion(
    cantidadCuentas: Int,
    cantidadEstados: Int,
    onDismiss: () -> Unit,
    onIrCuentas: () -> Unit,
    onIrEstados: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = Primario
                )
                Text(
                    text = "Avisos recientes",
                    fontWeight = FontWeight.Bold,
                    color = Primario
                )
            }
        },
        text = {
            if (cantidadCuentas == 0 && cantidadEstados == 0) {
                Text(
                    text = "No tienes notificaciones nuevas por el momento.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Toca un aviso para ir a su apartado:",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (cantidadCuentas > 0) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onIrCuentas),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFDCFCE7)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.HowToReg,
                                    contentDescription = null,
                                    tint = Color(0xFF15803D)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Nuevos registros recibidos",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF14532D)
                                    )
                                    Text(
                                        text = "$cantidadCuentas solicitud(es) esperando revisión",
                                        fontSize = 12.sp,
                                        color = Color(0xFF15803D)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color(0xFF15803D)
                                )
                            }
                        }
                    }

                    if (cantidadEstados > 0) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onIrEstados),
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFEF3C7)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = null,
                                    tint = Color(0xFFB45309)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Cambios de etapa solicitados",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF78350F)
                                    )
                                    Text(
                                        text = "$cantidadEstados caso(s) requieren tu aprobación",
                                        fontSize = 12.sp,
                                        color = Color(0xFFB45309)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = Color(0xFFB45309)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = Primario, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
private fun BarraVolverInicioAnalista(onVolver: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextButton(
            onClick = onVolver,
            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null,
                tint = Primario,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Volver a Inicio",
                color = Primario,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun TarjetaEstadoVacioAnalista(titulo: String, subtitulo: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Exito,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = titulo,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitulo,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TarjetaResumenAnalista(
    titulo: String,
    valor: Int,
    color: Color,
    colorFondo: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colorFondo),
        border = BorderStroke(1.dp, color.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(valor.toString(), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
            Text(titulo, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun TarjetaSiniestroAnalista(
    siniestro: SiniestroAdmin,
    onAsignarClick: () -> Unit
) {
    val sinAsignar = siniestro.liquidadorId == null
    val estaCerrado = siniestro.estado.equals("Cerrado", ignoreCase = true)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = siniestro.numero,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = siniestro.aseguradoNombre,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                ChipEstadoAnalista(siniestro.estado)
            }

            Text(
                text = "${siniestro.tipo} · Placa ${siniestro.placa.ifBlank { "N/A" }}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (sinAsignar) Icons.Default.Schedule else Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (sinAsignar) Color(0xFFD97706) else Exito,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (sinAsignar) "Sin liquidador" else siniestro.liquidadorNombre ?: "",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (sinAsignar) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (!estaCerrado) {
                    if (sinAsignar) {
                        Button(
                            onClick = onAsignarClick,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AssignmentInd,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Asignar", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        TextButton(
                            onClick = onAsignarClick,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Reasignar",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChipEstadoAnalista(estado: String) {
    val (fondo, texto) = when (estado) {
        "En evaluación" -> Color(0xFFFEF3C7) to Color(0xFFB45309)
        "En liquidación" -> Color(0xFFDBEAFE) to Color(0xFF1D4ED8)
        "Cerrado" -> Color(0xFFDCFCE7) to Color(0xFF15803D)
        else -> Color(0xFFF3F4F6) to Color(0xFF4B5563)
    }
    Text(
        text = estado,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = texto,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(fondo)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

@Composable
private fun DialogoAsignarLiquidadorAnalista(
    siniestro: SiniestroAdmin,
    liquidadores: List<Usuario>,
    onDismiss: () -> Unit,
    onConfirmar: (Long) -> Unit
) {
    var seleccionadoId by remember { mutableStateOf(siniestro.liquidadorId ?: liquidadores.firstOrNull()?.id) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Asignar ${siniestro.numero}",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Selecciona el liquidador responsable:",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (liquidadores.isEmpty()) {
                    Text(
                        text = "No hay liquidadores registrados en el sistema.",
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    liquidadores.forEach { liq ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { seleccionadoId = liq.id }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = seleccionadoId == liq.id,
                                onClick = { seleccionadoId = liq.id },
                                colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(liq.nombre, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(liq.correo, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = seleccionadoId != null,
                onClick = { seleccionadoId?.let(onConfirmar) }
            ) {
                Text("Confirmar", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun TarjetaSolicitudCambioEstado(
    solicitud: SolicitudCambioEstado,
    onAprobar: () -> Unit,
    onRechazar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFD97706).copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Text(
                    text = "${solicitud.numeroSiniestro} · ${solicitud.aseguradoNombre}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${solicitud.tipoSiniestro} · Por ${solicitud.liquidadorNombre}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFF3F4F6)
                ) {
                    Text(
                        text = solicitud.estadoActual,
                        color = Color(0xFF374151),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFDBEAFE)
                ) {
                    Text(
                        text = solicitud.estadoSolicitado,
                        color = Color(0xFF1D4ED8),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onRechazar,
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Rechazar")
                }

                Button(
                    onClick = onAprobar,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Aprobar")
                }
            }
        }
    }
}

@Composable
private fun TarjetaSolicitudCuenta(
    solicitud: SolicitudRegistro,
    onAprobar: () -> Unit,
    onDesaprobar: () -> Unit
) {
    val tieneSiniestros = solicitud.cantidadSiniestros > 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFF15803D).copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Text(
                    text = solicitud.nombre,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "RUT: ${solicitud.rut} · ${solicitud.correo}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = if (tieneSiniestros) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
            ) {
                Text(
                    text = if (tieneSiniestros)
                        "Verificado: ${solicitud.cantidadSiniestros} siniestro(s) asociado(s)"
                    else
                        "Cuenta nueva sin siniestros previos",
                    color = if (tieneSiniestros) Color(0xFF15803D) else Color(0xFFB45309),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDesaprobar,
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Desaprobar")
                }

                Button(
                    onClick = onAprobar,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Exito)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Aprobar")
                }
            }
        }
    }
}
```

## app/src/main/java/cl/duocuc/miregistro/ui/screens/PanelLiquidadorScreen.kt
```kotlin
package cl.duocuc.miregistro.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.model.ResumenPanel
import cl.duocuc.miregistro.model.SiniestroResumen
import cl.duocuc.miregistro.ui.components.ContenedorConMenuLateral
import cl.duocuc.miregistro.ui.theme.Dimens
import cl.duocuc.miregistro.ui.theme.Primario
import cl.duocuc.miregistro.viewmodel.PanelLiquidadorViewModel

private enum class SeccionLiquidador(val rutaMenu: String, val tituloBarra: String) {
    INICIO("liquidador_inicio", "Panel Liquidador"),
    TODOS("liquidador_todos", "Todos mis casos"),
    ACTIVOS("liquidador_activos", "En evaluación y activos"),
    PENDIENTES("liquidador_pendientes", "Pendientes de docs."),
    CERRADOS("liquidador_cerrados", "Casos cerrados")
}

@Composable
fun PanelLiquidadorScreen(
    idLiquidador: Long,
    onEditarPerfil: (Long) -> Unit = {},
    onCerrarSesion: () -> Unit = {},
    viewModel: PanelLiquidadorViewModel = viewModel()
) {
    val context = LocalContext.current
    val token = remember {
        SesionPreferencias(context).leerToken().ifBlank { SesionUsuario.token }
    }
    val ui by viewModel.ui.collectAsState()
    val solicitudesPendientes by viewModel.solicitudesPendientes.collectAsState()
    val numerosConDocsPendientes by viewModel.numerosConDocsPendientes.collectAsState()
    var seccionActual by remember { mutableStateOf(SeccionLiquidador.INICIO) }

    LaunchedEffect(idLiquidador, token) {
        viewModel.cargar(token)
    }

    BackHandler(enabled = seccionActual != SeccionLiquidador.INICIO) {
        seccionActual = SeccionLiquidador.INICIO
    }

    val casosActivos = remember(ui.siniestros) {
        ui.siniestros.filter { !it.estado.equals("Cerrado", ignoreCase = true) }
    }

    val casosCerrados = remember(ui.siniestros) {
        ui.siniestros.filter { it.estado.equals("Cerrado", ignoreCase = true) }
    }

    val casosConDocsPendientes = remember(ui.siniestros, numerosConDocsPendientes) {
        ui.siniestros.filter { s -> s.numero in numerosConDocsPendientes }
    }

    val listaFiltrada = when (seccionActual) {
        SeccionLiquidador.TODOS -> ui.siniestros
        SeccionLiquidador.ACTIVOS -> casosActivos
        SeccionLiquidador.PENDIENTES -> casosConDocsPendientes
        SeccionLiquidador.CERRADOS -> casosCerrados
        SeccionLiquidador.INICIO -> emptyList()
    }

    val listState = rememberLazyListState()
    LaunchedEffect(ui.seleccionado?.numero, seccionActual) {
        if (seccionActual != SeccionLiquidador.INICIO && ui.seleccionado != null && listaFiltrada.isNotEmpty()) {
            listState.animateScrollToItem(listaFiltrada.size + 1)
        }
    }

    ContenedorConMenuLateral(
        idUsuario = idLiquidador,
        titulo = seccionActual.tituloBarra,
        rutaActual = seccionActual.rutaMenu,
        onIrPanelPrincipal = { seccionActual = SeccionLiquidador.INICIO },
        onIrTodosCasosLiquidador = { seccionActual = SeccionLiquidador.TODOS },
        onIrActivosLiquidador = { seccionActual = SeccionLiquidador.ACTIVOS },
        onIrPendientesLiquidador = { seccionActual = SeccionLiquidador.PENDIENTES },
        onIrCerradosLiquidador = { seccionActual = SeccionLiquidador.CERRADOS },
        badgeCasosLiquidador = ui.resumen.asignados,
        badgeActivosLiquidador = casosActivos.size,
        badgePendientesLiquidador = ui.resumen.pendientesDocs,
        onEditarPerfil = { onEditarPerfil(idLiquidador) },
        onCerrarSesion = onCerrarSesion
    ) { innerPadding ->
        if (ui.cargando) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@ContenedorConMenuLateral
        }

        if (seccionActual == SeccionLiquidador.INICIO) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = Dimens.espacioPantalla),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    CabeceraResumenLiquidador(resumen = ui.resumen)
                }

                item {
                    Text(
                        text = "Apartados de gestión",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                item {
                    TarjetaApartadoLiquidador(
                        titulo = "Todos mis casos",
                        descripcion = "Revisa el listado completo de siniestros asignados a tu cartera.",
                        cantidad = ui.resumen.asignados,
                        etiquetaCantidad = if (ui.resumen.asignados == 1) "caso" else "casos",
                        icono = Icons.AutoMirrored.Filled.Assignment,
                        colorAcento = Primario,
                        onClick = { seccionActual = SeccionLiquidador.TODOS }
                    )
                }

                item {
                    TarjetaApartadoLiquidador(
                        titulo = "En evaluación y activos",
                        descripcion = "Gestiona estados, comentarios y evidencias de casos en curso.",
                        cantidad = casosActivos.size,
                        etiquetaCantidad = if (casosActivos.size == 1) "activo" else "activos",
                        icono = Icons.Default.Schedule,
                        colorAcento = Color(0xFFD97706),
                        onClick = { seccionActual = SeccionLiquidador.ACTIVOS }
                    )
                }

                item {
                    TarjetaApartadoLiquidador(
                        titulo = "Pendientes de documentos",
                        descripcion = "Casos que requieren documentos adicionales del asegurado.",
                        cantidad = ui.resumen.pendientesDocs,
                        etiquetaCantidad = if (ui.resumen.pendientesDocs == 1) "pendiente" else "pendientes",
                        icono = Icons.Default.Warning,
                        colorAcento = Color(0xFFDC2626),
                        onClick = { seccionActual = SeccionLiquidador.PENDIENTES }
                    )
                }

                item {
                    TarjetaApartadoLiquidador(
                        titulo = "Casos cerrados",
                        descripcion = "Historial de siniestros liquidados y finalizados.",
                        cantidad = casosCerrados.size,
                        etiquetaCantidad = if (casosCerrados.size == 1) "cerrado" else "cerrados",
                        icono = Icons.Default.CheckCircle,
                        colorAcento = Color(0xFF15803D),
                        onClick = { seccionActual = SeccionLiquidador.CERRADOS }
                    )
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = Dimens.espacioPantalla),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    BarraVolverInicioLiquidador(
                        subtitulo = "${listaFiltrada.size} ${if (listaFiltrada.size == 1) "caso" else "casos"} en este apartado",
                        onVolver = { seccionActual = SeccionLiquidador.INICIO }
                    )
                }

                if (listaFiltrada.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Text(
                                text = "No hay siniestros registrados en este apartado.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(listaFiltrada, key = { it.numero }) { s ->
                        FilaSiniestro(
                            s = s,
                            estadoSolicitado = solicitudesPendientes[s.numero],
                            seleccionada = s.numero == ui.seleccionado?.numero,
                            onClick = viewModel::seleccionar
                        )
                    }
                }

                ui.seleccionado?.let { detalle ->
                    if (listaFiltrada.any { it.numero == detalle.numero }) {
                        item {
                            DetalleSiniestroPanel(
                                d = detalle,
                                estadoSolicitado = solicitudesPendientes[detalle.numero],
                                mensaje = ui.mensaje,
                                onGuardarEstado = { nuevoEstado -> viewModel.guardarEstado(nuevoEstado) },
                                onEnviarComentario = { comentario -> viewModel.enviarComentario(comentario) },
                                onSolicitarDocumento = viewModel::solicitarDocumento
                            )
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun CabeceraResumenLiquidador(resumen: ResumenPanel) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFF1565C0), Color(0xFF1E88E5))
                )
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Column {
                Text(
                    text = "Gestión de liquidación",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Selecciona un apartado para revisar tus casos asignados",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PildoraMetricaLiquidador("Asignados", resumen.asignados, Modifier.weight(1f))
                PildoraMetricaLiquidador("Evaluación", resumen.enEvaluacion, Modifier.weight(1f))
                PildoraMetricaLiquidador("Docs. pend.", resumen.pendientesDocs, Modifier.weight(1f))
                PildoraMetricaLiquidador("Cerrados", resumen.cerradosMes, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PildoraMetricaLiquidador(
    etiqueta: String,
    valor: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.16f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = valor.toString(),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = etiqueta,
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TarjetaApartadoLiquidador(
    titulo: String,
    descripcion: String,
    cantidad: Int,
    etiquetaCantidad: String,
    icono: ImageVector,
    colorAcento: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, colorAcento.copy(alpha = 0.25f)),
        elevation = CardDefaults.cardElevation(defaultElevation = Dimens.elevacionTarjeta)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colorAcento.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = titulo,
                    tint = colorAcento,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = descripcion,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    shape = CircleShape,
                    color = if (cantidad > 0) colorAcento else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "$cantidad $etiquetaCantidad",
                        color = if (cantidad > 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Abrir",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun BarraVolverInicioLiquidador(
    subtitulo: String,
    onVolver: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        TextButton(onClick = onVolver) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Volver a inicio",
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Volver a Inicio", fontWeight = FontWeight.SemiBold)
        }
        Text(
            text = subtitulo,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FilaSiniestro(
    s: SiniestroResumen,
    estadoSolicitado: String?,
    seleccionada: Boolean,
    onClick: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(s.numero) },
        shape = RoundedCornerShape(12.dp),
        border = if (seleccionada) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionada) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(s.numero, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(s.cliente, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                Text("${s.tipo} · ${s.fecha}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                EstadoChip(s.estado)
                if (!estadoSolicitado.isNullOrBlank()) {
                    Text(
                        text = "Solicitado: $estadoSolicitado",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFB45309),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFEF3C7))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EstadoChip(estado: String) {
    val (fondo, texto) = when (estado) {
        "En evaluación" -> Color(0xFFFEF3C7) to Color(0xFFB45309)
        "En liquidación" -> Color(0xFFDBEAFE) to Color(0xFF1D4ED8)
        "Cerrado" -> Color(0xFFDCFCE7) to Color(0xFF15803D)
        else -> Color(0xFFF3F4F6) to Color(0xFF4B5563)
    }
    Text(
        estado,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = texto,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(fondo)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/screens/RecuperarClaveScreen.kt
```kotlin
package cl.duocuc.miregistro.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import cl.duocuc.miregistro.R
import cl.duocuc.miregistro.data.AuthRepository
import cl.duocuc.miregistro.ui.components.BloquePreguntaSeguridad
import cl.duocuc.miregistro.ui.components.BotonPrincipal
import cl.duocuc.miregistro.ui.components.CampoTexto
import cl.duocuc.miregistro.ui.components.EncabezadoEmpresa
import cl.duocuc.miregistro.ui.theme.Dimens
import kotlinx.coroutines.launch

@Composable
fun RecuperarClaveScreen(
    onVolver: () -> Unit,
    onRecuperarExitoso: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val authRepository = remember { AuthRepository() }

    var correo by remember { mutableStateOf("") }

    var pregunta1 by remember { mutableStateOf("") }
    var pregunta2 by remember { mutableStateOf("") }
    var pregunta3 by remember { mutableStateOf("") }

    var respuesta1 by remember { mutableStateOf("") }
    var respuesta2 by remember { mutableStateOf("") }
    var respuesta3 by remember { mutableStateOf("") }

    var cargando by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        EncabezadoEmpresa(onVolver = onVolver)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.espacioPantalla)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = Dimens.elevacionTarjeta
                )
            ) {
                Column(
                    modifier = Modifier.padding(Dimens.espacioGrande),
                    verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Recuperar contraseña",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Selecciona tus 3 preguntas de seguridad y respóndelas para verificar tu identidad",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(Dimens.espacioChico))

                    CampoTexto(
                        valor = correo,
                        onValorCambia = {
                            correo = it
                            mensajeError = null
                        },
                        etiqueta = "Correo electrónico asociado",
                        icono = R.drawable.ic_correo,
                        tipoTeclado = KeyboardType.Email
                    )

                    BloquePreguntaSeguridad(
                        numeroPregunta = 1,
                        preguntaSeleccionada = pregunta1,
                        preguntasExcluidas = listOf(pregunta2, pregunta3).filter { it.isNotBlank() },
                        onPreguntaSelected = {
                            pregunta1 = it
                            mensajeError = null
                        },
                        respuesta = respuesta1,
                        onRespuestaChange = {
                            respuesta1 = it
                            mensajeError = null
                        }
                    )

                    BloquePreguntaSeguridad(
                        numeroPregunta = 2,
                        preguntaSeleccionada = pregunta2,
                        preguntasExcluidas = listOf(pregunta1, pregunta3).filter { it.isNotBlank() },
                        onPreguntaSelected = {
                            pregunta2 = it
                            mensajeError = null
                        },
                        respuesta = respuesta2,
                        onRespuestaChange = {
                            respuesta2 = it
                            mensajeError = null
                        }
                    )

                    BloquePreguntaSeguridad(
                        numeroPregunta = 3,
                        preguntaSeleccionada = pregunta3,
                        preguntasExcluidas = listOf(pregunta1, pregunta2).filter { it.isNotBlank() },
                        onPreguntaSelected = {
                            pregunta3 = it
                            mensajeError = null
                        },
                        respuesta = respuesta3,
                        onRespuestaChange = {
                            respuesta3 = it
                            mensajeError = null
                        }
                    )

                    mensajeError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(Dimens.espacioChico))

                    BotonPrincipal(
                        texto = "Validar respuestas",
                        habilitado = !cargando,
                        onClick = {
                            when {
                                correo.isBlank() ->
                                    mensajeError = "Ingresa tu correo electrónico asociado"
                                pregunta1.isBlank() || pregunta2.isBlank() || pregunta3.isBlank() ->
                                    mensajeError = "Debes seleccionar las 3 preguntas de seguridad"
                                respuesta1.isBlank() || respuesta2.isBlank() || respuesta3.isBlank() ->
                                    mensajeError = "Responde las 3 preguntas seleccionadas"
                                else -> {
                                    cargando = true
                                    mensajeError = null
                                    scope.launch {
                                        runCatching {
                                            authRepository.validarRespuestas(
                                                correo = correo,
                                                resp1 = respuesta1,
                                                resp2 = respuesta2,
                                                resp3 = respuesta3
                                            )
                                        }.onSuccess { resetToken ->
                                            cargando = false
                                            onRecuperarExitoso(resetToken)
                                        }.onFailure { err ->
                                            cargando = false
                                            mensajeError = err.message ?: "No se pudo validar tus respuestas"
                                        }
                                    }
                                }
                            }
                        }
                    )

                    if (cargando) {
                        CircularProgressIndicator()
                    }

                    TextButton(onClick = onVolver) {
                        Text(
                            text = "Volver a iniciar sesión",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/screens/RegistroScreen.kt
```kotlin
package cl.duocuc.miregistro.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duocuc.miregistro.R
import cl.duocuc.miregistro.ui.components.BloquePreguntaSeguridad
import cl.duocuc.miregistro.ui.components.BotonPrincipal
import cl.duocuc.miregistro.ui.components.CampoContrasena
import cl.duocuc.miregistro.ui.components.CampoTexto
import cl.duocuc.miregistro.ui.components.EncabezadoEmpresa
import cl.duocuc.miregistro.ui.theme.Dimens
import cl.duocuc.miregistro.viewmodel.RegistroViewModel

@Composable
fun RegistroScreen(
    onRegistroExitoso: () -> Unit,
    onNavegarLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegistroViewModel = viewModel()
) {
    val context = LocalContext.current

    var nombre by remember { mutableStateOf("") }
    var rut by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var confirmarContrasena by remember { mutableStateOf("") }
    var contrasenaVisible by remember { mutableStateOf(false) }
    var confirmarContrasenaVisible by remember { mutableStateOf(false) }

    var mostrarPreguntas by remember { mutableStateOf(false) }
    var pregunta1 by remember { mutableStateOf("") }
    var pregunta2 by remember { mutableStateOf("") }
    var pregunta3 by remember { mutableStateOf("") }
    var respuesta1 by remember { mutableStateOf("") }
    var respuesta2 by remember { mutableStateOf("") }
    var respuesta3 by remember { mutableStateOf("") }

    val registroExitoso by viewModel.registroExitoso.collectAsStateWithLifecycle()
    val mensajeError by viewModel.mensajeError.collectAsStateWithLifecycle()

    LaunchedEffect(registroExitoso) {
        if (registroExitoso) {
            Toast.makeText(
                context,
                "Solicitud enviada. Un analista revisará tus datos para aprobar tu cuenta.",
                Toast.LENGTH_LONG
            ).show()
            viewModel.limpiarEstado()
            onRegistroExitoso()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        EncabezadoEmpresa(onVolver = onNavegarLogin)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.espacioPantalla)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = Dimens.elevacionTarjeta)
            ) {
                Column(
                    modifier = Modifier.padding(Dimens.espacioGrande),
                    verticalArrangement = Arrangement.spacedBy(Dimens.espacioMedio),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Crea tu cuenta",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Tu cuenta quedará sujeta a aprobación de un analista antes de iniciar sesión",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(Dimens.espacioChico))

                    CampoTexto(
                        valor = nombre,
                        onValorCambia = { nombre = it },
                        etiqueta = "Nombre completo",
                        icono = R.drawable.ic_persona
                    )

                    CampoTexto(
                        valor = rut,
                        onValorCambia = { rut = it },
                        etiqueta = "RUT",
                        icono = R.drawable.ic_persona
                    )

                    CampoTexto(
                        valor = correo,
                        onValorCambia = { correo = it },
                        etiqueta = "Correo electrónico",
                        icono = R.drawable.ic_correo,
                        tipoTeclado = KeyboardType.Email
                    )

                    CampoContrasena(
                        valor = contrasena,
                        onValorCambia = { contrasena = it },
                        etiqueta = "Contraseña",
                        visible = contrasenaVisible,
                        onAlternarVisible = { contrasenaVisible = !contrasenaVisible }
                    )

                    CampoContrasena(
                        valor = confirmarContrasena,
                        onValorCambia = { confirmarContrasena = it },
                        etiqueta = "Confirmar contraseña",
                        visible = confirmarContrasenaVisible,
                        onAlternarVisible = { confirmarContrasenaVisible = !confirmarContrasenaVisible }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = { mostrarPreguntas = !mostrarPreguntas },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text(
                            if (mostrarPreguntas) "Ocultar preguntas de seguridad"
                            else "Configurar preguntas de seguridad"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = if (mostrarPreguntas) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    AnimatedVisibility(visible = mostrarPreguntas) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text(
                                text = "Elige 3 preguntas de la lista y respóndelas. Son obligatorias para recuperar tu acceso si olvidas tu contraseña.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            BloquePreguntaSeguridad(
                                numeroPregunta = 1,
                                preguntaSeleccionada = pregunta1,
                                preguntasExcluidas = listOf(pregunta2, pregunta3).filter { it.isNotBlank() },
                                onPreguntaSelected = { pregunta1 = it },
                                respuesta = respuesta1,
                                onRespuestaChange = { respuesta1 = it }
                            )

                            BloquePreguntaSeguridad(
                                numeroPregunta = 2,
                                preguntaSeleccionada = pregunta2,
                                preguntasExcluidas = listOf(pregunta1, pregunta3).filter { it.isNotBlank() },
                                onPreguntaSelected = { pregunta2 = it },
                                respuesta = respuesta2,
                                onRespuestaChange = { respuesta2 = it }
                            )

                            BloquePreguntaSeguridad(
                                numeroPregunta = 3,
                                preguntaSeleccionada = pregunta3,
                                preguntasExcluidas = listOf(pregunta1, pregunta2).filter { it.isNotBlank() },
                                onPreguntaSelected = { pregunta3 = it },
                                respuesta = respuesta3,
                                onRespuestaChange = { respuesta3 = it }
                            )
                        }
                    }

                    mensajeError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }

                    BotonPrincipal(
                        texto = "Solicitar registro",
                        onClick = {
                            viewModel.registrar(
                                nombre = nombre,
                                rut = rut,
                                correo = correo,
                                contrasena = contrasena,
                                confirmarContrasena = confirmarContrasena,
                                preg1 = pregunta1,
                                resp1 = respuesta1,
                                preg2 = pregunta2,
                                resp2 = respuesta2,
                                preg3 = pregunta3,
                                resp3 = respuesta3
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    TextButton(onClick = onNavegarLogin) {
                        Text(
                            text = "Ya tengo una cuenta · Iniciar sesión",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/ui/screens/SiniestroCerradoScreen.kt
```kotlin
package cl.duocuc.miregistro.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cl.duocuc.miregistro.model.Siniestro

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SiniestroCerradoScreen(
    siniestro: Siniestro,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {

    val colorPrincipal = MaterialTheme.colorScheme.primary


    val colorTickets = Color(0xFF15803D)

    val colorTextPrincipal = MaterialTheme.colorScheme.onBackground
    val colorTextSecundario = MaterialTheme.colorScheme.onSurfaceVariant

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        siniestro.numero,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = { Spacer(modifier = Modifier.width(48.dp)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))


            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(colorPrincipal.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = colorPrincipal,
                    modifier = Modifier.size(64.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "CERRADO",
                color = colorPrincipal,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp,
                fontSize = 20.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Tu siniestro ha sido procesado completamente.",
                color = colorTextSecundario,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val pasos = listOf("Recibido", "En evaluación", "En liquidación", "Cerrado")

                    pasos.forEach { paso ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = colorTickets,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(paso, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = colorTextPrincipal)
                        }
                    }

                    if (siniestro.comentario.isNotBlank()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Text(
                            text = "Resolución del liquidador:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorTextPrincipal
                        )
                        Text(
                            text = siniestro.comentario,
                            fontSize = 14.sp,
                            color = colorTextSecundario
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorPrincipal)
            ) {
                Text("Descargar Certificado Completo", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
```

## app/src/main/java/cl/duocuc/miregistro/ui/styles/EstilosBoton.kt
```kotlin
package cl.duocuc.miregistro.ui.styles

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import cl.duocuc.miregistro.ui.theme.Blanco
import cl.duocuc.miregistro.ui.theme.Dimens
import cl.duocuc.miregistro.ui.theme.GrisDeshabilitado
import cl.duocuc.miregistro.ui.theme.Primario

object EstilosBoton {
    val forma: Shape = RoundedCornerShape(Dimens.radioBoton)
    val relleno = PaddingValues(horizontal = 20.dp, vertical = 12.dp)

    @Composable
    fun coloresPrincipal(): ButtonColors = ButtonDefaults.buttonColors(
        containerColor = Primario,
        contentColor = Blanco,
        disabledContainerColor = GrisDeshabilitado,
        disabledContentColor = Blanco
    )

    @Composable
    fun coloresSecundario(): ButtonColors = ButtonDefaults.outlinedButtonColors(
        contentColor = MaterialTheme.colorScheme.primary
    )

    @Composable
    fun bordeSecundario(): BorderStroke = BorderStroke(
        Dimens.bordeBoton,
        MaterialTheme.colorScheme.primary
    )

    @Composable
    fun elevacion(): ButtonElevation = ButtonDefaults.buttonElevation(
        defaultElevation = Dimens.elevacionBoton,
        pressedElevation = 1.dp
    )
}
fun Modifier.estiloAltoBoton(): Modifier = this.height(Dimens.alturaBoton)
```

## app/src/main/java/cl/duocuc/miregistro/ui/styles/EstilosCampo.kt
```kotlin
package cl.duocuc.miregistro.ui.styles

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import cl.duocuc.miregistro.ui.theme.Dimens
import cl.duocuc.miregistro.ui.theme.GrisDeshabilitado

object EstilosCampo {
    val forma: Shape = RoundedCornerShape(Dimens.radioCampo)
    @Composable
    fun colores(): TextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = GrisDeshabilitado,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        focusedLeadingIconColor = MaterialTheme.colorScheme.primary,
        errorBorderColor = MaterialTheme.colorScheme.error,
        cursorColor = MaterialTheme.colorScheme.primary
    )
}
```

## app/src/main/java/cl/duocuc/miregistro/ui/styles/EstilosTarjeta.kt
```kotlin
package cl.duocuc.miregistro.ui.styles

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Shape
import cl.duocuc.miregistro.ui.theme.Dimens

object EstilosTarjeta {
    val forma: Shape = RoundedCornerShape(Dimens.radioTarjeta)
    @Composable
    fun colores(): CardColors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface
    )
    @Composable
    fun elevacion(): CardElevation = CardDefaults.cardElevation(
        defaultElevation = Dimens.elevacionTarjeta
    )
}
```

## app/src/main/java/cl/duocuc/miregistro/utils/ConvertidorImagen.kt
```kotlin
package cl.duocuc.miregistro.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream

object ConvertidorImagen {

    fun bitmapABlob(bitmap: Bitmap): ByteArray {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream)
        return stream.toByteArray()
    }

    fun blobABitmap(blob: ByteArray?): Bitmap? {
        if (blob == null || blob.isEmpty()) return null
        return BitmapFactory.decodeByteArray(blob, 0, blob.size)
    }
}
```

## app/src/main/java/cl/duocuc/miregistro/utils/Validaciones.kt
```kotlin
package cl.duocuc.miregistro.utils


object Validaciones {

    private val patronSiniestro = Regex("^SIN-\\d{2}-\\d{6}$")

    fun validarNumeroSiniestro(numero: String): String? = when {
        numero.isBlank() -> "Ingresa el número de siniestro"
        !patronSiniestro.matches(numero) -> "Formato inválido. Ejemplo: SIN-26-008942"
        else -> null
    }

    fun esContrasenaValida(password: String): Boolean {
        val longitudValida = password.length >= 8
        val tieneMayuscula = password.any { it.isUpperCase() }
        val tieneNumero = password.any { it.isDigit() }
        val tieneEspecial = password.any { !it.isLetterOrDigit() }
        return longitudValida && tieneMayuscula && tieneNumero && tieneEspecial
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/utils/permisos/GestorPermisos.kt
```kotlin
package cl.duocuc.miregistro.utils.permisos

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.core.content.ContextCompat

object GestorPermisos {

    fun tienePermisoCamara(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun solicitarPermisoCamara(
        context: Context,
        launcher: ManagedActivityResultLauncher<String, Boolean>,
        onPermisoYaConcedido: () -> Unit
    ) {
        if (tienePermisoCamara(context)) {
            onPermisoYaConcedido()
        } else {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }
}
```

## app/src/main/java/cl/duocuc/miregistro/viewmodel/ConsultaSiniestroViewModel.kt
```kotlin
package cl.duocuc.miregistro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duocuc.miregistro.data.repository.LiquidadorRepository
import cl.duocuc.miregistro.model.ConsultaUiState
import cl.duocuc.miregistro.utils.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ConsultaSiniestroViewModel(
    private val repository: LiquidadorRepository = LiquidadorRepository()
) : ViewModel() {

    private val _ui = MutableStateFlow(ConsultaUiState())
    val ui: StateFlow<ConsultaUiState> = _ui.asStateFlow()

    fun onNumeroChange(texto: String) {
        _ui.update { it.copy(numero = texto, error = null) }
    }

    fun buscar(token: String = "") {
        val numero = _ui.value.numero.trim().uppercase()
        val error = Validaciones.validarNumeroSiniestro(numero)
        if (error != null) {
            _ui.update { it.copy(error = error) }
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.detalleSiniestro(token, numero)
            }.onSuccess {
                _ui.update { it.copy(siniestroEncontrado = numero) }
            }.onFailure {
                _ui.update { it.copy(error = "No se encontró el siniestro $numero") }
            }
        }
    }

    fun navegacionConsumida() {
        _ui.update { it.copy(siniestroEncontrado = null) }
    }
}
```

## app/src/main/java/cl/duocuc/miregistro/viewmodel/LoginViewModel.kt
```kotlin
package cl.duocuc.miregistro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duocuc.miregistro.R
import cl.duocuc.miregistro.data.AuthRepository
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.model.LoginUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val repository: AuthRepository = AuthRepository(),
    private val onGuardarSesion: (id: Long, rolId: Long, token: String) -> Unit = { _, _, _ -> }
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val regexCorreo = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun onCorreoCambia(valor: String) {
        _uiState.update {
            it.copy(correo = valor, errorCorreo = null, errorGeneral = null, mensajeBloqueo = null)
        }
    }

    fun onContrasenaCambia(valor: String) {
        _uiState.update {
            it.copy(contrasena = valor, errorContrasena = null, errorGeneral = null, mensajeBloqueo = null)
        }
    }

    fun onAlternarVisibilidad() {
        _uiState.update { it.copy(contrasenaVisible = !it.contrasenaVisible) }
    }

    fun onIngresar() {
        val estado = _uiState.value

        val errorCorreo = when {
            estado.correo.isBlank() -> R.string.login_error_correo_vacio
            !regexCorreo.matches(estado.correo.trim()) -> R.string.login_error_correo_invalido
            else -> null
        }
        val errorContrasena =
            if (estado.contrasena.isEmpty()) R.string.login_error_contrasena_vacia else null

        if (errorCorreo != null || errorContrasena != null) {
            _uiState.update {
                it.copy(errorCorreo = errorCorreo, errorContrasena = errorContrasena)
            }
            return
        }

        _uiState.update { it.copy(cargando = true, errorGeneral = null, mensajeBloqueo = null) }

        viewModelScope.launch {
            runCatching {
                repository.login(estado.correo, estado.contrasena)
            }.onSuccess { (token, usuario) ->
                SesionUsuario.usuarioActual = usuario
                SesionUsuario.token = token
                onGuardarSesion(usuario.id, usuario.rolId, token)
                _uiState.update { it.copy(cargando = false, usuario = usuario) }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        cargando = false,
                        mensajeBloqueo = error.message ?: "Error al iniciar sesión"
                    )
                }
            }
        }
    }

    fun onLoginConsumido() {
        _uiState.update { it.copy(usuario = null) }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/viewmodel/PanelAdminViewModel.kt
```kotlin
package cl.duocuc.miregistro.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duocuc.miregistro.data.AuthRepository
import cl.duocuc.miregistro.data.remote.UsuarioInternoResponse
import cl.duocuc.miregistro.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PanelAdminUiState(
    val nombre: String = "",
    val apellido: String = "",
    val rut: String = "",
    val correoPersonal: String = "",
    val rolSeleccionado: String = "LIQUIDADOR",
    val cargando: Boolean = false,
    val error: String? = null,
    val ultimoCreado: UsuarioInternoResponse? = null,
    val personalInterno: List<Usuario> = emptyList()
)

class PanelAdminViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _ui = MutableStateFlow(PanelAdminUiState())
    val ui: StateFlow<PanelAdminUiState> = _ui.asStateFlow()

    fun onNombreCambia(v: String) = _ui.update { it.copy(nombre = v, error = null) }
    fun onApellidoCambia(v: String) = _ui.update { it.copy(apellido = v, error = null) }
    fun onRutCambia(v: String) = _ui.update { it.copy(rut = v, error = null) }
    fun onCorreoPersonalCambia(v: String) = _ui.update { it.copy(correoPersonal = v, error = null) }
    fun onRolCambia(v: String) = _ui.update { it.copy(rolSeleccionado = v, error = null) }

    fun cargarPersonal(token: String) {
        if (token.isBlank()) return
        viewModelScope.launch {
            val liquidadores = runCatching { repository.listarUsuariosPorRol(token, "LIQUIDADOR") }.getOrDefault(emptyList())
            val analistas = runCatching { repository.listarUsuariosPorRol(token, "ANALISTA") }.getOrDefault(emptyList())
            _ui.update { it.copy(personalInterno = liquidadores + analistas) }
        }
    }

    fun crearUsuarioInterno(token: String) {
        val actual = _ui.value
        val correoTrim = actual.correoPersonal.trim()

        if (actual.nombre.isBlank() || actual.apellido.isBlank() || actual.rut.isBlank() || correoTrim.isBlank()) {
            _ui.update { it.copy(error = "Completa nombre, apellido, RUT y correo personal") }
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correoTrim).matches()) {
            _ui.update { it.copy(error = "Ingresa un correo personal válido") }
            return
        }

        _ui.update { it.copy(cargando = true, error = null) }

        viewModelScope.launch {
            runCatching {
                repository.crearUsuarioInterno(
                    token = token,
                    nombre = actual.nombre,
                    apellido = actual.apellido,
                    rut = actual.rut,
                    rol = actual.rolSeleccionado,
                    correoPersonal = correoTrim
                )
            }.onSuccess { creado ->
                _ui.update {
                    it.copy(
                        cargando = false,
                        nombre = "",
                        apellido = "",
                        rut = "",
                        correoPersonal = "",
                        ultimoCreado = creado
                    )
                }
                cargarPersonal(token)
            }.onFailure { err ->
                _ui.update {
                    it.copy(
                        cargando = false,
                        error = err.message ?: "No se pudo crear el usuario interno"
                    )
                }
            }
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/viewmodel/PanelAnalistaViewModel.kt
```kotlin
package cl.duocuc.miregistro.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duocuc.miregistro.data.SiniestroAdmin
import cl.duocuc.miregistro.data.SolicitudCambioEstado
import cl.duocuc.miregistro.data.SolicitudRegistro
import cl.duocuc.miregistro.data.repository.AnalistaRepository
import cl.duocuc.miregistro.model.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class SeccionAnalista(val ruta: String, val titulo: String) {
    INICIO("analista_inicio", "Panel Analista"),
    SINIESTROS("analista_siniestros", "Gestión de siniestros"),
    ESTADOS("analista_estados", "Cambios de estado"),
    CUENTAS("analista_cuentas", "Solicitudes de cuenta")
}

enum class FiltroSiniestroAnalista(val etiqueta: String) {
    TODOS("Todos"),
    SIN_ASIGNAR("Sin asignar"),
    ASIGNADOS("Asignados")
}

data class PanelAnalistaUiState(
    val cargando: Boolean = true,
    val seccion: SeccionAnalista = SeccionAnalista.INICIO,
    val filtroSiniestro: FiltroSiniestroAnalista = FiltroSiniestroAnalista.TODOS,
    val todosSiniestros: List<SiniestroAdmin> = emptyList(),
    val liquidadores: List<Usuario> = emptyList(),
    val solicitudesPendientes: List<SolicitudRegistro> = emptyList(),
    val solicitudesEstado: List<SolicitudCambioEstado> = emptyList(),
    val eventoToast: String? = null
) {
    val sinAsignarCount: Int
        get() = todosSiniestros.count { it.liquidadorId == null }

    val activosCount: Int
        get() = todosSiniestros.count {
            it.liquidadorId != null && !it.estado.equals("Cerrado", ignoreCase = true)
        }

    val totalAvisos: Int
        get() = solicitudesPendientes.size + solicitudesEstado.size

    val siniestrosFiltrados: List<SiniestroAdmin>
        get() = when (filtroSiniestro) {
            FiltroSiniestroAnalista.TODOS -> todosSiniestros
            FiltroSiniestroAnalista.SIN_ASIGNAR -> todosSiniestros.filter { it.liquidadorId == null }
            FiltroSiniestroAnalista.ASIGNADOS -> todosSiniestros.filter { it.liquidadorId != null }
        }
}

class PanelAnalistaViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = AnalistaRepository(app)
    private var idAnalista = 0L

    private val _ui = MutableStateFlow(PanelAnalistaUiState())
    val ui: StateFlow<PanelAnalistaUiState> = _ui.asStateFlow()

    fun cargar(id: Long) {
        idAnalista = id
        refrescar()
    }

    private fun refrescar(toastMensaje: String? = null) {
        viewModelScope.launch {
            val siniestros: List<SiniestroAdmin> = withContext(Dispatchers.IO) {
                repository.obtenerSiniestros()
            }
            val liquidadores: List<Usuario> = withContext(Dispatchers.IO) {
                repository.obtenerLiquidadores()
            }
            val pendientes: List<SolicitudRegistro> = withContext(Dispatchers.IO) {
                repository.obtenerSolicitudesCuenta()
            }
            val estados: List<SolicitudCambioEstado> = withContext(Dispatchers.IO) {
                repository.obtenerSolicitudesCambioEstado()
            }

            _ui.update { actual ->
                actual.copy(
                    cargando = false,
                    todosSiniestros = siniestros,
                    liquidadores = liquidadores,
                    solicitudesPendientes = pendientes,
                    solicitudesEstado = estados,
                    eventoToast = toastMensaje ?: actual.eventoToast
                )
            }
        }
    }

    fun cambiarSeccion(nuevaSeccion: SeccionAnalista) {
        _ui.update { it.copy(seccion = nuevaSeccion) }
    }

    fun cambiarFiltro(nuevoFiltro: FiltroSiniestroAnalista) {
        _ui.update { it.copy(filtroSiniestro = nuevoFiltro) }
    }

    fun toastConsumido() {
        _ui.update { it.copy(eventoToast = null) }
    }

    fun asignarLiquidador(numeroSiniestro: String, idLiquidador: Long) {
        val estadoActual = _ui.value.todosSiniestros
            .find { it.numero == numeroSiniestro }
            ?.estado

        viewModelScope.launch {
            val error = withContext(Dispatchers.IO) {
                repository.confirmarYAsignarLiquidador(
                    numeroSiniestro = numeroSiniestro,
                    idLiquidador = idLiquidador,
                    estadoActual = estadoActual
                )
            }
            if (error == null) {
                refrescar("Siniestro $numeroSiniestro confirmado y asignado")
            } else {
                _ui.update { it.copy(eventoToast = error) }
            }
        }
    }

    fun aprobarCambioEstado(numeroSiniestro: String, estadoSolicitado: String) {
        viewModelScope.launch {
            val error = withContext(Dispatchers.IO) {
                repository.aprobarCambioEstado(idAnalista, numeroSiniestro)
            }
            if (error == null) {
                refrescar("Cambio aprobado: $numeroSiniestro pasó a '$estadoSolicitado'")
            } else {
                _ui.update { it.copy(eventoToast = error) }
            }
        }
    }

    fun rechazarCambioEstado(numeroSiniestro: String) {
        viewModelScope.launch {
            val error = withContext(Dispatchers.IO) {
                repository.rechazarCambioEstado(idAnalista, numeroSiniestro)
            }
            if (error == null) {
                refrescar("Solicitud rechazada para $numeroSiniestro")
            } else {
                _ui.update { it.copy(eventoToast = error) }
            }
        }
    }

    fun aprobarSolicitudCuenta(idUsuarioSolicitud: Long, nombreUsuario: String) {
        viewModelScope.launch {
            val error = withContext(Dispatchers.IO) {
                repository.aprobarSolicitudCuenta(idAnalista, idUsuarioSolicitud)
            }
            if (error == null) {
                refrescar("Cuenta de $nombreUsuario aprobada")
            } else {
                _ui.update { it.copy(eventoToast = error) }
            }
        }
    }

    fun desaprobarSolicitudCuenta(idUsuarioSolicitud: Long, nombreUsuario: String) {
        viewModelScope.launch {
            val error = withContext(Dispatchers.IO) {
                repository.desaprobarSolicitudCuenta(idAnalista, idUsuarioSolicitud)
            }
            if (error == null) {
                refrescar("Solicitud de $nombreUsuario desaprobada")
            } else {
                _ui.update { it.copy(eventoToast = error) }
            }
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/viewmodel/PanelLiquidadorViewModel.kt
```kotlin
package cl.duocuc.miregistro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duocuc.miregistro.data.repository.LiquidadorRepository
import cl.duocuc.miregistro.model.PanelUiState
import cl.duocuc.miregistro.model.ResumenPanel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private typealias MapaPendientes = Map<String, String>

class PanelLiquidadorViewModel(
    private val repository: LiquidadorRepository = LiquidadorRepository()
) : ViewModel() {

    private var tokenActual = ""
    private val _ui = MutableStateFlow(PanelUiState())
    val ui: StateFlow<PanelUiState> = _ui.asStateFlow()

    private val _solicitudesPendientes = MutableStateFlow<MapaPendientes>(emptyMap())
    val solicitudesPendientes: StateFlow<MapaPendientes> = _solicitudesPendientes.asStateFlow()

    private val _numerosConDocsPendientes = MutableStateFlow<Set<String>>(emptySet())
    val numerosConDocsPendientes: StateFlow<Set<String>> = _numerosConDocsPendientes.asStateFlow()

    fun cargar(token: String) {
        tokenActual = token
        refrescar(null, null)
    }

    private fun refrescar(numeroSel: String?, mensaje: String?) {
        if (tokenActual.isBlank()) {
            _ui.value = _ui.value.copy(
                cargando = false,
                mensaje = "Sesión expirada. Vuelve a iniciar sesión."
            )
            return
        }
        viewModelScope.launch {
            runCatching {
                val lista = repository.listarSiniestros(tokenActual)
                val detalle = numeroSel?.let { repository.detalleSiniestro(tokenActual, it) }
                lista to detalle
            }.onSuccess { (lista, detalle) ->
                val pendientesSet = _numerosConDocsPendientes.value.toMutableSet()
                if (detalle != null) {
                    if (detalle.documentos.any { !it.recibido }) {
                        pendientesSet.add(detalle.numero)
                    } else {
                        pendientesSet.remove(detalle.numero)
                    }
                    _numerosConDocsPendientes.value = pendientesSet
                }

                val resumenCalculado = ResumenPanel(
                    asignados = lista.size,
                    enEvaluacion = lista.count { it.estado.equals("En evaluación", ignoreCase = true) },
                    pendientesDocs = pendientesSet.size,
                    cerradosMes = lista.count { it.estado.equals("Cerrado", ignoreCase = true) }
                )

                _ui.value = _ui.value.copy(
                    cargando = false,
                    resumen = resumenCalculado,
                    siniestros = lista,
                    seleccionado = detalle,
                    mensaje = mensaje
                )
            }.onFailure { error ->
                _ui.value = _ui.value.copy(
                    cargando = false,
                    mensaje = error.message ?: "Error al cargar siniestros"
                )
            }
        }
    }

    fun seleccionar(numero: String) {
        refrescar(numero, null)
    }

    fun guardarEstado(estado: String) {
        val numero = _ui.value.seleccionado?.numero ?: return
        viewModelScope.launch {
            runCatching {
                repository.cambiarEstado(tokenActual, numero, estado)
            }.onSuccess {
                refrescar(numero, "Estado actualizado a '$estado'")
            }.onFailure { error ->
                refrescar(numero, error.message ?: "No se pudo actualizar el estado")
            }
        }
    }

    fun enviarComentario(comentario: String) {
        val actual = _ui.value.seleccionado ?: return
        _ui.value = _ui.value.copy(
            seleccionado = actual.copy(comentario = comentario),
            mensaje = "Observación registrada"
        )
    }

    fun solicitarDocumento(nombre: String, mensaje: String? = null) {
        val numero = _ui.value.seleccionado?.numero ?: return
        viewModelScope.launch {
            runCatching {
                repository.solicitarDocumento(tokenActual, numero, nombre, mensaje)
            }.onSuccess {
                _numerosConDocsPendientes.value = _numerosConDocsPendientes.value + numero
                refrescar(numero, "Documento '$nombre' solicitado al asegurado")
            }.onFailure { error ->
                refrescar(numero, error.message ?: "No se pudo solicitar el documento")
            }
        }
    }
}

```

## app/src/main/java/cl/duocuc/miregistro/viewmodel/RegistroViewModel.kt
```kotlin
package cl.duocuc.miregistro.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duocuc.miregistro.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegistroViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _registroExitoso = MutableStateFlow(false)
    val registroExitoso: StateFlow<Boolean> = _registroExitoso.asStateFlow()

    private val _mensajeError = MutableStateFlow<String?>(null)
    val mensajeError: StateFlow<String?> = _mensajeError.asStateFlow()

    private fun esContrasenaValida(password: String): Boolean {
        if (password.length < 8) return false
        if (!password.any { it.isUpperCase() }) return false
        if (!password.any { it.isDigit() }) return false
        if (!password.any { !it.isLetterOrDigit() }) return false
        return true
    }

    fun registrar(
        nombre: String,
        rut: String,
        correo: String,
        contrasena: String,
        confirmarContrasena: String = contrasena,
        preg1: String,
        resp1: String,
        preg2: String,
        resp2: String,
        preg3: String,
        resp3: String
    ) {
        if (
            nombre.isBlank() ||
            rut.isBlank() ||
            correo.isBlank() ||
            contrasena.isBlank() ||
            confirmarContrasena.isBlank()
        ) {
            _mensajeError.value = "Completa todos los datos personales"
            return
        }
        if (contrasena != confirmarContrasena) {
            _mensajeError.value = "Las contraseñas no coinciden"
            return
        }
        if (preg1.isBlank() || preg2.isBlank() || preg3.isBlank()) {
            _mensajeError.value = "Debes seleccionar las 3 preguntas de seguridad"
            return
        }
        if (resp1.isBlank() || resp2.isBlank() || resp3.isBlank()) {
            _mensajeError.value = "Debes responder las 3 preguntas de seguridad"
            return
        }
        if (!esContrasenaValida(contrasena)) {
            _mensajeError.value = "La contraseña debe tener al menos 8 caracteres, 1 mayúscula, 1 número y 1 carácter especial"
            return
        }

        viewModelScope.launch {
            runCatching {
                repository.registrar(nombre, rut, correo, contrasena, resp1, resp2, resp3)
            }.onSuccess {
                _registroExitoso.value = true
                _mensajeError.value = null
            }.onFailure { error ->
                _mensajeError.value = error.message ?: "No se pudo completar el registro"
            }
        }
    }

    fun limpiarEstado() {
        _registroExitoso.value = false
        _mensajeError.value = null
    }
}

```

## app/src/test/java/cl/duocuc/miregistro/ExampleUnitTest.kt
```kotlin
package cl.duocuc.miregistro

import org.junit.Test

import org.junit.Assert.*

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }
}
```

## app/src/test/java/cl/duocuc/miregistro/model/RolUsuarioTest.kt
```kotlin
package cl.duocuc.miregistro.model

import org.junit.Assert.assertEquals
import org.junit.Test

// =====================================================================
//  NUEVO (Pruebas unitarias) — RolUsuarioTest.kt
//  ---------------------------------------------------------------------
//  Pantalla: Login.
//  Después de iniciar sesión, la app decide a qué pantalla ir según el rol
//  (LIQUIDADOR -> panel, ASEGURADO -> consulta).
//  RolUsuario.desdeId() convierte el id_rol de la base de datos en ese rol.
//
//  RolUsuario ya es Kotlin puro (un enum), así que no hubo que cambiar nada
//  para poder probarlo.
// =====================================================================

class RolUsuarioTest {

    @Test
    fun desdeId_conId2_devuelveLiquidador() {
        // Preparar
        val idRol = 2L

        // Ejecutar
        val rol = RolUsuario.desdeId(idRol)

        // Verificar
        assertEquals(RolUsuario.LIQUIDADOR, rol)
    }
}

```

## app/src/test/java/cl/duocuc/miregistro/utils/ValidacionesTest.kt
```kotlin
package cl.duocuc.miregistro.utils

import cl.duocuc.miregistro.R
import cl.duocuc.miregistro.model.FiltroSiniestro
import cl.duocuc.miregistro.viewmodel.ConsultaSiniestroViewModel
import cl.duocuc.miregistro.viewmodel.LoginViewModel
import cl.duocuc.miregistro.viewmodel.PanelLiquidadorViewModel
import cl.duocuc.miregistro.viewmodel.RegistroViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidacionesTest {

    @Test
    fun validarNumeroSiniestro_conNumeroVacio_devuelveError() {
        val numero = ""

        val error = Validaciones.validarNumeroSiniestro(numero)

        assertEquals("Ingresa el número de siniestro", error)
    }

    @Test
    fun esContrasenaValida_conTodasLasReglas_devuelveTrue() {
        val contrasena = "Clave123!"

        val resultado = Validaciones.esContrasenaValida(contrasena)

        assertTrue(resultado)
    }

    @Test
    fun login_conCorreoVacio_muestraErrorCorreoVacio() {
        val viewModel = LoginViewModel()
        viewModel.onContrasenaCambia("Clave123@")

        viewModel.onIngresar()

        val estado = viewModel.uiState.value
        assertEquals(R.string.login_error_correo_vacio, estado.errorCorreo)
        assertNull(estado.errorContrasena)
    }

    @Test
    fun login_conCorreoValidoYContrasenaVacia_muestraErrorContrasenaVacia() {
        val viewModel = LoginViewModel()
        viewModel.onCorreoCambia("gabriel@gmail.com")

        viewModel.onIngresar()

        val estado = viewModel.uiState.value
        assertEquals(R.string.login_error_contrasena_vacia, estado.errorContrasena)
        assertNull(estado.errorCorreo)
    }

    @Test
    fun registro_conContrasenaDebil_muestraMensajeError() {
        val viewModel = RegistroViewModel()

        viewModel.registrar(
            "Gabriel",
            "262424065",
            "gabriel@gmail.com",
            "123",
            "animal favorito?",
            "coco",
            "comida fav?",
            "coco",
            "peli favorita?",
            "coco"
        )

        assertEquals(
            "La contraseña debe tener al menos 8 caracteres, 1 mayúscula, 1 número y 1 carácter especial",
            viewModel.mensajeError.value
        )
        assertFalse(viewModel.registroExitoso.value)
    }

    @Test
    fun registro_conNombreVacio_muestraMensajeError() {
        val viewModel = RegistroViewModel()

        viewModel.registrar(
            "",
            "262424065",
            "gabriel@gmail.com",
            "Clave123!",
            "animal favorito?",
            "coco",
            "comida fav?",
            "coco",
            "peli favorita?",
            "coco"
        )

        assertEquals("Completa todos los datos personales", viewModel.mensajeError.value)
        assertFalse(viewModel.registroExitoso.value)
    }

    @Test
    fun consultaSiniestro_conNumeroEnBlanco_muestraError() {
        val viewModel = ConsultaSiniestroViewModel()
        viewModel.onNumeroChange("")

        viewModel.buscar()

        val estado = viewModel.ui.value
        assertEquals("Ingresa el número de siniestro", estado.error)
        assertNull(estado.siniestroEncontrado)
    }

    @Test
    fun validarContrasena_caracter_especial(){
        val contrasena = "Clave123"
        val error = Validaciones.esContrasenaValida(contrasena)
        assertFalse(error)
    }

    @Test
    fun valdiar_Contrasena_viewModel (){
        val viewModel = RegistroViewModel()

        viewModel.registrar(
            "ignacio",
            "245456369",
            "ig.figueroa@gmail.com",
            "Clave123",
            "comida favorita?",
            "coco",
            "pelicula favorita?",
            "coco",
            "nombre de tu mascota?",
            "coco"

        )
        assertFalse(viewModel.registroExitoso.value)
    }

    @Test
    fun consultaSiniestro_conFormatoInvalido_muestraErrorDeFormato() {
        val viewModel = ConsultaSiniestroViewModel()
        viewModel.onNumeroChange("ABC123")

        viewModel.buscar()

        val estado = viewModel.ui.value
        assertEquals("Formato inválido. Ejemplo: SIN-26-008942", estado.error)
        assertNull(estado.siniestroEncontrado)
    }

    @Test
    fun panelLiquidador_estadoInicial_tieneListaVaciaYSinSeleccionado() {
        val viewModel = PanelLiquidadorViewModel()

        val estado = viewModel.ui.value

        assertTrue(estado.siniestros.isEmpty())
        assertNull(estado.seleccionado)
        assertTrue(viewModel.solicitudesPendientes.value.isEmpty())
    }

    @Test
    fun panelLiquidador_guardarEstadoSinSiniestroSeleccionado_noModificaEstado() {
        val viewModel = PanelLiquidadorViewModel()

        viewModel.guardarEstado("Aprobado")

        val estado = viewModel.ui.value
        assertNull(estado.seleccionado)
        assertNull(estado.mensaje)
    }


}
```

