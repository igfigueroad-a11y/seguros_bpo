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
        val token = tokenProvider().orEmpty()
        if (token.isBlank()) return false
        val res = runCatching {
            api.asignarLiquidador(
                authorization = RetrofitClient.bearer(token),
                numero = numeroSiniestro,
                request = AsignarLiquidadorRequestDto(idLiquidador = idLiquidador)
            )
        }.getOrNull()
        return res?.isSuccessful == true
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
