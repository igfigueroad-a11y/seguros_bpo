package cl.duocuc.miregistro.data.repository

import android.content.Context
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.data.SiniestroAdmin
import cl.duocuc.miregistro.data.SolicitudCambioEstado
import cl.duocuc.miregistro.data.SolicitudRegistro
import cl.duocuc.miregistro.data.remote.AnalistaApi
import cl.duocuc.miregistro.data.remote.LiquidadorApi
import cl.duocuc.miregistro.data.remote.RetrofitClient
import cl.duocuc.miregistro.data.remote.aDetalleSiniestro
import cl.duocuc.miregistro.data.remote.dto.AsignarLiquidadorRequestDto
import cl.duocuc.miregistro.data.remote.dto.AutorizarAseguradoRequestDto
import cl.duocuc.miregistro.data.remote.dto.ConfirmarSiniestroRequestDto
import cl.duocuc.miregistro.data.remote.dto.LiquidadorResumenDto
import cl.duocuc.miregistro.data.remote.dto.SiniestroAnalistaDto
import cl.duocuc.miregistro.data.remote.dto.UsuarioRemotoDto
import cl.duocuc.miregistro.model.DetalleSiniestro
import cl.duocuc.miregistro.model.Usuario
import org.json.JSONObject
import retrofit2.HttpException

class AnalistaRepository(
    context: Context,
    private val api: AnalistaApi = RetrofitClient.analistaApi,
    private val liquidadorApi: LiquidadorApi = RetrofitClient.liquidadorApi,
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

    suspend fun obtenerDetalleComentarios(numeroSiniestro: String): DetalleSiniestro? {
        val token = tokenProvider().orEmpty()
        if (token.isBlank()) return null
        return runCatching {
            liquidadorApi.detalle(
                authorization = RetrofitClient.bearer(token),
                numero = numeroSiniestro.trim().uppercase()
            ).aDetalleSiniestro()
        }.getOrNull()
    }

    suspend fun eliminarComentario(numeroSiniestro: String, idDocumento: Long): String? {
        val token = tokenProvider().orEmpty()
        if (token.isBlank()) return "Sesión expirada. Vuelve a iniciar sesión."
        return try {
            liquidadorApi.eliminarDocumento(
                authorization = RetrofitClient.bearer(token),
                numero = numeroSiniestro.trim().uppercase(),
                idDocumento = idDocumento
            )
            null
        } catch (e: HttpException) {
            extraerMensajeError(
                raw = e.response()?.errorBody()?.string(),
                fallback = "No se pudo eliminar el comentario (${e.code()})"
            )
        } catch (e: Exception) {
            e.message ?: "No se pudo conectar para eliminar el comentario"
        }
    }

    suspend fun asignarLiquidador(
        numeroSiniestro: String,
        idLiquidador: Long,
        observacion: String = ""
    ): Boolean {
        return confirmarYAsignarLiquidador(
            numeroSiniestro = numeroSiniestro,
            idLiquidador = idLiquidador,
            observacion = observacion
        ) == null
    }

    suspend fun confirmarYAsignarLiquidador(
        numeroSiniestro: String,
        idLiquidador: Long,
        estadoActual: String? = null,
        observacion: String = ""
    ): String? {
        val token = tokenProvider().orEmpty()
        if (token.isBlank()) return "Sesión expirada. Vuelve a iniciar sesión."
        val bearer = RetrofitClient.bearer(token)
        val observacionUnica = observacion.trim().take(180).ifBlank { "Confirmado por analista" }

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
                        observacion = observacionUnica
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