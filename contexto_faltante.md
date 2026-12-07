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

