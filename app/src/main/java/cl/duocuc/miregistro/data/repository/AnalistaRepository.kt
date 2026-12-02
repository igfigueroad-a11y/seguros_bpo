package cl.duocuc.miregistro.data.repository

import android.content.Context
import cl.duocuc.miregistro.data.SesionPreferencias
import cl.duocuc.miregistro.data.SesionUsuario
import cl.duocuc.miregistro.data.SiniestroAdmin
import cl.duocuc.miregistro.data.SolicitudCambioEstado
import cl.duocuc.miregistro.data.SolicitudRegistro
import cl.duocuc.miregistro.data.UsuarioDbHelper
import cl.duocuc.miregistro.data.remote.AnalistaApi
import cl.duocuc.miregistro.data.remote.RetrofitClient
import cl.duocuc.miregistro.data.remote.dto.AsignarLiquidadorRequestDto
import cl.duocuc.miregistro.data.remote.dto.AutorizarAseguradoRequestDto
import cl.duocuc.miregistro.data.remote.dto.LiquidadorResumenDto
import cl.duocuc.miregistro.data.remote.dto.SiniestroAnalistaDto
import cl.duocuc.miregistro.data.remote.dto.UsuarioRemotoDto
import cl.duocuc.miregistro.model.Usuario
import org.json.JSONObject

class AnalistaRepository(
    context: Context,
    private val api: AnalistaApi = RetrofitClient.analistaApi,
    private val usarBackend: Boolean = true,
    private val tokenProvider: () -> String? = {
        SesionPreferencias(context).leerToken().ifBlank { SesionUsuario.token }
    }
) {
    private val db = UsuarioDbHelper(context)

    suspend fun obtenerSiniestros(estadoFiltro: String = "TODOS"): List<SiniestroAdmin> {
        if (usarBackend) {
            val token = tokenProvider()
            if (!token.isNullOrBlank()) {
                val res = runCatching {
                    api.listarSiniestros(RetrofitClient.bearer(token), estadoFiltro)
                }.getOrNull()
                if (res != null && res.isSuccessful) {
                    return res.body().orEmpty().map { it.aSiniestroAdmin() }
                }
            }
        }
        return db.todosLosSiniestrosAdmin()
    }

    suspend fun obtenerLiquidadores(): List<Usuario> {
        if (usarBackend) {
            val token = tokenProvider()
            if (!token.isNullOrBlank()) {
                val res = runCatching {
                    api.listarLiquidadores(RetrofitClient.bearer(token))
                }.getOrNull()
                if (res != null && res.isSuccessful) {
                    return res.body().orEmpty().map { it.aUsuarioLiquidador() }
                }
            }
        }
        return db.listarLiquidadores()
    }

    suspend fun obtenerSolicitudesCambioEstado(): List<SolicitudCambioEstado> {
        return db.listarSolicitudesCambioEstado()
    }

    suspend fun obtenerSolicitudesCuenta(): List<SolicitudRegistro> {
        if (usarBackend) {
            val token = tokenProvider()
            if (!token.isNullOrBlank()) {
                val res = runCatching {
                    api.listarUsuariosPendientes(RetrofitClient.bearer(token))
                }.getOrNull()
                if (res != null && res.isSuccessful) {
                    return res.body().orEmpty().map { it.aSolicitudRegistro() }
                }
            }
        }
        return db.listarSolicitudesPendientes()
    }

    suspend fun asignarLiquidador(numeroSiniestro: String, idLiquidador: Long): Boolean {
        if (usarBackend) {
            val token = tokenProvider()
            if (!token.isNullOrBlank()) {
                val res = runCatching {
                    api.asignarLiquidador(
                        authorization = RetrofitClient.bearer(token),
                        numero = numeroSiniestro,
                        request = AsignarLiquidadorRequestDto(idLiquidador = idLiquidador)
                    )
                }.getOrNull()
                return res?.isSuccessful == true
            }
            return false
        }
        return db.asignarLiquidador(numeroSiniestro, idLiquidador)
    }

    suspend fun aprobarCambioEstado(idAnalista: Long, numeroSiniestro: String): String? {
        return db.aprobarCambioEstado(idAnalista, numeroSiniestro)
    }

    suspend fun rechazarCambioEstado(idAnalista: Long, numeroSiniestro: String): String? {
        return db.rechazarCambioEstado(idAnalista, numeroSiniestro)
    }

    suspend fun aprobarSolicitudCuenta(idAnalista: Long, idUsuarioSolicitud: Long): String? {
        if (usarBackend) {
            val token = tokenProvider()
            if (!token.isNullOrBlank()) {
                return ejecutarAutorizacion(
                    token = token,
                    idUsuario = idUsuarioSolicitud,
                    aprobado = true,
                    observacion = "Aprobado por analista"
                )
            }
        }
        return db.aprobarSolicitudRegistro(idAnalista, idUsuarioSolicitud)
    }

    suspend fun desaprobarSolicitudCuenta(idAnalista: Long, idUsuarioSolicitud: Long): String? {
        if (usarBackend) {
            val token = tokenProvider()
            if (!token.isNullOrBlank()) {
                return ejecutarAutorizacion(
                    token = token,
                    idUsuario = idUsuarioSolicitud,
                    aprobado = false,
                    observacion = "Rechazado por analista"
                )
            }
        }
        return db.desaprobarSolicitudRegistro(idAnalista, idUsuarioSolicitud)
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
                val raw = res.errorBody()?.string()
                val msg = runCatching {
                    JSONObject(raw ?: "").optString("mensaje")
                }.getOrDefault("")
                msg.ifBlank { "Error al autorizar usuario (${res.code()})" }
            }
        } catch (e: Exception) {
            e.message ?: "No se pudo conectar con analista-service"
        }
    }

    private fun SiniestroAnalistaDto.aSiniestroAdmin(): SiniestroAdmin {
        val estadoVisible = when (estado?.uppercase()) {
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
