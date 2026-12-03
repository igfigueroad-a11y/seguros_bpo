package cl.duocuc.miregistro.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ConfirmarSiniestroRequestDto(
    @SerializedName("aprobado") val aprobado: Boolean = true,
    @SerializedName("observacion") val observacion: String? = null
)
