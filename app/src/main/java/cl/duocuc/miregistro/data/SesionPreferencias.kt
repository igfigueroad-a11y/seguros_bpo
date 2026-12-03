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
