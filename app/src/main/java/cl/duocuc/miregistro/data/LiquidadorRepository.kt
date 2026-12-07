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
    suspend fun eliminarDocumento(token: String, numero: String, idDocumento: Long) {
        api.eliminarDocumento(
            authorization = RetrofitClient.bearer(token),
            numero = numero.trim().uppercase(),
            idDocumento = idDocumento
        )
    }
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
