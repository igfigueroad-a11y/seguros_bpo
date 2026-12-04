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
