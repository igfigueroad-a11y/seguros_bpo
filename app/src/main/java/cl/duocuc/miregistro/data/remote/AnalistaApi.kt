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
